package dev.reflux.core.update

/**
 * How this copy of Reflux was installed, which decides who updates it (UPD-03 to UPD-06). A store build is updated by its
 * store and never by Reflux; a package is updated by its package manager; Reflux itself only tells, and for the Windows
 * installer may hand over (UPD-03).
 */
enum class InstallKind(
    val platform: String,
    /** The kind of file of the release that is this install's, or null where there is none (stores, development). */
    val fileKind: String?,
    /** The store that updates this build, or null. */
    val store: String? = null,
) {
    WINDOWS_SETUP("windows", "setup"),
    WINDOWS_ZIP("windows", "zip"),
    LINUX_SETUP("linux", "setup"),
    LINUX_DEB("linux", "deb"),
    LINUX_RPM("linux", "rpm"),
    LINUX_ARCH("linux", "pacman"),
    LINUX_TARBALL("linux", "tar.gz"),
    LINUX_APPIMAGE("linux", "appimage"),
    LINUX_FLATPAK("linux", "flatpak"),
    GOOGLE_PLAY("android", null, "Google Play"),
    AMAZON_APPSTORE("android", null, "the Amazon Appstore"),

    /** A build run from its sources or a test: nothing updates it and nothing is checked. */
    DEVELOPMENT("", null);

    /** Whether Reflux asks the website about new versions here: where it is the one that tells (UPD-02). */
    val checks: Boolean get() = fileKind != null

    /** Where updates come from, in a sentence, for About and Settings (UPD-05, UPD-06). */
    val updatedThrough: String?
        get() = when {
            store != null -> "Updated through $store."
            this == LINUX_DEB -> "Installed from a .deb package: your package manager updates it."
            this == LINUX_RPM -> "Installed from an .rpm package: your package manager updates it."
            this == LINUX_ARCH -> "Installed from an Arch package: pacman updates it."
            this == LINUX_FLATPAK -> "Installed as a Flatpak: from a repository, Flatpak updates it; from a bundle file, a newer bundle does."
            else -> null
        }

    /**
     * The command that installs [fileName] for this format, to read and copy; Reflux never runs it, a package manager, or
     * anything that asks for elevation (UPD-04, AC-UPD-04-1). Null where there is none (installer, archive).
     */
    fun command(fileName: String): String? = when (this) {
        LINUX_DEB -> "sudo apt install ./$fileName"
        LINUX_RPM -> "sudo dnf install ./$fileName"
        LINUX_ARCH -> "sudo pacman -U ./$fileName"
        else -> null
    }

    /** What to do with the downloaded file, in a sentence, per format. */
    fun howTo(fileName: String): String = when (this) {
        WINDOWS_SETUP -> "Run $fileName. It updates Reflux in place and keeps your library."
        WINDOWS_ZIP -> "Extract $fileName beside the old folder, close Reflux, and start the new one."
        LINUX_SETUP -> "Download $fileName, close Reflux, and open the file (if it doesn't open, make it executable: chmod +x $fileName). It updates Reflux in place and keeps your library."
        LINUX_DEB, LINUX_RPM, LINUX_ARCH -> "Install $fileName with your package manager: ${command(fileName)}"
        LINUX_TARBALL -> "Extract $fileName to a new folder, close Reflux, and start the new one."
        LINUX_APPIMAGE -> "Download $fileName, make it executable (chmod +x $fileName), close Reflux, and run the new file in place of the old one."
        // A sandboxed Reflux cannot tell whether it came from a repository or a bundle file, so both are said.
        LINUX_FLATPAK -> "$FROM_REPOSITORY If you installed a bundle file instead, download $fileName and run: " +
            "flatpak install --reinstall $fileName (add --user if you installed it that way)."
        else -> ""
    }

    /** What to do where the release lists no file for this install; null where there is nothing to do without one. */
    val withoutFile: String?
        get() = when (this) {
            LINUX_FLATPAK -> FROM_REPOSITORY
            // Setup changes nothing a package manager put there, so the package goes first; the library is not the package's.
            LINUX_DEB, LINUX_RPM, LINUX_ARCH ->
                "This version comes as Reflux Setup, not as a package. Remove this one with ${removal()}, then open Reflux Setup. Your library stays."
            LINUX_APPIMAGE -> "This version comes as Reflux Setup. Open it, and it installs Reflux for you with the library you have."
            else -> null
        }

    private fun removal(): String = when (this) {
        LINUX_RPM -> "sudo dnf remove reflux"
        LINUX_ARCH -> "sudo pacman -R reflux"
        else -> "sudo apt remove reflux"
    }

    companion object {
        /** The Flatpak's application ID. */
        const val FLATPAK_ID = "dev.rsxdevelops.reflux"
        private const val FROM_REPOSITORY = "If you installed Reflux from a Flatpak repository, run: flatpak update $FLATPAK_ID."

        /**
         * The Linux install, from what was found: whether a package put it there (`lib/installed-by-package`) and the text of
         * `/etc/os-release`. A package of an unknown family is treated as a .deb, the one Reflux ships first.
         */
        fun linux(packaged: Boolean, osRelease: String?): InstallKind {
            if (!packaged) return LINUX_TARBALL
            val ids = osRelease.orEmpty().lineSequence().filter { it.startsWith("ID=") || it.startsWith("ID_LIKE=") }
                .flatMap { it.substringAfter('=').trim('"', ' ').split(' ') }.toSet()
            return when {
                ids.any { it in setOf("fedora", "rhel", "centos", "suse", "opensuse", "opensuse-leap") } -> LINUX_RPM
                ids.any { it in setOf("arch", "cachyos", "manjaro", "endeavouros") } -> LINUX_ARCH
                else -> LINUX_DEB
            }
        }
    }
}
