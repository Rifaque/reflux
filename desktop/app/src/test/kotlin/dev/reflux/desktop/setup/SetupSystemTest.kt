package dev.reflux.desktop.setup

import dev.reflux.desktop.LinuxDesktopEntry
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.GZIPInputStream
import kotlin.io.path.createDirectories
import kotlin.io.path.name
import kotlin.io.path.writeText
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** What Setup finds on a computer, and the packages it makes. The packages are installed by their own managers in tools/packaging/linux/setup-packages.sh. */
class SetupSystemTest {
    private val root: Path = Files.createTempDirectory("setup-system").toRealPath()
    private val home = root.resolve("home/a").createDirectories()
    private val places = SetupPlaces(home, home.resolve(".local/share").createDirectories(), home.resolve(".local/share/reflux"), null)

    @AfterTest
    fun clear() { root.toFile().deleteRecursively() }

    private fun put(path: String, text: String = "") = root.resolve(path).also { it.parent.createDirectories() }.also { it.writeText(text) }

    private fun computer(osRelease: String): SetupComputer { put("etc/os-release", osRelease); return SetupComputer.read(mapOf("XDG_CURRENT_DESKTOP" to "KDE"), root) }

    @Test
    fun theDistributionDecidesWhichManagerIsOffered() {
        val all: (String) -> Boolean = { true }
        val of = mapOf(
            "ID=ubuntu\nID_LIKE=debian\nPRETTY_NAME=\"Ubuntu 26.04\"" to SetupPackage.APT, "ID=debian" to SetupPackage.APT, "ID=linuxmint\nID_LIKE=\"ubuntu debian\"" to SetupPackage.APT,
            "ID=fedora" to SetupPackage.DNF, "ID=\"rocky\"\nID_LIKE=\"rhel centos fedora\"" to SetupPackage.DNF, "ID=cachyos\nID_LIKE=arch" to SetupPackage.PACMAN,
            "ID=opensuse-tumbleweed\nID_LIKE=\"opensuse suse\"" to null, "" to null,
        )
        for ((text, kind) in of) assertEquals(kind, SetupPackage.of(computer(text), exists = all), text)
        assertNull(SetupPackage.of(computer("ID=ubuntu")) { "pkexec" !in it }, "not where nobody can ask for a password")
        put("run/ostree-booted")
        assertNull(SetupPackage.of(computer("ID=fedora"), exists = all), "not on a system that is one image")
        assertEquals(emptyList(), SetupLibrary.of(computer("ID=fedora"), exists = all)!!.command)
    }

    @Test
    fun whoOwnsAnotherRefluxIsAskedOfTheManagers() {
        assertEquals(emptyList(), SetupOther.find(places, null, root) { error("nothing is run where nothing is there") })
        put("opt/reflux/bin/Reflux"); put("opt/reflux/lib/${LinuxDesktopEntry.PACKAGED_MARK}", "arch")
        val found = SetupOther.find(places, null, root) { command -> if (command.first() == "pacman") 0 to if (command[1] == "-Q") "reflux 0.9.0beta.4-1" else "owned" else null }
        assertEquals(listOf<SetupOther>(SetupOther.Package("Pacman", "sudo pacman -R reflux", "0.9.0beta.4-1")), found)
        assertEquals("a package manager", (SetupOther.find(places, null, root) { 1 to "" }.single() as SetupOther.Package).manager)
    }

    @Test
    fun aFlatpakAndAPortableRefluxAreSeen() {
        root.resolve("var/lib/flatpak/app/${SetupOther.FLATPAK}").createDirectories()
        val program = put("home/a/Reflux 1/bin/Reflux")
        if (java.io.File.separatorChar == '/') {
            places.entry.parent.createDirectories()
            places.entry.writeText(LinuxDesktopEntry.setupEntry(program.parent.parent)!!)
        }
        val found = SetupOther.find(places, null, root) { error("no manager is asked") }
        assertEquals("flatpak uninstall ${SetupOther.FLATPAK}", (found.first() as SetupOther.Flatpak).remove)
        if (java.io.File.separatorChar == '/') {
            assertEquals(program, (found.last() as SetupOther.Portable).program)
            assertEquals(1, SetupOther.find(places, program.parent.parent, root) { null }.size, "Setup's own is not another")
        }
    }

    private fun payload(): Path {
        val deep = "lib/" + "a-long-folder-name/".repeat(6) + "file"
        for (name in listOf("bin/Reflux", "bin/install-desktop-entry", "lib/Reflux.png", "lib/app/a.jar", deep, SetupEngine.MANIFEST, "lib/${SetupEngine.SETUP_MARK}")) put("image/$name", "$name\n")
        return root.resolve("image")
    }

    private fun tar(bytes: ByteArray): Map<String, ByteArray> {
        val found = linkedMapOf<String, ByteArray>()
        var at = 0; var long: String? = null
        fun text(from: Int, size: Int) = String(bytes, at + from, size).substringBefore('\u0000')
        while (bytes[at] != 0.toByte()) {
            val size = text(124, 11).toInt(8)
            val sum = text(148, 6).toInt(8)
            assertEquals(sum, (0 until 512).sumOf { if (it in 148..155) 32 else bytes[at + it].toInt() and 0xFF })
            val body = bytes.copyOfRange(at + 512, at + 512 + size)
            if (bytes[at + 156] == 'L'.code.toByte()) long = String(body).substringBefore('\u0000') else { found[long ?: text(0, 100)] = body; long = null }
            at += 512 + (size + 511) / 512 * 512
        }
        return found
    }

    private fun gunzip(bytes: ByteArray) = GZIPInputStream(bytes.inputStream()).readBytes()

    @Test
    fun theDebHoldsRefluxAndNoScripts() {
        val file = SetupPackage.APT.make(payload(), "0.9.0-beta.5", root)
        assertEquals("reflux-0.9.0~beta.5.deb", file.name)
        val bytes = Files.readAllBytes(file)
        val parts = linkedMapOf<String, ByteArray>(); var at = 8
        while (at < bytes.size) { val size = String(bytes, at + 48, 10).trim().toInt(); parts[String(bytes, at, 16).trim()] = bytes.copyOfRange(at + 60, at + 60 + size); at += 60 + size + size % 2 }
        assertEquals(listOf("debian-binary", "control.tar.gz", "data.tar.gz"), parts.keys.toList())
        val control = tar(gunzip(parts.getValue("control.tar.gz")))
        assertEquals(setOf("./control", "./md5sums"), control.keys, "nothing of Setup's runs as root")
        assertTrue("Version: 0.9.0~beta.5\n" in String(control.getValue("./control")) && "libmpv2 | libmpv1" in String(control.getValue("./control")))
        val data = tar(gunzip(parts.getValue("data.tar.gz")))
        assertContentEquals("bin/Reflux\n".toByteArray(), data["./opt/reflux/bin/Reflux"])
        assertContentEquals("deb\n".toByteArray(), data["./opt/reflux/lib/installed-by-package"])
        assertTrue(data.keys.any { it.length > 100 && it.endsWith("/file") }, "a long name is whole")
        for (not in listOf("bin/install-desktop-entry", SetupEngine.MANIFEST, "lib/${SetupEngine.SETUP_MARK}")) assertFalse("./opt/reflux/$not" in data, not)
        assertTrue(data.keys.all { it.startsWith("./opt/reflux/") || it.startsWith("./usr/share/") }, data.keys.toString())
        assertEquals(setOf("made", file.name), Files.list(file.parent).use { all -> all.map { it.name }.toList() }.toSet())
        assertFalse(Files.list(file.parent.resolve("made")).use { all -> all.anyMatch { it.name.endsWith(".gz") } }, "no half-made file is left")
    }

    @Test
    fun theArchPackageAndTheRpmAreOfTheirKind() {
        val arch = SetupPackage.PACMAN.make(payload(), "0.9.0-beta.5", root)
        val files = tar(gunzip(Files.readAllBytes(arch)))
        assertEquals(".PKGINFO", files.keys.first())
        assertTrue("pkgver = 0.9.0beta.5-1\n" in String(files.getValue(".PKGINFO")))
        assertTrue("opt/reflux/bin/Reflux" in files)
        val rpm = Files.readAllBytes(SetupPackage.DNF.make(root.resolve("image"), "0.9.0-beta.5", root))
        assertContentEquals(byteArrayOf(0xED.toByte(), 0xAB.toByte(), 0xEE.toByte(), 0xDB.toByte()), rpm.copyOf(4))
        assertEquals("reflux-0.9.0~beta.5-1", String(rpm, 10, 66).substringBefore('\u0000'))
    }

    @Test
    fun aPackageGivenUpLeavesNothing() {
        val image = payload()
        val before = Files.list(root).use { it.count() }
        for (kind in SetupPackage.entries) kotlin.test.assertFailsWith<SetupCancelled> { kind.make(image, "1.0.0", root, cancelled = { true }) }
        assertEquals(before, Files.list(root).use { it.count() })
    }
}
