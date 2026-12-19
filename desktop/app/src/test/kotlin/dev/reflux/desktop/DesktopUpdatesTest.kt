package dev.reflux.desktop

import dev.reflux.core.update.InstallKind
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals

/** UPD-03, UPD-04: which kind of installation a desktop Reflux is, from the files around its launcher. */
class DesktopUpdatesTest {
    private fun kind(os: String, launcher: String?, osRelease: String? = null, vararg present: String) =
        DesktopUpdates.install(os, launcher?.let(Path::of), osRelease) { path -> present.any { path.toString().replace('\\', '/').endsWith(it) } }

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
        assertEquals(InstallKind.LINUX_DEB, kind("Linux", launcher, "ID=ubuntu\nID_LIKE=debian", "reflux/lib/installed-by-package"))
        assertEquals(InstallKind.LINUX_RPM, kind("Linux", launcher, "ID=fedora", "reflux/lib/installed-by-package"))
        assertEquals(InstallKind.LINUX_ARCH, kind("Linux", launcher, "ID=arch", "reflux/lib/installed-by-package"))
    }
}
