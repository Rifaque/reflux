import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import java.io.OutputStream
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.HexFormat
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import javax.imageio.ImageIO
import javax.inject.Inject
import org.gradle.process.ExecOperations

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":ui"))
    implementation(project(":desktop:engine"))
    implementation(compose.desktop.currentOs)
    implementation(libs.jna)
    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.compose.ui.test)
    testImplementation(project(":sources:local"))
}

// The commit this build is from (docs/release/VERSIONING.md, "Build metadata"), read by the About page and the
// diagnostics log. The version itself comes from core's generated RefluxBuild.
val generateBuildIdentity by tasks.registering {
    @Suppress("UNCHECKED_CAST")
    val identity = rootProject.extra["reflux.gitIdentity"] as Provider<String>
    val output = layout.buildDirectory.dir("generated/buildIdentity")
    inputs.property("identity", identity)
    outputs.dir(output)
    doLast {
        val file = output.get().file("dev/reflux/desktop/build-identity.properties").asFile
        file.parentFile.mkdirs()
        file.writeText(identity.get())
    }
}
// "What's new" (UPD-10, AC-UPD-10-2): this version's section of CHANGELOG.md, unchanged, built into the application so it is
// there offline. No section (a version not yet written up) leaves no file, and the application shows nothing for it.
val generateWhatsNew by tasks.registering {
    val version = providers.gradleProperty("reflux.version")
    val changelog = rootProject.layout.projectDirectory.file("CHANGELOG.md")
    val output = layout.buildDirectory.dir("generated/whatsNew")
    inputs.file(changelog)
    inputs.property("version", version)
    outputs.dir(output)
    doLast {
        val lines = changelog.asFile.readLines()
        val v = version.get()
        val file = output.get().file("dev/reflux/desktop/whats-new.md").asFile
        file.parentFile.mkdirs()
        val start = lines.indexOfFirst { it.startsWith("## ") && it.drop(3).trim().let { h -> h == v || (h.startsWith("$v ") && h.drop(v.length).trimStart().firstOrNull() in listOf('\u2014', '-')) } }
        val end = if (start < 0) -1 else (start + 1 until lines.size).firstOrNull { lines[it].startsWith("## ") } ?: lines.size
        val body = if (start < 0) "" else lines.subList(start + 1, end).joinToString("\n").trim()
        if (body.isEmpty()) file.delete() else file.writeText(body, Charsets.UTF_8)
    }
}
// The metadata provider's application identifier, Trakt's Client ID, when the build is given one
// (-Preflux.trakt.clientId=<id> or REFLUX_TRAKT_CLIENT_ID, a GitHub Actions variable in a release; DECISIONS.md, "Trakt
// is the metadata provider"). Not a secret, but not in the repository: development and production use different IDs.
// Absent, the packaged app makes no lookups.
val generateProviderCredential by tasks.registering {
    val token = providers.gradleProperty("reflux.trakt.clientId").orElse(providers.environmentVariable("REFLUX_TRAKT_CLIENT_ID")).orElse("")
    val output = layout.buildDirectory.dir("generated/provider")
    inputs.property("digest", token.map { value -> MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { b -> "%02x".format(b) } })
    outputs.dir(output)
    doLast {
        val file = output.get().file("dev/reflux/desktop/provider.properties").asFile
        file.parentFile.mkdirs()
        if (token.get().isBlank()) file.delete() else file.writeText("trakt.clientId=" + token.get().trim() + System.lineSeparator())
    }
}
// A package made to try updates with (docs/release/UPDATES.md, "Trying an update"): -Preflux.updateTrial=<address>,<public key in base64>.
// Never in a build on GitHub, which is where every released one is made.
val generateUpdateTrial by tasks.registering {
    val trial = providers.gradleProperty("reflux.updateTrial").orElse("")
    val hosted = providers.environmentVariable("GITHUB_ACTIONS").orElse("")
    val output = layout.buildDirectory.dir("generated/updateTrial")
    inputs.property("trial", trial)
    outputs.dir(output)
    doLast {
        val file = output.get().file("dev/reflux/desktop/update-trial.properties").asFile
        file.parentFile.mkdirs()
        if (trial.get().isBlank()) file.delete() else {
            if (hosted.get().isNotBlank()) throw GradleException("A build that tries updates is not made on GitHub")
            val (from, key) = trial.get().split(',', limit = 2)
            file.writeText("from=$from\nkey=$key\n")
        }
    }
}
// The Steam library artwork (design/brand/steam, P3), for adding Reflux to Steam from Settings: the images only, under steam/.
val bundleSteamArtwork by tasks.registering(Sync::class) {
    from(rootProject.layout.projectDirectory.dir("design/brand/steam")) { include("*.png") }
    into(layout.buildDirectory.dir("generated/steam-artwork/steam"))
}
sourceSets.main {
    resources.srcDir(generateBuildIdentity); resources.srcDir(generateProviderCredential); resources.srcDir(generateWhatsNew); resources.srcDir(generateUpdateTrial)
    resources.srcDir(bundleSteamArtwork.map { layout.buildDirectory.dir("generated/steam-artwork").get() })
}

// Release packaging (docs/release/RELEASE.md, "Desktop artifacts"). The version and every number derived from it come
// from the root build (docs/release/VERSIONING.md); nothing here declares one.
val refluxVersion = rootProject.extra["reflux.version"] as String
val windows = System.getProperty("os.name").startsWith("Windows")
val libmpvPin = Properties().apply { file("packaging/libmpv-windows.properties").reader().use(::load) }

/**
 * The Windows libmpv: Reflux's own build (tools/libmpv), taken from `build/libmpv` (or `-Preflux.libmpv=<dir>`) and
 * refused unless its SHA-256 is the pinned one, beside its source bundle, refused likewise. Only `libmpv-2.dll` goes
 * into the folder the packaged app reads its resources from. Linux uses the distribution's libmpv.
 */
abstract class PrepareLibmpv : DefaultTask() {
    @get:InputFiles abstract val built: DirectoryProperty
    @get:Input abstract val dllSha256: Property<String>
    @get:Input abstract val sourceSha256: Property<String>
    @get:OutputDirectory abstract val output: DirectoryProperty

    @TaskAction
    fun prepare() {
        fun digest(file: File) = MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString("") { "%02x".format(it) }
        val folder = built.get().asFile
        val how = "build it with tools/libmpv (tools/libmpv/README.md) into ${folder.path}"
        val dll = folder.resolve("libmpv-2.dll").takeIf { it.isFile } ?: throw GradleException("No libmpv-2.dll: $how")
        val source = folder.resolve("libmpv-source.tar.xz").takeIf { it.isFile } ?: throw GradleException("No libmpv-source.tar.xz beside it: $how")
        digest(dll).let { if (it != dllSha256.get()) throw GradleException("libmpv-2.dll has SHA-256 $it, pinned ${dllSha256.get()}: $how") }
        digest(source).let { if (it != sourceSha256.get()) throw GradleException("libmpv-source.tar.xz has SHA-256 $it, pinned ${sourceSha256.get()}: $how") }
        val target = output.get().dir("windows-x64").asFile.apply { deleteRecursively(); mkdirs() }
        dll.copyTo(target.resolve("libmpv-2.dll"))
    }
}

val prepareLibmpv = tasks.register<PrepareLibmpv>("prepareLibmpv") {
    group = "release"
    description = "Takes Reflux's own LGPL libmpv build for Windows packages and verifies it and its source against the pins."
    built.set(providers.gradleProperty("reflux.libmpv").map { rootProject.layout.projectDirectory.dir(it) }
        .orElse(rootProject.layout.buildDirectory.dir("libmpv")))
    dllSha256.set(libmpvPin.getProperty("dllSha256"))
    sourceSha256.set(libmpvPin.getProperty("sourceSha256"))
    output.set(layout.buildDirectory.dir("packaging/resources"))
}

/** Reflux's identity to Windows' installers. Fixed for the life of the product, so a later installer replaces an earlier one. */
val windowsIdentity = "4f0d1d0e-5d2b-4c7e-9a52-7f3b6c1e8a21"
val refluxVendor = "RSX Develops"
val refluxCopyright = "Copyright (c) 2026 RSX Develops. Free software under the GNU GPL, version 3 or later."

/**
 * The one toolkit field Reflux sets on X11 (LinuxWindowClass.kt). Only where that toolkit exists: packages are built on the OS
 * they are for, and elsewhere the JVM would warn at every start that `sun.awt.X11` is not in `java.desktop`.
 */
val linuxWindowClassOpens = if (System.getProperty("os.name").startsWith("Linux")) listOf("--add-opens", "java.desktop/sun.awt.X11=ALL-UNNAMED") else emptyList()

/** Windows' screen readers that read Java applications (NVDA, JAWS) do so through its Access Bridge (B-273). Other systems have none. */
val screenReaderModules = if (windows) arrayOf("jdk.accessibility") else emptyArray()

compose.desktop {
    application {
        mainClass = "dev.reflux.desktop.MainKt"
        // CACHY-001: lets Reflux name its X11 window class (LinuxWindowClass.kt), which docks and desktop entries match.
        jvmArgs += linuxWindowClassOpens
        // The Java runtime packed with the application: a pinned LTS (Eclipse Temurin 21) from the Gradle toolchain,
        // provisioned the same way on every machine, never whichever JDK happens to be installed.
        javaHome = javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(21))
            vendor.set(JvmVendorSpec.ADOPTIUM)
        }.get().metadata.installationPath.asFile.absolutePath
        nativeDistributions {
            packageName = "Reflux"
            vendor = refluxVendor
            // On Windows this is the executable's FileDescription, which the taskbar and Task Manager show as the
            // application's name (B2-001): a name, not a sentence.
            description = "Reflux"
            copyright = refluxCopyright
            // The JDK modules the application reaches (suggestRuntimeModules), in the runtime packed with it.
            modules("java.instrument", "java.naming", "java.net.http", "java.security.jgss", "java.sql", "jdk.unsupported")
            modules(*screenReaderModules)
            appResourcesRootDir.set(layout.buildDirectory.dir("packaging/resources"))
            windows {
                packageVersion = rootProject.extra["reflux.windowsVersion"] as String
                iconFile.set(file("packaging/reflux.ico"))
                menuGroup = "Reflux"
                upgradeUuid = windowsIdentity
            }
            linux {
                packageVersion = rootProject.extra["reflux.linuxVersion"] as String
                iconFile.set(file("packaging/reflux.png"))
                packageName = "reflux"
            }
        }
    }
}

if (windows) tasks.matching { it.name == "prepareAppResources" }.configureEach { dependsOn(prepareLibmpv) }

/**
 * B-026: the Windows launcher, `Reflux.exe`, that runs Reflux in its own process.
 *
 * The launcher of JDK 21's jpackage starts the application as a second `Reflux.exe` in a kill-on-close job, and waits for
 * it with a message loop on a hidden window. A close sent to the launcher (`taskkill` without `/f`, by name or by its
 * process) destroys that window: the loop fails, the job ends the application at once, without saving what was playing,
 * and the launcher stays behind two "GetMessage() failed" boxes, holding `Reflux.exe`, so Setup and the uninstaller say
 * Reflux is open. The launcher of a later jpackage (JDK 24 onwards, JDK-8340311) starts the Java runtime in its own process
 * when the configuration's `[Application]` section says `win.norestart=true`: one process, closed as its window is.
 *
 * Only the launcher is taken from it, branded as jpackage brands it (name, icon, version, vendor, copyright); the runtime
 * packed with Reflux stays the Temurin 21 of [compose.desktop]. The archive puts it in place of the image's launcher.
 */
abstract class WindowsLauncher : DefaultTask() {
    @get:Input abstract val jpackage: Property<String>
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val image: DirectoryProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NAME_ONLY) abstract val icon: RegularFileProperty
    @get:Input abstract val definitions: MapProperty<String, String>
    @get:OutputFile abstract val launcher: RegularFileProperty
    @get:Inject abstract val execute: ExecOperations

    @TaskAction
    fun make() {
        val work = temporaryDir.apply { deleteRecursively(); mkdirs() }
        val app = image.get().asFile.resolve("app")
        // jpackage wants the application's main jar to make an image; nothing of that image but its launcher is kept.
        val main = app.listFiles()!!.single { it.name.startsWith("app-") && it.name.endsWith(".jar") }
        val input = work.resolve("input").apply { mkdirs() }
        main.copyTo(input.resolve(main.name))
        val out = work.resolve("out")
        val given = definitions.get()
        execute.exec {
            commandLine(
                jpackage.get(), "--type", "app-image", "--name", "Reflux", "--input", input.path, "--main-jar", main.name,
                "--main-class", given.getValue("mainClass"), "--runtime-image", image.get().asFile.resolve("runtime").path,
                "--dest", out.path, "--icon", icon.get().asFile.path, "--app-version", given.getValue("version"),
                "--vendor", given.getValue("vendor"), "--copyright", given.getValue("copyright"), "--description", "Reflux",
            )
        }
        val target = launcher.get().asFile.apply { parentFile.mkdirs(); delete() }
        out.resolve("Reflux/Reflux.exe").copyTo(target)
    }

    companion object {
        /** The line in `app/Reflux.cfg`'s `[Application]` section that keeps the launcher one process (JDK-8340311). */
        const val NO_RESTART = "win.norestart=true"

        /** [cfg] (an `app/Reflux.cfg`) with [NO_RESTART] at the head of its `[Application]` section. */
        fun withoutRestart(cfg: String): String {
            val lines = cfg.lines().filter { it.trim() != NO_RESTART }
            val at = lines.indexOfFirst { it.trim() == "[Application]" }
            if (at < 0) throw GradleException("Reflux.cfg has no [Application] section")
            return (lines.take(at + 1) + NO_RESTART + lines.drop(at + 1)).joinToString("\r\n")
        }
    }
}

val windowsLauncher = tasks.register<WindowsLauncher>("windowsLauncher") {
    group = "release"
    description = "Makes the Windows launcher that runs Reflux in one process (B-026), with a later jpackage's launcher."
    dependsOn("createDistributable")
    // A Temurin with JDK-8340311's launcher (JDK 24 or later), pinned to the LTS; only its launcher is used.
    jpackage.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(25))
        vendor.set(JvmVendorSpec.ADOPTIUM)
    }.map { it.metadata.installationPath.file("bin/jpackage.exe").asFile.absolutePath })
    image.set(layout.buildDirectory.dir("compose/binaries/main/app/Reflux"))
    icon.set(layout.projectDirectory.file("packaging/reflux.ico"))
    definitions.set(mapOf(
        "mainClass" to "dev.reflux.desktop.MainKt", "version" to rootProject.extra["reflux.windowsVersion"] as String,
        "vendor" to refluxVendor, "copyright" to refluxCopyright,
    ))
    launcher.set(layout.buildDirectory.file("windows-launcher/Reflux.exe"))
}

/**
 * The desktop release archive for this machine's OS (docs/release/RELEASE.md, "Desktop artifacts"): the application with its
 * own Java runtime (and, on Windows, libmpv), Reflux's notice, the third-party license texts, and the libmpv
 * source offer, named `reflux-<version>-<os>-x64`. Not minified: the desktop keeps JNA's interfaces as they are.
 */
val packageDesktopArchive = tasks.register("packageDesktopArchive") {
    group = "release"
    description = "Packs the desktop distributable into build/release/reflux-<version>-<os>-x64.(zip|tar.gz)."
    dependsOn("createDistributable", ":core:verifyReleaseKeys")
    val windows = windows
    val image = layout.buildDirectory.dir("compose/binaries/main/app/Reflux")
    val name = "reflux-$refluxVersion-${if (windows) "windows" else "linux"}-x64"
    val output = layout.buildDirectory.file("release/$name" + if (windows) ".zip" else ".tar.gz")
    val legal = rootProject.layout.projectDirectory.dir("legal")
    val notice = rootProject.layout.projectDirectory.file("LICENSE")
    val ownNotice = rootProject.layout.projectDirectory.file("NOTICE")
    val offer = layout.projectDirectory.file("packaging/libmpv-SOURCE-OFFER.txt")
    val desktopEntry = layout.projectDirectory.file("packaging/linux/install-desktop-entry")
    inputs.dir(image); inputs.dir(legal); inputs.file(notice); inputs.file(ownNotice); inputs.file(offer); inputs.file(desktopEntry)
    val oneProcess = if (windows) windowsLauncher.flatMap { it.launcher } else null
    if (oneProcess != null) inputs.file(oneProcess)
    outputs.file(output)
    doLast {
        val staging = temporaryDir.resolve(name).apply { deleteRecursively(); mkdirs() }
        image.get().asFile.copyRecursively(staging)
        if (oneProcess != null) {
            // B-026: the launcher that runs Reflux in one process, and the configuration line that tells it to.
            oneProcess.get().asFile.copyTo(staging.resolve("Reflux.exe"), overwrite = true)
            val cfg = staging.resolve("app/Reflux.cfg")
            cfg.writeText(WindowsLauncher.withoutRestart(cfg.readText()))
        }
        // copyRecursively keeps no permissions: the launcher, the runtime's tools, and its helpers must stay executable.
        image.get().asFile.walkTopDown().filter { it.isFile && it.canExecute() }.forEach { source ->
            staging.resolve(source.relativeTo(image.get().asFile)).setExecutable(true, false)
        }
        if (!windows && !staging.resolve("bin/Reflux").canExecute()) throw GradleException("bin/Reflux is not executable in the archive")
        if (windows) {
            // B2-001: what Windows calls the application, read from the executable that is packed.
            // (The version resource is UTF-16: a key and its value, each ended by a zero and begun on four bytes.)
            val said = String(staging.resolve("Reflux.exe").readBytes(), Charsets.UTF_16LE)
                .substringAfter("FileDescription\u0000", "").trimStart('\u0000').substringBefore('\u0000')
            if (said != "Reflux") throw GradleException("Reflux.exe says its FileDescription is \"$said\", not \"Reflux\"")
        }
        notice.asFile.copyTo(staging.resolve("LICENSE.txt"))
        ownNotice.asFile.copyTo(staging.resolve("NOTICE.txt"))
        legal.asFile.copyRecursively(staging.resolve("third-party"))
        if (windows) offer.asFile.copyTo(staging.resolve("third-party/libmpv-SOURCE-OFFER.txt"))
        // CACHY-001: adds Reflux to the applications menu with its icon, matched to its window (bin/install-desktop-entry).
        if (!windows) desktopEntry.asFile.copyTo(staging.resolve("bin/install-desktop-entry")).setExecutable(true, false)
        val archive = output.get().asFile.apply { parentFile.mkdirs(); delete() }
        if (windows) {
            // Fixed timestamps and order, so the same tree packs to the same bytes.
            ZipOutputStream(archive.outputStream()).use { zip ->
                staging.walkTopDown().filter { it.isFile }.sortedBy { it.relativeTo(staging.parentFile).invariantSeparatorsPath }.forEach { file ->
                    val entry = ZipEntry(file.relativeTo(staging.parentFile).invariantSeparatorsPath).apply { time = 315532800000L }
                    zip.putNextEntry(entry); file.inputStream().use { it.copyTo(zip) }; zip.closeEntry()
                }
            }
        } else {
            val tar = ProcessBuilder("tar", "--sort=name", "--mtime=1980-01-01", "--owner=0", "--group=0", "--numeric-owner", "-czf", archive.path, "-C", staging.parentFile.path, name)
                .inheritIO().start()
            if (tar.waitFor() != 0) throw GradleException("tar failed")
        }
        println("packed ${archive.path}")
    }
}

/**
 * The Windows installer (docs/release/RELEASE.md, "The Windows installer"): the Windows archive's contents, byte for byte,
 * in a setup made by the pinned Inno Setup (packaging/windows). What it installs is unpacked from the archive itself, so the
 * two are the same application. It needs the pinned compiler: -Preflux.iscc=<ISCC.exe>, or REFLUX_ISCC.
 */
abstract class PackageWindowsInstaller : DefaultTask() {
    @get:InputFile @get:PathSensitive(PathSensitivity.NAME_ONLY) abstract val archive: RegularFileProperty
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val packaging: DirectoryProperty
    @get:Input abstract val definitions: MapProperty<String, String>
    @get:Input abstract val innoVersion: Property<String>
    @get:Input @get:Optional abstract val compiler: Property<String>
    @get:OutputFile abstract val installer: RegularFileProperty
    @get:Inject abstract val execute: ExecOperations

    @TaskAction
    fun pack() {
        if (!System.getProperty("os.name").startsWith("Windows")) throw GradleException("The Windows installer is built on Windows only")
        val how = "fetch the pinned one with python -I tools/release/inno_setup.py --dir <folder>, then give it as -Preflux.iscc=<folder>\\ISCC.exe or REFLUX_ISCC"
        val iscc = compiler.orNull?.takeIf { it.isNotBlank() }?.let(::File) ?: throw GradleException("No Inno Setup ${innoVersion.get()} compiler: $how")
        if (!iscc.isFile) throw GradleException("No Inno Setup compiler at $iscc: $how")
        val unpacked = temporaryDir.resolve("unpacked").apply { deleteRecursively(); mkdirs() }
        val names = sortedSetOf<String>()
        var bytes = 0L
        ZipFile(archive.get().asFile).use { zip ->
            for (entry in zip.entries()) {
                if (entry.isDirectory) continue
                // Every name in the archive begins with its one folder, which the installer's own folder stands for.
                val name = entry.name.substringAfter('/')
                val file = unpacked.resolve(name)
                if (!file.canonicalFile.startsWith(unpacked.canonicalFile)) throw GradleException("${entry.name} is outside the archive's folder")
                file.parentFile.mkdirs()
                zip.getInputStream(entry).use { from -> file.outputStream().use { from.copyTo(it) } }
                bytes += file.length()
                names += name.replace('/', '\\')
            }
        }
        if ("Reflux.exe" !in names) throw GradleException("${archive.get().asFile.name} has no Reflux.exe")
        // What Setup put there, for the update that replaces it: only these files are ever moved or removed.
        val manifest = temporaryDir.resolve("install-manifest.txt")
        names += "install-manifest.txt"
        manifest.writeText((listOf("# The files Reflux's setup put in this folder. An update replaces these and leaves anything else alone.") + names).joinToString("\r\n", postfix = "\r\n"))
        // What each of them is, for a repair to compare with. Setup keeps it to itself: it is not installed.
        val sums = temporaryDir.resolve("install-sums.txt")
        sums.writeText((names - "install-manifest.txt").joinToString("\r\n", postfix = "\r\n") { name ->
            val digest = MessageDigest.getInstance("SHA-256")
            unpacked.resolve(name).inputStream().use { from -> DigestInputStream(from, digest).copyTo(OutputStream.nullOutputStream()) }
            HexFormat.of().formatHex(digest.digest()) + "  " + name
        })
        val target = installer.get().asFile.apply { parentFile.mkdirs(); delete() }
        val given = definitions.get() + mapOf(
            "InnoVersion" to innoVersion.get(), "SourceDir" to unpacked.path, "SourceBytes" to bytes.toString(), "Manifest" to manifest.path, "Sums" to sums.path,
            "PackagingDir" to packaging.get().asFile.path, "OutputDir" to target.parentFile.path, "OutputName" to target.nameWithoutExtension,
        )
        execute.exec { commandLine(listOf(iscc.path, "/Qp") + given.map { (key, value) -> "/D$key=$value" } + packaging.get().asFile.resolve("windows/reflux.iss").path) }
        if (!target.isFile) throw GradleException("Inno Setup wrote no ${target.name}")
        println("packed ${target.path}")
    }
}

val innoSetupPin = Properties().apply { file("packaging/windows/inno-setup.properties").reader().use(::load) }

tasks.register<PackageWindowsInstaller>("packageWindowsInstaller") {
    group = "release"
    description = "Packs the Windows archive's contents into build/release/reflux-<version>-windows-x64-setup.exe (Windows, with the pinned Inno Setup)."
    dependsOn(packageDesktopArchive)
    archive.set(layout.buildDirectory.file("release/reflux-$refluxVersion-windows-x64.zip"))
    packaging.set(layout.projectDirectory.dir("packaging"))
    innoVersion.set(innoSetupPin.getProperty("version"))
    compiler.set(providers.gradleProperty("reflux.iscc").orElse(providers.environmentVariable("REFLUX_ISCC")))
    definitions.set(mapOf(
        "AppVersion" to refluxVersion, "PackageVersion" to rootProject.extra["reflux.windowsVersion"] as String,
        "AppGuid" to windowsIdentity.uppercase(), "Publisher" to refluxVendor, "Copyright" to refluxCopyright,
    ))
    installer.set(layout.buildDirectory.file("release/reflux-$refluxVersion-windows-x64-setup.exe"))
}

/**
 * The Ubuntu package (docs/release/RELEASE.md, "The Ubuntu package"; RC 1 Part 2, E): the Linux archive's contents, byte for
 * byte, made a `.deb` by the same jpackage that made the application image (the Temurin toolchain's), with Reflux's own control
 * file and maintainer scripts from its resource directory (packaging/linux/deb). It installs to /opt/reflux, depends on the
 * distribution's libmpv2, and puts `reflux.desktop` and the icon at the theme's sizes in place from postinst. The image gets a
 * mark that it was installed by a package ([LinuxDesktopEntry] then writes no entry of its own), and loses the archive's
 * `bin/install-desktop-entry`, which a package does not need. Built on Linux only, with dpkg-deb and fakeroot.
 */
abstract class PackageLinuxDeb : DefaultTask() {
    @get:InputFile @get:PathSensitive(PathSensitivity.NAME_ONLY) abstract val archive: RegularFileProperty
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val resources: DirectoryProperty
    @get:InputFile @get:PathSensitive(PathSensitivity.NAME_ONLY) abstract val icon: RegularFileProperty
    @get:Input abstract val jpackage: Property<String>
    @get:Input abstract val definitions: MapProperty<String, String>
    @get:OutputFile abstract val deb: RegularFileProperty
    @get:Inject abstract val execute: ExecOperations

    @TaskAction
    fun pack() {
        if (!System.getProperty("os.name").startsWith("Linux")) throw GradleException("The Ubuntu package is built on Linux only")
        val work = temporaryDir.apply { deleteRecursively(); mkdirs() }
        // The archive, unpacked with its permissions (tar keeps them): its one folder is the application image.
        execute.exec { commandLine("tar", "-xzf", archive.get().asFile.path, "-C", work.path) }
        val image = work.listFiles()!!.single { it.isDirectory }
        if (!image.resolve("lib/app/.jpackage.xml").isFile) throw GradleException("${archive.get().asFile.name} holds no jpackage application image")
        image.resolve("bin/install-desktop-entry").delete()
        image.resolve("lib/$PACKAGED_MARK").writeText("deb\n")
        // jpackage takes only bin and lib from an image: the archive's licence, notice and third-party texts go into lib.
        image.listFiles()!!.filter { it.name != "bin" && it.name != "lib" }.forEach { extra ->
            if (!extra.renameTo(image.resolve("lib/${extra.name}"))) throw GradleException("could not move ${extra.name} into lib")
        }
        // What postinst installs: the menu's entry, and the icon at the sizes a theme looks for.
        resources.get().asFile.resolve("reflux.desktop").copyTo(image.resolve("lib/share/applications/reflux.desktop"), overwrite = true)
        val master = ImageIO.read(icon.get().asFile)
        for (size in listOf(48, 64, 128, 256, 512)) {
            val target = image.resolve("lib/share/icons/hicolor/${size}x$size/apps/reflux.png").apply { parentFile.mkdirs() }
            ImageIO.write(scaled(master, size), "png", target)
        }
        // jpackage takes the launcher's icon from the resource directory by the application's name, or uses Java's.
        val res = work.resolve("resources").apply { mkdirs() }
        resources.get().asFile.listFiles()!!.filter { it.name != "reflux.desktop" }.forEach { it.copyTo(res.resolve(it.name), overwrite = true) }
        icon.get().asFile.copyTo(res.resolve("Reflux.png"), overwrite = true)
        val out = work.resolve("out").apply { mkdirs() }
        val given = definitions.get()
        execute.exec {
            commandLine(
                jpackage.get(), "--type", "deb", "--app-image", image.path, "--name", "Reflux", "--dest", out.path, "--resource-dir", res.path,
                "--app-version", given.getValue("version"), "--vendor", given.getValue("vendor"), "--copyright", given.getValue("copyright"),
                "--description", "Reflux", "--linux-package-name", "reflux", "--linux-deb-maintainer", given.getValue("maintainer"),
                "--linux-app-category", "video", "--linux-package-deps", "libmpv2",
            )
        }
        val made = out.listFiles()!!.single { it.name.endsWith(".deb") }
        val target = deb.get().asFile.apply { parentFile.mkdirs(); delete() }
        made.copyTo(target)
        println("packed ${target.path}")
    }

    /** [master] at [size] pixels, by halving until near and then one last smooth step, as a downscale keeps its edges. */
    private fun scaled(master: BufferedImage, size: Int): BufferedImage {
        var image = master
        while (image.width / 2 >= size) image = draw(image, image.width / 2)
        return if (image.width == size) image else draw(image, size)
    }

    private fun draw(from: BufferedImage, size: Int) = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB).also { to ->
        to.createGraphics().apply {
            setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
            setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
            drawImage(from, 0, 0, size, size, null)
            dispose()
        }
    }

    companion object {
        /** The file in an installed image's `lib` that says a package installed it (read by LinuxDesktopEntry). */
        const val PACKAGED_MARK = "installed-by-package"
    }
}

tasks.register<PackageLinuxDeb>("packageLinuxDeb") {
    group = "release"
    description = "Packs the Linux archive's contents into build/release/reflux-<version>-linux-amd64.deb (Linux, with dpkg-deb and fakeroot)."
    dependsOn(packageDesktopArchive)
    archive.set(layout.buildDirectory.file("release/reflux-$refluxVersion-linux-x64.tar.gz"))
    resources.set(layout.projectDirectory.dir("packaging/linux/deb"))
    icon.set(layout.projectDirectory.file("packaging/reflux.png"))
    // The jpackage of the runtime the image was made with: another one refuses the image.
    jpackage.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(21))
        vendor.set(JvmVendorSpec.ADOPTIUM)
    }.map { it.metadata.installationPath.file("bin/jpackage").asFile.absolutePath })
    definitions.set(mapOf(
        "version" to rootProject.extra["reflux.linuxVersion"] as String, "vendor" to refluxVendor, "copyright" to refluxCopyright,
        "maintainer" to "support@rsxdevelops.dev",
    ))
    deb.set(layout.buildDirectory.file("release/reflux-$refluxVersion-linux-amd64.deb"))
}

tasks.withType<Test>().configureEach {
    jvmArgs(linuxWindowClassOpens)
    // Tests that open real windows run only on request: -Preflux.windowTests=true (and -Preflux.controller=true
    // for the one that needs a person holding a controller). -Preflux.masterVolumeTests=true runs the one that changes
    // the real system volume and puts it back.
    for (name in listOf("reflux.windowTests", "reflux.screenshots", "reflux.controller", "reflux.masterVolumeTests")) {
        providers.gradleProperty(name).orNull?.let { systemProperty(name, it) }
    }
}
