package dev.reflux.ui.state

import androidx.compose.ui.graphics.ImageBitmap
import dev.reflux.core.BuildIdentity
import dev.reflux.core.diagnostics.SupportReport
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.SourceId
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.Player
import dev.reflux.library.Offline
import dev.reflux.library.SourceConnections
import dev.reflux.ui.legal.NoticeTarget

/** Decodes artwork for display. Implemented by the platform shell on top of its disk cache and image decoder. */
interface ArtworkLoader {
    /** An already decoded image, for drawing without a placeholder frame. Must not block. */
    fun cached(locator: ArtworkLocator, widthPx: Int): ImageBitmap?

    /** Loads and decodes [locator] at roughly [widthPx] wide, or returns null when it cannot be obtained now. */
    suspend fun load(locator: ArtworkLocator, widthPx: Int): ImageBitmap?

    /** The same picture at another size, to stand in until its own is there. Must not block. */
    fun nearest(locator: ArtworkLocator, widthPx: Int): ImageBitmap? = null

    /** Whether [locator] was asked for a moment ago and could not be had. Must not block. */
    fun unavailable(locator: ArtworkLocator): Boolean = false

    /** Gets [locator] ready before it is shown. What is on the screen goes before it. */
    suspend fun prepare(locator: ArtworkLocator, widthPx: Int) = Unit
}

/**
 * What the device's accessibility settings ask of the interface. Each is what the system reports, never a
 * setting of Reflux's own; where a platform does not say, the default stands.
 */
data class AccessibilityPreferences(
    /** A screen reader is running: what a sighted user finds by moving the pointer has to stay in the tree. */
    val screenReader: Boolean = false,
    /** The user asked for less motion: state changes at once rather than travelling there. */
    val reduceMotion: Boolean = false,
    /** Text size on top of what the toolkit already applies (Android applies the system's own; a desktop does not). */
    val textScale: Float = 1f,
    /** The user asked for less transparency (Windows' "Transparency effects" off): material is drawn opaque. */
    val reduceTransparency: Boolean = false,
    /** The user asked for more contrast (high contrast, high-contrast text): opaque material, stronger content and edges. */
    val highContrast: Boolean = false,
)

/** What came of asking the user for a media folder. */
sealed interface FolderChoice {
    /** The user closed the picker without choosing. */
    data object Cancelled : FolderChoice

    /** The folder is now a read-only source. */
    data class Added(val sourceId: SourceId) : FolderChoice

    /** The folder is already in the library, as (part of) the source named [sourceName]. */
    data class AlreadyInLibrary(val sourceId: SourceId, val sourceName: String) : FolderChoice

    /** [name] exists but cannot be read: missing permissions, or a drive or share that is not connected. */
    data class Unreadable(val name: String) : FolderChoice

    /** What was chosen is not a folder on a filesystem (a virtual location, a file). */
    data class NotAFolder(val name: String) : FolderChoice
}

/** What fullscreen is on a platform. */
enum class FullscreenMode {
    /** A window that can fill its screen and come back (a desktop). */
    WINDOW,

    /** The application already fills the screen; fullscreen turns the picture across its long side (a phone or tablet). */
    LANDSCAPE,

    /** Always the whole screen, one way up (a television): there is nothing to offer. */
    NONE,
}

/** A folder as a platform's storage shows it. [id] is the platform's own way of finding it again. */
data class BrowsedFolder(val id: String, val name: String)

/** What is directly inside a folder: the folders to go further into, and how many videos lie in it. */
data class FolderListing(val folders: List<BrowsedFolder>, val videos: Int)

/**
 * The device's storage, for platforms that have no folder picker of their own to offer (televisions). The
 * experience layer draws the picker over it, so choosing a folder works with whatever is in the user's hand.
 */
interface FolderBrowser {
    /** Where browsing starts: the device's storage and each drive connected to it. Null when the user did not let Reflux read them. */
    suspend fun roots(): List<BrowsedFolder>?

    suspend fun list(folder: BrowsedFolder): FolderListing

    /** Registers [folder] as a read-only source. */
    suspend fun add(folder: BrowsedFolder): FolderChoice
}

/**
 * What the experience layer needs from a platform shell. Everything here is a platform capability; the
 * experience layer checks it instead of assuming it (docs/engineering/ARCHITECTURE.md).
 */
/** What adding Reflux to Steam, or taking it out, did, in a sentence (RC 1 Part 2, P3). */
data class SteamChange(val done: Boolean, val message: String)

/**
 * Reflux in the Steam library of this computer, as a non-Steam game with its artwork (P3). Its calls read and write Steam's files,
 * so they are made off the interface's thread.
 */
interface SteamLibrary {
    /** Whether Reflux is in Steam's library now. */
    fun present(): Boolean

    fun add(): SteamChange

    fun remove(): SteamChange
}

interface Platform {
    val artwork: ArtworkLoader

    /** What this device and its playback engine can play; drives Best Version. */
    val device: DeviceCapabilities

    /** Preferred audio and subtitle languages as ISO 639 codes, most preferred first (from the system locale). */
    val preferredLanguages: List<String>

    /** Home has its content on screen for the first time since Reflux started: what a system counts as fully drawn (PERF-04). */
    fun homeShown() {}

    /** Whether the engine can pass compressed sound on to a receiver by the viewer's choice, format by format (PLAY-01, PERS-04-2). */
    val offersPassthroughChoice: Boolean get() = false

    /** Whether the engine can send an HDR picture on to a display that shows it, by the viewer's choice (PLAY-03, PERS-04-2). */
    val offersHdrChoice: Boolean get() = false

    /** Whether this is a television: a 10-foot layout inside overscan-safe margins, driven by a remote. */
    val television: Boolean get() = false

    /**
     * Whether a finger is what the device is used with until something else is (a phone, a tablet). Its controls have a
     * finger's size from the start: they grew under the first touch otherwise (B-297).
     */
    val startsWithTouch: Boolean get() = false

    /**
     * Whether the mini-player's dock is one flat colour rather than glass: where its picture is a window of the platform's own
     * whose cut corners the page cannot be seen through (Windows).
     */
    val flatDock: Boolean get() = false

    /**
     * Whether the Reflux keyboard offers its desk-keyboard picture to a pointer (F-P4): Windows and Linux. Elsewhere the
     * controller's grid is the only presentation (Android touch keeps the system keyboard).
     */
    val deskKeyboard: Boolean get() = pointerKeyboard

    /**
     * The system's keyboard layout for the desk keyboard (owner's decision D3), read afresh each time the keyboard opens,
     * or null where it cannot be read reliably (an input-method layout for Chinese, Japanese or Korean; no layout to
     * read): US is then used, with a "US layout" note.
     */
    fun keyboardLayout(): SystemKeymap? = null

    /**
     * Whether loudness is the device's own business (its volume keys, a television's remote). The player
     * then offers no volume of its own, and the keys that would have changed it are free for something else.
     */
    val systemVolume: Boolean get() = false

    /**
     * The operating system's master volume, on a desktop that can reach it (PLAY-17, D-58): the player's volume is then that
     * volume, and the player's own stays at full. Null where there is none: Android and televisions (their volume is
     * [systemVolume]), or a desktop whose master volume cannot be reached, where the player says so.
     */
    val masterVolume: dev.reflux.core.playback.SystemVolume? get() = null

    /**
     * Keeping copies on the device for watching without their sources, where the platform has it set up;
     * null where it does not, and then nothing about downloads is offered.
     */
    val offline: Offline? get() = null

    /** Taking a kept copy out of Reflux: exporting it to a folder, sharing it, showing it in the file manager (DOWN-13); null where none of it is possible. */
    val transfer: TransferPlatform? get() = null

    /** Called when the viewer starts a download: where the system must be asked before it shows notifications, it is asked now, once. */
    fun askForDownloadNotifications() {}

    /** Whether the system hides the notification that shows downloads' progress; the page then says so. False where it does not apply. */
    val downloadNotificationsOff: Boolean get() = false

    /** Opens the system's notification settings for this application; false where there are none. */
    fun openNotificationSettings(): Boolean = false

    /** The system's permission to reach the home network, where it has one (Android 17, SRC-10); null elsewhere. */
    val homeNetwork: HomeNetworkPermission? get() = null

    /** Background checks and notifications of new media (BG-02 to BG-05, NOTIF-01); null where this platform has no way to run while closed. */
    val monitoring: MonitoringPlatform? get() = null

    /** A person asked for one source again: where the sign-ins are behind a locked keyring, it is asked for now (B-265). Blocking. */
    fun unlockSignIns() {}

    /**
     * Connecting servers and network shares by their address, with the kinds this platform has; null where
     * it has none, and then only folders can be added.
     */
    val connections: SourceConnections? get() = null

    /**
     * What profile PINs are checked with: a key the platform's secure store holds (docs/product/WATCH_STATE.md, "Profiles");
     * null where there is none, and then no profile can have a PIN.
     */
    val pinKey: dev.reflux.library.PinKey? get() = null

    /**
     * The device's own lock, for a viewer who forgot a profile's PIN to prove they are the device's owner and have the
     * PIN removed without losing the profile (Forgot PIN, DECISIONS.md 2026-11-19). Null where Reflux has no secure way
     * to ask the system (a television, Windows, Linux: docs/product/WATCH_STATE.md, "Profiles"); the viewer then
     * keeps the profile or resets it.
     */
    val systemAuthentication: SystemAuthentication? get() = null

    /** The device's vibration, for interface haptics (F-001); null where there is none (desktops, televisions). */
    val deviceHaptics: DeviceHaptics? get() = null

    /** The motors of the controller in use, for rumble (F-002); null where the platform cannot drive them. */
    val controllerRumble: ControllerRumble? get() = null

    /** A way to play the menus' short sounds (F-007); null where the platform has none. */
    val sounds: SoundOutput? get() = null

    /** The storage to choose a media folder from, where the platform has no picker of its own; null where it does. */
    val folderBrowser: FolderBrowser? get() = null

    /** Reflux in Steam's library (P3): a packaged desktop Reflux on a computer with Steam; null elsewhere. */
    val steam: SteamLibrary? get() = null

    /**
     * How this copy is updated and, where Reflux itself tells of new versions, how to ask the website (UPD-02 to UPD-06);
     * null where nothing is updated (a development build, a test's).
     */
    val updates: UpdateSupport? get() = null

    /** Which build this is: the version, and the commit the shell's build recorded (About, diagnostics). */
    val build: BuildIdentity get() = BuildIdentity()

    /**
     * RSX Develops' wordmark (light lettering for a dark ground), for the About page's maker line; null where the
     * shell has none, and then the line is words alone. Reflux's own identity stays first.
     */
    val publisherMark: ImageBitmap? get() = null

    /** Which build's third-party notices apply here; null where the shell lists none (a test's). */
    val notices: NoticeTarget? get() = null

    /** What the system's accessibility settings are now, as observable state. */
    val accessibility: AccessibilityPreferences get() = AccessibilityPreferences()

    /**
     * Whether this device should be spared costly visual effects (one the system calls low on memory). Its material
     * is then at most ENHANCED (`design`'s MaterialTiers); nothing else changes.
     */
    val constrainedGraphics: Boolean get() = false

    /** Whether a playback engine is installed. Browsing never depends on it. */
    val canPlay: Boolean

    /** What the user can do about a missing playback engine on this platform, as one sentence; null if nothing. */
    val playbackSetupHint: String? get() = null

    /**
     * Creates a playback engine attached to the shell's video surface and shows that surface, or returns
     * null when no engine is available.
     */
    suspend fun createPlayer(): Player?

    /** Closes a player from [createPlayer] and hides the video surface. */
    suspend fun releasePlayer(player: Player)

    /** Lets the user choose a media folder with the platform's picker and registers it as a read-only source. Not used where there is a [folderBrowser]. */
    suspend fun addMediaFolder(): FolderChoice

    /** Removes a source and what Reflux derived from it. The user's files are never touched. */
    suspend fun removeSource(id: SourceId)

    /**
     * Whether the video surface from [createPlayer] can be shown anywhere in the window, not only across all of it:
     * the shell then places it where [AppState.videoFrame] says, and what is playing can step aside into the
     * mini-player's dock while the viewer browses. Where it cannot (or the shell has not been taught to), there is no
     * mini-player, and the player is the whole window or closed, as before.
     */
    val docksVideo: Boolean get() = false

    /**
     * Whether Search offers a button that opens the Reflux keyboard for a pointer (B-051): a Windows or Linux desktop, where
     * someone may have only a mouse. Never on a phone, a tablet or a television, whose keyboards are their own.
     */
    val pointerKeyboard: Boolean get() = false

    /**
     * Whether the system has a window of its own for what is playing while Reflux is not shown (Android's
     * picture-in-picture): what is playing can go on in it ([PlayerPresentation.SYSTEM]), and Back at the root, with
     * playback running in the dock, goes there. False where there is none, and on a television, whose player is the
     * whole screen.
     */
    val systemPresentation: Boolean get() = false

    /**
     * Asks the system to take what is playing into its window. True when it is accepted; the window itself is
     * reported by the shell through [PlaybackSession.enterSystem] when the system has made it.
     */
    fun enterSystemPresentation(): Boolean = false

    /**
     * Whether a subtitle file beside a local video can be read here. False on a television from Android 13, where a folder is
     * read through a permission that lists only videos (DECISIONS.md, 2026-10-17): there a local work has its embedded
     * subtitles and the subtitle list says why a file beside it is not offered.
     */
    val readsSidecarSubtitles: Boolean get() = true

    /**
     * Whether a screen reader can reach the mini-player's picture as its stop (the way back to the player). False where the
     * platform's accessibility tree leaves it out: Android's omits it for a reason not found (PlayerAccessibilityOnDeviceTest,
     * M10: the picture's node is missing from the tree on a Phone 2a and an emulator while its neighbours are there), so there
     * the dock's title and status are that stop, and the picture is only a picture.
     */
    val dockPictureIsAStop: Boolean get() = true

    /** What [requestFullscreen] does here, so the player offers it only where it changes something. */
    val fullscreenMode: FullscreenMode get() = FullscreenMode.WINDOW

    /** Whether the window is fullscreen, as observable state. */
    val fullscreen: Boolean

    fun requestFullscreen(fullscreen: Boolean)

    /**
     * Records a problem for developers and bug reports. What the user is told is decided by the experience
     * layer; this keeps the technical detail that message leaves out.
     */
    fun report(problem: String, cause: Throwable? = null) {}

    /**
     * Facts for a support report about the platform itself: the operating system and its version, the kind of
     * device, the playback engine. Never a device name, an account, or an identifier.
     */
    val platformFacts: List<SupportReport.Fact> get() = emptyList()

    /** The last lines of what [report] recorded, oldest first, for a support report. */
    suspend fun recentProblems(): List<String> = emptyList()

    /**
     * Hands a support report to the person, the way this platform can (a file they can find, the system's share
     * sheet), and says in a sentence where it went; null where no way exists, and then none is offered. Nothing is
     * ever sent anywhere by Reflux itself.
     */
    val supportReports: SupportReportOutlet? get() = null

    /** Opens [url] in the system's browser; false where there is none (most televisions), and the address is shown instead. */
    fun openLink(url: String): Boolean = false
}

/** Where a support report goes on a platform: saved where the person can reach it, or shared through the system. */
fun interface SupportReportOutlet {
    /** Delivers [text] as a file called [fileName]; returns what to tell the person, or throws when it could not. */
    suspend fun deliver(fileName: String, text: String): String
}

/**
 * The system's own confirmation of the device's owner: its biometric or screen-lock prompt. Reflux never collects,
 * sees, or keeps what is entered there, and nothing is revealed by it: it only says whether the system confirmed.
 */
interface SystemAuthentication {
    /** Whether the system can confirm its owner now (a lock is set up). */
    fun available(): Boolean

    /** Asks the system to confirm the device's owner, saying [title] and [subtitle] in its prompt. */
    suspend fun confirm(title: String, subtitle: String): SystemConfirmation
}

/** What the system said. Only [CONFIRMED] authorises anything. */
enum class SystemConfirmation { CONFIRMED, CANCELLED, FAILED, UNAVAILABLE }

/** The system's permission to reach servers and shares at home (SRC-10). */
interface HomeNetworkPermission {
    /** Where it stands now; a change, also one made in the system's settings, is seen by whoever reads it. */
    val state: dev.reflux.core.net.LocalNetworkAccess.State

    /** Whether the viewer put the notice about it away on Home. Kept. */
    var putAway: Boolean

    /** Puts the system's question, and comes back with where the permission then stands. */
    suspend fun ask(): dev.reflux.core.net.LocalNetworkAccess.State

    /** Opens Reflux's own page in the system's settings, where its permissions are; false where there is none. */
    fun openSettings(): Boolean
}
