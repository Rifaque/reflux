package dev.reflux.desktop.setup

import dev.reflux.desktop.LinuxDesktopEntry
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import java.security.DigestInputStream
import java.security.DigestOutputStream
import java.security.MessageDigest
import java.util.zip.Deflater
import java.util.zip.GZIPOutputStream

/**
 * Reflux for everyone on the computer: Setup makes the package here, from the files it carries, and the system's own package manager
 * installs it, owns it and removes it. Setup never writes outside the home itself. The package is what Reflux's own packages are:
 * `/opt/reflux`, a menu entry and an icon. It has no scripts, so nothing of Setup's runs as root.
 */
internal enum class SetupPackage(val manager: String, private val program: String, private val mark: String, private val extension: String, private val family: Set<String>) {
    APT("APT", "/usr/bin/apt-get", "deb", "deb", setOf("debian", "ubuntu")) {
        override fun versionOf(version: String) = version.replaceFirst("-", "~")
        override fun arguments(file: String, again: Boolean) = listOf("install", "-y") + (if (again) listOf("--reinstall") else emptyList()) + file
        override fun write(files: List<Item>, version: String, out: OutputStream) = Deb.write(files, versionOf(version), out)
    },
    DNF("DNF", "/usr/bin/dnf", "rpm", "rpm", setOf("fedora", "rhel", "centos")) {
        override fun versionOf(version: String) = version.replaceFirst("-", "~")
        override fun arguments(file: String, again: Boolean) = listOf(if (again) "reinstall" else "install", "-y", file)
        override fun write(files: List<Item>, version: String, out: OutputStream) = Rpm.write(files, versionOf(version), out)
    },
    PACMAN("Pacman", "/usr/bin/pacman", "arch", "pkg.tar.gz", setOf("arch")) {
        override fun versionOf(version: String) = version.replaceFirst("-", "")
        override fun arguments(file: String, again: Boolean) = listOf("-U", "--noconfirm", file)
        override fun write(files: List<Item>, version: String, out: OutputStream) = Pacman.write(files, versionOf(version), out)
    };

    /** The version as this format sorts it, a beta before its release: the same as in the packages Reflux has published. */
    abstract fun versionOf(version: String): String

    /** The product's version in one of this format's, without its release. */
    fun upstream(version: String): String = version.substringBeforeLast("-1").replaceFirst("~", "-").replace(Regex("""^(\d+\.\d+\.\d+)(alpha|beta|rc)"""), "$1-$2")

    protected abstract fun arguments(file: String, again: Boolean): List<String>
    protected abstract fun write(files: List<Item>, version: String, out: OutputStream)

    /** What is run after the system's own question, and nothing else. */
    fun command(file: Path, again: Boolean): List<String> = listOf(PKEXEC, program) + arguments(file.toString(), again)

    /** Removes Reflux and nothing besides: what came with it may be somebody's by now. */
    fun removal(): List<String> = listOf(PKEXEC, program) + when (this) {
        APT -> listOf("remove", "-y", "reflux")
        DNF -> listOf("remove", "-y", "--setopt=clean_requirements_on_remove=False", "reflux")
        PACMAN -> listOf("-R", "--noconfirm", "reflux")
    }

    /** Makes the package of the Reflux in [payload] in a new folder under [temp], which the package manager can read. */
    fun make(payload: Path, version: String, temp: Path = Path.of(System.getProperty("java.io.tmpdir")), cancelled: () -> Boolean = { false }, progress: (Float) -> Unit = {}): Path {
        val folder = Files.createTempDirectory(temp, "reflux-setup-")
        runCatching { folder.toFile().run { setReadable(true, false); setExecutable(true, false) } }
        val file = folder.resolve("reflux-${versionOf(version)}.$extension")
        try {
            val files = items(payload, folder.resolve("made"), mark)
            Files.newOutputStream(file).buffered(1 shl 16).use { out ->
                val whole = files.sumOf { it.size }.coerceAtLeast(1)
                var done = 0L
                val watched = files.map { item ->
                    item.copy(read = {
                        if (cancelled()) throw SetupCancelled()
                        progress(done.toFloat() / whole)
                        done += item.size
                    })
                }
                write(watched, version, out)
            }
            file.toFile().setReadable(true, false)
            return file
        } catch (e: Throwable) {
            folder.toFile().deleteRecursively()
            throw e
        }
    }

    /** One path of the package: a folder, a file with its bytes at [from], or a link to [link]. */
    data class Item(val path: String, val from: Path?, val link: String?, val runs: Boolean, val size: Long, val read: () -> Unit = {}) {
        val folder get() = from == null && link == null
        val mode get() = when { link != null -> 0xA1FF; folder -> 0x41ED; runs -> 0x81ED; else -> 0x81A4 }
        fun copyTo(out: OutputStream) { read(); Files.copy(from!!, out) }
        fun digest(name: String): String = MessageDigest.getInstance(name).let { digest ->
            DigestInputStream(Files.newInputStream(from!!), digest).use { it.copyTo(OutputStream.nullOutputStream(), 1 shl 16) }
            digest.digest().hex()
        }
    }

    companion object {
        const val FOLDER = "/opt/reflux"

        /** The desktop's way of asking for a password, and the terminal's. */
        const val PKEXEC = "/usr/bin/pkexec"
        const val SUDO = "/usr/bin/sudo"

        /** The one for this computer, where its program and the system's own question are there and packages are added the ordinary way. */
        fun of(computer: SetupComputer, askers: List<String> = listOf(PKEXEC), exists: (String) -> Boolean = { Files.isExecutable(Path.of(it)) }): SetupPackage? =
            entries.firstOrNull { kind -> computer.ids.any { it in kind.family } }?.takeIf { !computer.readOnly && exists(it.program) && askers.any(exists) }

        val ENTRY = """
            [Desktop Entry]
            Type=Application
            Name=Reflux
            GenericName=Media Player
            Comment=Play and organise your own films and shows
            Exec=$FOLDER/bin/Reflux
            Icon=reflux
            Terminal=false
            StartupNotify=false
            StartupWMClass=reflux
            Categories=AudioVideo;Video;Player;
            Keywords=movies;films;shows;tv;player;jellyfin;plex;
        """.trimIndent() + "\n"

        /** Every path of the package in order, each folder before what is in it. [made] is where the files of Setup's own making are kept. */
        private fun items(payload: Path, made: Path, mark: String): List<Item> {
            Files.createDirectories(made)
            fun own(name: String, text: String) = made.resolve(name).also { Files.writeString(it, text) }
            val found = sortedMapOf<String, Item>()
            fun put(path: String, from: Path) {
                val link = if (Files.isSymbolicLink(from)) Files.readSymbolicLink(from).toString() else null
                found[path] = Item(path, from.takeIf { link == null }, link, Files.isExecutable(from), if (link == null) Files.size(from) else link.toByteArray().size.toLong())
                // Folders the system has already are not the package's.
                var up = path.substringBeforeLast('/')
                while (up.startsWith(FOLDER)) { found[up] = Item(up, null, null, true, 0); up = up.substringBeforeLast('/') }
            }
            Files.walk(payload).use { all ->
                all.filter { !Files.isDirectory(it, LinkOption.NOFOLLOW_LINKS) }.forEach { file ->
                    val name = payload.relativize(file).joinToString("/")
                    if (name != "bin/install-desktop-entry" && name != SetupEngine.MANIFEST && name != "lib/${SetupEngine.SETUP_MARK}") put("$FOLDER/$name", file)
                }
            }
            put("$FOLDER/lib/${LinuxDesktopEntry.PACKAGED_MARK}", own("mark", "$mark\n"))
            put("/usr/share/applications/reflux.desktop", own("reflux.desktop", ENTRY))
            put("/usr/share/icons/hicolor/512x512/apps/reflux.png", payload.resolve("lib/Reflux.png"))
            return found.values.toList()
        }
    }
}

private const val ABOUT = "Media player for your own films and shows"
private const val SITE = "https://reflux.rsxdevelops.dev"
private const val MAKER = "RSX Develops <support@rsxdevelops.dev>"

private fun ByteArray.hex() = joinToString("") { "%02x".format(it) }
private fun now() = System.currentTimeMillis() / 1000

private fun quick(out: OutputStream) = object : GZIPOutputStream(out, 1 shl 16) { init { def.setLevel(Deflater.BEST_SPEED) } }

/** A tar as GNU's and libarchive's read it; a name over 100 bytes is in an entry of its own before it. */
private class Tar(private val out: OutputStream) {
    private val time = now()

    fun file(name: String, bytes: ByteArray, mode: Int = 0x1A4) { head(name, mode, bytes.size.toLong(), '0', ""); out.write(bytes); pad(bytes.size.toLong()) }

    fun item(name: String, item: SetupPackage.Item) = when {
        item.folder -> head("$name/", 0x1ED, 0, '5', "")
        item.link != null -> head(name, 0x1FF, 0, '2', item.link)
        else -> { head(name, item.mode and 0xFFF, item.size, '0', ""); item.copyTo(out); pad(item.size) }
    }

    fun end() = out.write(ByteArray(1024))

    private fun head(name: String, mode: Int, size: Long, type: Char, link: String) {
        val bytes = name.toByteArray()
        require(link.toByteArray().size <= 100) { "a link's target is too long: $link" }
        if (bytes.size > 100) { block("././@LongLink".toByteArray(), 0, bytes.size + 1L, 'L', ""); out.write(bytes); out.write(0); pad(bytes.size + 1L) }
        block(bytes.copyOf(minOf(bytes.size, 100)), mode, size, type, link)
    }

    private fun block(name: ByteArray, mode: Int, size: Long, type: Char, link: String) {
        val block = ByteArray(512)
        fun put(at: Int, bytes: ByteArray) = bytes.copyInto(block, at)
        fun octal(at: Int, width: Int, value: Long) = put(at, value.toString(8).padStart(width - 1, '0').toByteArray())
        put(0, name); octal(100, 8, mode.toLong()); octal(108, 8, 0); octal(116, 8, 0); octal(124, 12, size); octal(136, 12, time)
        put(148, "        ".toByteArray()); block[156] = type.code.toByte(); put(157, link.toByteArray()); put(257, "ustar  ".toByteArray()); put(265, "root".toByteArray()); put(297, "root".toByteArray())
        val sum = block.sumOf { it.toInt() and 0xFF }
        put(148, (sum.toString(8).padStart(6, '0') + "\u0000 ").toByteArray())
        out.write(block)
    }

    private fun pad(size: Long) = out.write(ByteArray(((512 - size % 512) % 512).toInt()))
}

private object Deb {
    /** What the runtime in the archive needs of a Debian or Ubuntu, each under the names it has had; and libmpv. */
    private const val NEEDS = "libmpv2 | libmpv1, libc6, libasound2t64 | libasound2, libfontconfig1, libfreetype6, libgl1, libx11-6, libxext6, libxi6, libxrender1, libxtst6, zlib1g, fonts-dejavu-core"

    fun write(files: List<SetupPackage.Item>, version: String, out: OutputStream) {
        val control = "Package: reflux\nVersion: $version\nSection: video\nMaintainer: $MAKER\nPriority: optional\nArchitecture: amd64\nDepends: $NEEDS\n" +
            "Recommends: libsecret-tools, libnotify-bin\nInstalled-Size: ${files.sumOf { it.size } / 1024}\nHomepage: $SITE\nDescription: $ABOUT\n" +
            " Reflux finds the films and shows in your folders and on your servers,\n identifies them, and plays them with mpv.\n"
        val sums = files.filter { it.from != null }.joinToString("") { "${it.digest("MD5")}  ${it.path.drop(1)}\n" }
        val first = ByteArrayOutputStream().also { bytes -> quick(bytes).use { gz -> Tar(gz).run { file("./control", control.toByteArray()); file("./md5sums", sums.toByteArray()); end() } } }.toByteArray()
        // An ar entry says its length before its bytes, so the large part is made first.
        val data = Files.createTempFile(files.first { it.path.endsWith(LinuxDesktopEntry.PACKAGED_MARK) }.from!!.parent, "data", ".tar.gz")
        quick(Files.newOutputStream(data)).use { gz -> Tar(gz).run { files.forEach { item("." + it.path, it) }; end() } }
        out.write("!<arch>\n".toByteArray())
        entry(out, "debian-binary", 4); out.write("2.0\n".toByteArray())
        entry(out, "control.tar.gz", first.size.toLong()); out.write(first); if (first.size % 2 == 1) out.write('\n'.code)
        val size = Files.size(data)
        entry(out, "data.tar.gz", size); Files.copy(data, out); if (size % 2 == 1L) out.write('\n'.code)
        Files.delete(data)
    }

    private fun entry(out: OutputStream, name: String, size: Long) =
        out.write((name.padEnd(16) + now().toString().padEnd(12) + "0".padEnd(6) + "0".padEnd(6) + "100644".padEnd(8) + size.toString().padEnd(10) + "`\n").toByteArray())
}

private object Pacman {
    private val NEEDS = listOf("libmpv.so=2-64", "alsa-lib", "fontconfig", "freetype2", "gcc-libs", "glibc", "hicolor-icon-theme", "libglvnd", "libx11", "libxext", "libxi", "libxrender", "libxtst", "zlib", "ttf-dejavu")

    fun write(files: List<SetupPackage.Item>, version: String, out: OutputStream) = quick(out).use { gz ->
        val info = "pkgname = reflux\npkgbase = reflux\npkgver = $version-1\npkgdesc = $ABOUT\nurl = $SITE\nbuilddate = ${now()}\npackager = $MAKER\nsize = ${files.sumOf { it.size }}\narch = x86_64\nlicense = GPL-3.0-or-later\n" +
            NEEDS.joinToString("") { "depend = $it\n" }
        Tar(gz).run { file(".PKGINFO", info.toByteArray()); files.forEach { item(it.path.drop(1), it) }; end() }
    }
}

/** An RPM of the fourth format, as rpm 4.16 and later read it: lead, signature header, header, and a gzipped cpio of the files. Unsigned. */
private object Rpm {
    private const val BIN = 7
    private const val TEXT = 6
    private const val TEXTS = 8
    private const val WORDS = 9
    private val NEEDS = listOf(
        "libmpv.so.2()(64bit)", "libGL.so.1()(64bit)", "libX11.so.6()(64bit)", "libXext.so.6()(64bit)", "libXi.so.6()(64bit)", "libXrender.so.1()(64bit)", "libXtst.so.6()(64bit)",
        "libasound.so.2()(64bit)", "libfontconfig.so.1()(64bit)", "libfreetype.so.6()(64bit)", "libc.so.6()(64bit)", "hicolor-icon-theme",
    )
    private val FEATURES = listOf("CompressedFileNames" to "3.0.4-1", "FileDigests" to "4.6.0-1", "PayloadFilesHavePrefix" to "4.0-1", "TildeInVersions" to "4.10.0-1")

    private class Header(private val region: Int) {
        private class Tag(val number: Int, val type: Int, val count: Int, val align: Int, val bytes: ByteArray)
        private val tags = mutableListOf<Tag>()

        private fun add(number: Int, type: Int, count: Int, align: Int, write: DataOutputStream.() -> Unit) { tags += Tag(number, type, count, align, ByteArrayOutputStream().also { DataOutputStream(it).write() }.toByteArray()) }
        fun text(number: Int, value: String, type: Int = TEXT) = add(number, type, 1, 1) { write(value.toByteArray()); write(0) }
        fun texts(number: Int, values: List<String>) = add(number, TEXTS, values.size, 1) { values.forEach { write(it.toByteArray()); write(0) } }
        fun numbers(number: Int, values: List<Int>) = add(number, 4, values.size, 4) { values.forEach(::writeInt) }
        fun shorts(number: Int, values: List<Int>) = add(number, 3, values.size, 2) { values.forEach(::writeShort) }

        fun bytes(): ByteArray {
            val index = ByteArrayOutputStream()
            val store = ByteArrayOutputStream()
            val entries = DataOutputStream(index)
            for (tag in tags.sortedBy { it.number }) {
                while (store.size() % tag.align != 0) store.write(0)
                for (part in listOf(tag.number, tag.type, store.size(), tag.count)) entries.writeInt(part)
                store.write(tag.bytes)
            }
            // The region: that everything here was made as one, and by whom it may be digested. Its own entry is first, its tail last.
            val tail = store.size()
            DataOutputStream(store).run { writeInt(region); writeInt(BIN); writeInt(-(tags.size + 1) * 16); writeInt(16) }
            return ByteArrayOutputStream().also { out ->
                DataOutputStream(out).run {
                    writeInt(0x8EADE801.toInt()); writeInt(0); writeInt(tags.size + 1); writeInt(store.size())
                    for (part in listOf(region, BIN, tail, 16)) writeInt(part)
                    write(index.toByteArray()); write(store.toByteArray())
                }
            }.toByteArray()
        }
    }

    fun write(files: List<SetupPackage.Item>, version: String, out: OutputStream) {
        val payload = Files.createTempFile(files.first { it.path.endsWith(LinuxDesktopEntry.PACKAGED_MARK) }.from!!.parent, "payload", ".cpio.gz")
        val whole = MessageDigest.getInstance("SHA-256")
        quick(DigestOutputStream(Files.newOutputStream(payload), whole)).use { gz -> cpio(files, gz) }
        val folders = files.map { it.path.substringBeforeLast('/') + "/" }.distinct()
        val time = now().toInt()
        val header = Header(63).apply {
            texts(100, listOf("C"))
            text(1000, "reflux"); text(1001, version); text(1002, "1"); text(1004, ABOUT, WORDS)
            text(1005, "Reflux finds the films and shows in your folders and on your servers, identifies them, and plays them with mpv.", WORDS)
            numbers(1006, listOf(time)); text(1007, "localhost"); numbers(1009, listOf(files.sumOf { it.size }.toInt()))
            text(1011, "RSX Develops"); text(1014, "GPL-3.0-or-later"); text(1015, MAKER); text(1016, "Unspecified", WORDS); text(1020, SITE); text(1021, "linux"); text(1022, "x86_64")
            numbers(1028, files.map { if (it.folder) 4096 else it.size.toInt() }); shorts(1030, files.map { it.mode }); shorts(1033, files.map { 0 }); numbers(1034, files.map { time })
            texts(1035, files.map { if (it.from != null) it.digest("SHA-256") else "" }); texts(1036, files.map { it.link.orEmpty() }); numbers(1037, files.map { 0 })
            texts(1039, files.map { "root" }); texts(1040, files.map { "root" }); text(1044, "reflux-$version-1.src.rpm"); numbers(1045, files.map { -1 })
            texts(1047, listOf("reflux")); numbers(1112, listOf(8)); texts(1113, listOf("$version-1"))
            texts(1049, NEEDS + FEATURES.map { "rpmlib(${it.first})" }); numbers(1048, NEEDS.map { 0 } + FEATURES.map { 0x0100000A }); texts(1050, NEEDS.map { "" } + FEATURES.map { it.second })
            numbers(1095, files.map { 1 }); numbers(1096, files.indices.map { it + 1 }); texts(1097, files.map { "" })
            numbers(1116, files.map { folders.indexOf(it.path.substringBeforeLast('/') + "/") }); texts(1117, files.map { it.path.substringAfterLast('/') }); texts(1118, folders)
            text(1124, "cpio"); text(1125, "gzip"); text(1126, "1"); numbers(5011, listOf(8)); texts(5092, listOf(whole.digest().hex())); numbers(5093, listOf(8))
        }.bytes()
        val signature = Header(62).apply {
            text(269, MessageDigest.getInstance("SHA-1").digest(header).hex()); text(273, MessageDigest.getInstance("SHA-256").digest(header).hex())
            numbers(1000, listOf((header.size + Files.size(payload)).toInt()))
        }.bytes()
        DataOutputStream(out).run {
            write(byteArrayOf(0xED.toByte(), 0xAB.toByte(), 0xEE.toByte(), 0xDB.toByte(), 3, 0)); writeShort(0); writeShort(1)
            write("reflux-$version-1".toByteArray().copyOf(66)); writeShort(1); writeShort(5); write(ByteArray(16))
            write(signature); write(ByteArray((8 - signature.size % 8) % 8)); write(header); flush()
        }
        Files.copy(payload, out)
        Files.delete(payload)
    }

    private fun cpio(files: List<SetupPackage.Item>, out: OutputStream) {
        fun entry(name: String, inode: Int, mode: Int, links: Int, size: Long, bytes: () -> Unit) {
            val said = name.toByteArray()
            val head = "070701" + listOf(inode, mode, 0, 0, links, now().toInt(), size.toInt(), 0, 0, 0, 0, said.size + 1, 0).joinToString("") { "%08X".format(it) }
            out.write(head.toByteArray()); out.write(said); out.write(0); out.write(ByteArray((4 - (111 + said.size) % 4) % 4))
            bytes(); out.write(ByteArray(((4 - size % 4) % 4).toInt()))
        }
        files.forEachIndexed { at, item ->
            entry("." + item.path, at + 1, item.mode, if (item.folder) 2 else 1, item.size) { if (item.from != null) item.copyTo(out) else if (item.link != null) out.write(item.link.toByteArray()) }
        }
        entry("TRAILER!!!", 0, 0, 1, 0) {}
    }
}
