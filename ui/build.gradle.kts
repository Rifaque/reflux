plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

// The Android variant exists where there is an Android SDK to build it with (see settings.gradle.kts).
val refluxAndroid: Boolean by extra
if (refluxAndroid) apply(plugin = "com.android.kotlin.multiplatform.library")

/**
 * The About page's notices, generated from `legal/` (components.txt and the license texts beside it) and from
 * Reflux's own NOTICE and LICENSE (GPL-3.0-or-later), so the application shows exactly what is checked in.
 */
abstract class GenerateNotices : DefaultTask() {
    @get:InputDirectory
    abstract val legal: DirectoryProperty

    /** Reflux's notice: its copyright line first, then that it is GPL-3.0-or-later and where its source is. */
    @get:InputFiles
    @get:Optional
    abstract val notice: RegularFileProperty

    /** The license itself, the GNU GPL version 3, shown whole after the notice. */
    @get:InputFiles
    @get:Optional
    abstract val license: RegularFileProperty

    /** Whether the Android build has the software sound decoders: their lines are Android's then, and nobody's otherwise. */
    @get:Input
    abstract val softwareAudio: Property<Boolean>

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun generate() {
        fun literal(text: String) = "\"" + text.replace("\r\n", "\n").replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$").replace("\n", "\\n") + "\""
        val lines = legal.file("components.txt").get().asFile.readLines().filter { it.isNotBlank() && !it.startsWith("#") }.map { it.split("|").map(String::trim) }
            .mapNotNull { fields ->
                val targets = fields[3].split(" ").mapNotNull { if (it != "android-software-audio") it else "android".takeIf { softwareAudio.get() } }
                if (targets.isEmpty()) null else fields.take(3) + targets.joinToString(" ") + fields.drop(4)
            }
        val texts = legal.dir("licenses").get().asFile.listFiles { file -> file.name.endsWith(".txt") }!!.sortedBy { it.name }
        val known = texts.map { it.name }.toSet()
        val components = lines.map { (name, spdx, files, targets, _, note) ->
            val named = files.split(" ").filter(String::isNotEmpty)
            named.firstOrNull { it !in known }?.let { throw GradleException("legal/components.txt: $name names $it, which is not in legal/licenses") }
            val platforms = targets.split(" ").filter(String::isNotEmpty).joinToString(", ") { "NoticeTarget.${it.uppercase()}" }
            "        ThirdPartyComponent(${literal(name)}, ${literal(spdx)}, listOf(${named.joinToString(", ") { literal(it) }}), setOf($platforms), ${note.takeIf(String::isNotEmpty)?.let(::literal) ?: "null"}),"
        }
        // The readable credits (legal/credits.txt): what Reflux is built on and works with, by name and role.
        val credits = legal.file("credits.txt").get().asFile.takeIf { it.exists() }?.readLines().orEmpty()
            .filter { it.isNotBlank() && !it.startsWith("#") }.map { it.split("|").map(String::trim) }.map { fields ->
                if (fields.size != 4) throw GradleException("legal/credits.txt: \"${fields.first()}\" needs four fields: name | role | targets | note")
                val platforms = fields[2].split(" ").filter(String::isNotEmpty).joinToString(", ") { "NoticeTarget.${it.uppercase()}" }
                "        TechnologyCredit(${literal(fields[0])}, ${literal(fields[1])}, setOf($platforms), ${fields[3].takeIf(String::isNotEmpty)?.let(::literal) ?: "null"}),"
            }
        val own = listOfNotNull(notice, license).mapNotNull { it.orNull?.asFile?.takeIf { file -> file.exists() }?.readText()?.trim() }
            .takeIf { it.isNotEmpty() }?.joinToString("\n\n")
        val file = output.get().file("dev/reflux/ui/legal/NoticeData.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            buildString {
                append("package dev.reflux.ui.legal\n\n")
                append("/** Generated from legal/ by the ui build (GenerateNotices); never edited. */\n")
                append("internal object NoticeData {\n")
                append("    val components: List<ThirdPartyComponent> = listOf(\n").append(components.joinToString("\n")).append("\n    )\n\n")
                append("    val credits: List<TechnologyCredit> = listOf(\n").append(credits.joinToString("\n")).append("\n    )\n\n")
                append("    val refluxLicense: String? = ").append(own?.let(::literal) ?: "null").append("\n\n")
                append("    fun text(file: String): String? = when (file) {\n")
                texts.forEach { append("        ${literal(it.name)} -> Texts.").append(it.nameWithoutExtension.replace(Regex("[^A-Za-z0-9]"), "_").uppercase()).append('\n') }
                append("        else -> null\n    }\n\n")
                // Constants of their own object: loaded when a notice is opened, not with the About page.
                // A class file holds a constant of at most 64 KB, and some license texts are longer (the GCC runtime's),
                // so each text is kept in pieces and joined when it is read.
                append("    private object Texts {\n")
                texts.forEach { text ->
                    val name = text.nameWithoutExtension.replace(Regex("[^A-Za-z0-9]"), "_").uppercase()
                    val pieces = text.readText().chunked(12_000)
                    pieces.forEachIndexed { i, piece -> append("        private const val ${name}_$i = ").append(literal(piece)).append('\n') }
                    append("        val $name: String get() = arrayOf(${pieces.indices.joinToString(", ") { "${name}_$it" }}).joinToString(\"\")\n")
                }
                append("    }\n}\n")
            },
        )
    }

    private operator fun <T> List<T>.component6(): T = this[5]
}

val generateNotices by tasks.registering(GenerateNotices::class) {
    legal.set(rootProject.layout.projectDirectory.dir("legal"))
    notice.set(rootProject.layout.projectDirectory.file("NOTICE"))
    license.set(rootProject.layout.projectDirectory.file("LICENSE"))
    softwareAudio.set(rootProject.extra["reflux.softwareAudio"] as Boolean)
    output.set(layout.buildDirectory.dir("generated/notices"))
}

kotlin {
    jvmToolchain(21)
    jvm()
    if (refluxAndroid) {
        extensions.configure<com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget> {
            namespace = "dev.reflux.ui"
            compileSdk = 37
            minSdk = 26
        }
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generateNotices)
        }
        commonMain.dependencies {
            api(project(":core"))
            api(project(":library"))
            api(project(":design"))
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.ui)
            implementation(libs.compose.animation)
            implementation(libs.kotlinx.coroutines.core)
        }
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
            implementation(project(":sources:local"))
            implementation(project(":metadata:trakt")) // its real attribution, for the About page's tests
        }
    }
}

tasks.withType<Test>().configureEach {
    // How long one test body may run (kotlinx-coroutines-test, which the Compose test harness runs on; its default is a
    // minute). Tests that move the clock past the player's controls hiding render every frame of it in software: about
    // 12 s on a desktop, 45 s in a 4-CPU container, more than a minute on GitHub's runner (M7's first hosted runs).
    // Nothing takes this long when it works, and a test that hangs still fails.
    systemProperty("kotlinx.coroutines.test.default_timeout", "5m")
    // The layout tests measure text, and Reflux draws with the machine's own sans-serif: on Linux it is the one CI measures
    // with (tools/ci/fonts.conf, Liberation Sans) whoever runs them, unless they say otherwise (B-089).
    if (System.getProperty("os.name").startsWith("Linux") && !providers.environmentVariable("FONTCONFIG_FILE").filter { it.isNotBlank() }.isPresent) {
        environment("FONTCONFIG_FILE", rootProject.layout.projectDirectory.file("tools/ci/fonts.conf").asFile.absolutePath)
        inputs.file(rootProject.layout.projectDirectory.file("tools/ci/fonts.conf")).withPathSensitivity(PathSensitivity.NONE).withPropertyName("fonts.conf")
    }
    // -Preflux.screenshots=<dir> makes the screen tests save what they rendered, for visual review.
    providers.gradleProperty("reflux.screenshots").orNull?.let { systemProperty("reflux.screenshots", it) }
    // -Preflux.paintEveryFrame=true paints every frame a test passes through, not only those it looks at (PixelsWhenRead).
    providers.gradleProperty("reflux.paintEveryFrame").orNull?.let { systemProperty("reflux.paintEveryFrame", it) }
    // -Preflux.perf=true runs the screen-entry measurements on a large library (ScreenEntryPerformanceTest), skipped otherwise.
    providers.gradleProperty("reflux.perf").orNull?.let { systemProperty("reflux.perf", it) }
    // -Preflux.showcase=<dir> renders the website's product images (WebsiteShowcaseTest) from the artwork in <dir>/art.
    providers.gradleProperty("reflux.showcase").orNull?.let { systemProperty("reflux.showcase", it) }
    // How many JVMs share the test classes: they are independent, and nothing is left out or run twice. A third of the processors
    // and at most six, where more were no faster; one where CI is set, whose runners each have a shard (B-079).
    // -Preflux.testForks=<n> says another number.
    maxParallelForks = providers.gradleProperty("reflux.testForks").orNull?.toIntOrNull()?.takeIf { it > 0 }
        ?: if (providers.environmentVariable("CI").isPresent) 1 else (Runtime.getRuntime().availableProcessors() / 3).coerceIn(1, 6)
}

// -Preflux.uiTestShard=<n> runs one shard of the UI tests: the classes tools/ci/ui-test-shards.txt gives it, or, for the last,
// every class the file gives to no other. Without it the task is the whole suite, as everywhere but in CI's UI test jobs. By
// class file, so a name is that class and not another that begins with it, and the shards can neither overlap nor leave one out.
providers.gradleProperty("reflux.uiTestShard").orNull?.let { wanted ->
    val plan = providers.fileContents(rootProject.layout.projectDirectory.file("tools/ci/ui-test-shards.txt")).asText.get()
        .lines().map { it.substringBefore('#').trim().split(' ').filter(String::isNotEmpty) }.filter { it.isNotEmpty() }
    val shards = plan.single { it[0] == "shards" }[1].toInt()
    val shard = wanted.toIntOrNull()?.takeIf { it in 1..shards } ?: throw GradleException("-Preflux.uiTestShard=$wanted is not 1 to $shards")
    val named = plan.filter { it[0].toIntOrNull() != null }.groupBy({ it[0].toInt() }, { it[1].replace('.', '/') + ".class" })
    tasks.named<Test>("jvmTest") {
        if (shard < shards) include(named.getValue(shard)) else exclude(named.values.flatten())
        // Each test as it ends, so that a run that is stopped says how far it came and how long each took.
        testLogging {
            events("passed", "skipped", "failed")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            showStandardStreams = false
        }
    }
}
