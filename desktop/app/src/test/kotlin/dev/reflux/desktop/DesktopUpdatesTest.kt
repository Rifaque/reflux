package dev.reflux.desktop

import dev.reflux.core.update.InstallKind
import dev.reflux.core.update.ReleaseKeys
import dev.reflux.core.update.TrustedKeys
import java.security.KeyPairGenerator
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** UPD-03, UPD-04: which kind of installation a desktop Reflux is, from the files around its launcher. */
class DesktopUpdatesTest {
    private fun kind(os: String, launcher: String?, osRelease: String? = null, vararg present: String) =
        DesktopUpdates.install(os, launcher?.let(Path::of), osRelease, { null }) { path -> present.any { path.toString().replace('\\', '/').endsWith(it) } }

    @Test
    fun aBuildRunFromSourcesIsNotUpdated() {
        assertEquals(InstallKind.DEVELOPMENT, kind("Windows 11", null))
        assertEquals(InstallKind.DEVELOPMENT, kind("Mac OS X", "/Applications/Reflux/bin/Reflux"))
    }

    @Test
    fun windowsSetupLeavesItsOwnFiles() {
        assertEquals(InstallKind.WINDOWS_SETUP, kind("Windows 11", "C:/Users/a/AppData/Local/Programs/Reflux/Reflux.exe", null, "Reflux/unins000.exe"))
        assertEquals(InstallKind.WINDOWS_ZIP, kind("Windows 11", "C:/Tools/Reflux/Reflux.exe"))
    }

    @Test
    fun linuxFormatsComeFromTheMarkerAndTheDistribution() {
        val launcher = "/opt/reflux/bin/Reflux"
        assertEquals(InstallKind.LINUX_TARBALL, kind("Linux", launcher, "ID=ubuntu"))
        assertEquals(InstallKind.LINUX_SETUP, kind("Linux", launcher, "ID=fedora", "reflux/lib/installed-by-setup"))
        assertEquals(InstallKind.LINUX_DEB, kind("Linux", launcher, "ID=ubuntu\nID_LIKE=debian", "reflux/lib/installed-by-package"))
        assertEquals(InstallKind.LINUX_RPM, kind("Linux", launcher, "ID=fedora", "reflux/lib/installed-by-package"))
        assertEquals(InstallKind.LINUX_ARCH, kind("Linux", launcher, "ID=arch", "reflux/lib/installed-by-package"))
    }
    private fun sandboxed(launcher: String, env: Map<String, String>, vararg present: String) =
        DesktopUpdates.install("Linux", Path.of(launcher), "ID=ubuntu", env::get) { path -> present.any { path.toString().replace('\\', '/').endsWith(it) } }

    @Test
    fun aFlatpakIsKnownByItsSandbox() {
        assertEquals(InstallKind.LINUX_FLATPAK, sandboxed("/app/reflux/bin/Reflux", mapOf("FLATPAK_ID" to "dev.rsxdevelops.reflux")))
        assertEquals(InstallKind.LINUX_FLATPAK, sandboxed("/app/reflux/bin/Reflux", emptyMap(), "/.flatpak-info"))
    }

    @Test
    fun anAppImageIsKnownByItsRuntimeAndNotByAnInheritedVariable() {
        val runtime = mapOf("APPIMAGE" to "/home/a/Reflux.AppImage", "APPDIR" to "/tmp/.mount_Reflux")
        assertEquals(InstallKind.LINUX_APPIMAGE, sandboxed("/tmp/.mount_Reflux/usr/bin/Reflux", runtime))
        assertEquals(InstallKind.LINUX_APPIMAGE, sandboxed("/tmp/x/bin/Reflux", mapOf("APPIMAGE" to "/home/a/Reflux.AppImage")))
        // Reflux from an archive, started by a program that is itself an AppImage.
        assertEquals(InstallKind.LINUX_TARBALL, sandboxed("/opt/reflux/bin/Reflux", runtime))
    }

    @Test
    fun aBuildWithoutTheUpdateKeysIsGivenNoWayToTheWebsite() {
        val none = DesktopUpdates.support(InstallKind.WINDOWS_SETUP, ReleaseKeys.trusted(ReleaseKeys.PLACEHOLDER, ReleaseKeys.PLACEHOLDER), "notes")
        assertNull(none.fetcher)
        assertEquals("notes", none.whatsNew)
        val pair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair() // made here, gone with the test
        val keyed = DesktopUpdates.support(InstallKind.WINDOWS_SETUP, TrustedKeys(listOf(pair.public.encoded.takeLast(32).toByteArray())), null)
        assertNotNull(keyed.fetcher)
        assertEquals(1, keyed.keys.keys.size)
    }

}
