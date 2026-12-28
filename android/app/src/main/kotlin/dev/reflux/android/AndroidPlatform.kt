package dev.reflux.android

import dev.reflux.core.BuildIdentity
import dev.reflux.ui.legal.NoticeTarget
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.LocaleList
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import dev.reflux.android.engine.AndroidEnvironment
import dev.reflux.android.engine.TreeAddition
import dev.reflux.android.playback.Media3Player
import dev.reflux.android.storage.StorageFolders
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.SourceId
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.Player
import dev.reflux.core.source.MediaSource
import dev.reflux.library.ArtworkCache
import dev.reflux.library.Offline
import dev.reflux.library.SourceConnections
import dev.reflux.ui.state.AccessibilityPreferences
import dev.reflux.ui.state.ArtworkLoader
import dev.reflux.ui.state.FolderBrowser
import dev.reflux.ui.state.FolderChoice
import dev.reflux.ui.state.FullscreenMode
import dev.reflux.ui.state.Platform
import dev.reflux.ui.state.SupportReportOutlet
import dev.reflux.core.diagnostics.SupportReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.nio.file.Path

/**
 * Decodes artwork from the disk cache with the platform decoder, sampled down to the size it is shown at,
 * and keeps recently used images in memory so that scrolling back does not decode again.
 */
internal class AndroidArtworkLoader(
    private val cache: ArtworkCache,
    private val sources: (SourceId) -> MediaSource?,
    private val memoryBudgetBytes: Long = (Runtime.getRuntime().maxMemory() / 4).coerceIn(24L * 1024 * 1024, 160L * 1024 * 1024),
) : ArtworkLoader {
    private data class Key(val locator: ArtworkLocator, val widthPx: Int)

    private val memory = LinkedHashMap<Key, ImageBitmap>(64, 0.75f, true)
    private var memoryBytes = 0L

    /** Bounds simultaneous downloads and decodes when a whole grid appears at once. */
    private val permits = Semaphore(4)

    override fun cached(locator: ArtworkLocator, widthPx: Int): ImageBitmap? = synchronized(memory) { memory[Key(locator, widthPx)] }

    override suspend fun load(locator: ArtworkLocator, widthPx: Int): ImageBitmap? {
        cached(locator, widthPx)?.let { return it }
        val image = permits.withPermit {
            val file = cache.get(locator, sources) ?: return null
            withContext(Dispatchers.IO) { decode(file, widthPx) }
        } ?: return null
        remember(Key(locator, widthPx), image)
        return image
    }

    /**
     * The system is short of memory: what was used longest ago is let go of, down to an eighth of the budget. What is on the
     * screen is held by the page itself, and the rest is read from the disk again when it is next shown.
     */
    fun giveUpMemory() = synchronized(memory) { shrinkTo(memoryBudgetBytes / 8, keep = null) }

    private fun remember(key: Key, image: ImageBitmap) = synchronized(memory) {
        memory.put(key, image)?.let { memoryBytes -= bytesOf(it) }
        memoryBytes += bytesOf(image)
        shrinkTo(memoryBudgetBytes, keep = key)
    }

    private fun shrinkTo(bytes: Long, keep: Key?) {
        val eldest = memory.entries.iterator()
        while (memoryBytes > bytes && eldest.hasNext()) {
            val entry = eldest.next()
            if (entry.key == keep) continue
            memoryBytes -= bytesOf(entry.value)
            eldest.remove()
        }
    }

    private fun bytesOf(image: ImageBitmap): Long = image.width.toLong() * image.height * 4

    private fun decode(file: Path, widthPx: Int): ImageBitmap? = runCatching {
        val path = file.toString()
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0) return@runCatching null
        // The decoder halves; the rest of the way down is a filtered scale.
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= widthPx) sample *= 2
        val decoded = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return@runCatching null
        if (decoded.width <= widthPx) return@runCatching decoded.asImageBitmap()
        val height = (decoded.height.toLong() * widthPx / decoded.width).toInt().coerceAtLeast(1)
        Bitmap.createScaledBitmap(decoded, widthPx, height, true).also { if (it !== decoded) decoded.recycle() }.asImageBitmap()
    }.getOrNull() // a corrupt or unsupported image shows the placeholder
}

/**
 * The Android shell's side of the experience layer: platform-decoded artwork, Media3 on a surface the
 * activity shows, the system's folder picker, and the screen's orientation and system bars for fullscreen.
 */
internal class AndroidPlatform(private val environment: AndroidEnvironment, override val television: Boolean = false) : Platform {
    override val startsWithTouch: Boolean get() = !television && environment.context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_TOUCHSCREEN)
    /** Opens the system folder picker and returns the granted tree, or null when it was dismissed. Set by the activity. */
    var pickFolder: (suspend () -> Uri?)? = null

    override val transfer = dev.reflux.android.transfer.AndroidTransfer(environment, television)

    /** Asks for the user's leave to read storage, if it is still needed; false when they refuse. Set by the activity. */
    var allowStorage: (suspend () -> Boolean)? = null

    /** Asks the system for its picture-in-picture window and says whether it was given. Set by the activity. */
    var enterSystem: (() -> Boolean)? = null

    /** The device's own lock, for Forgot PIN; set by the activity. A television is not offered it (DECISIONS.md, 2026-11-19). */
    var systemLock: dev.reflux.ui.state.SystemAuthentication? = null

    override val systemAuthentication: dev.reflux.ui.state.SystemAuthentication? get() = systemLock.takeIf { !television }

    /** The device's haptics and the controller's motors (F-001, F-002); set by the activity. A television has no haptics of its own. */
    var haptics: dev.reflux.ui.state.DeviceHaptics? = null
    var rumble: AndroidControllerRumble? = null

    /** Tells the system that Home is there ([Platform.homeShown]): the activity's own call. */
    var fullyDrawn: () -> Unit = {}

    override fun homeShown() = fullyDrawn()

    override val deviceHaptics: dev.reflux.ui.state.DeviceHaptics? get() = haptics.takeIf { !television }
    override val controllerRumble: dev.reflux.ui.state.ControllerRumble? get() = rumble

    override val sounds = AndroidSounds()

    /**
     * The one video surface is a `SurfaceView` the toolkit lays out, so it can be placed in the mini-player's dock and moved
     * there with the engine running and neither decoder nor surface disturbed (VERIFICATION.md, M10 probe P1); a television's
     * player is the whole screen.
     */
    override val docksVideo: Boolean get() = !television

    /** Handheld Android with the system's picture-in-picture, which a low-memory device may not have. */
    override val systemPresentation: Boolean
        get() = !television && environment.context.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)

    override fun enterSystemPresentation(): Boolean = enterSystem?.invoke() == true

    /** Android's accessibility tree has no node for the dock's picture (PlayerAccessibilityOnDeviceTest): its title and status are the stop. */
    override val dockPictureIsAStop: Boolean get() = false

    /** A television reads a local folder through `READ_MEDIA_VIDEO` from Android 13, which lists only videos (DECISIONS.md, 2026-10-17). */
    override val readsSidecarSubtitles: Boolean get() = !(television && Build.VERSION.SDK_INT >= 33)

    override val offline: Offline get() = environment.offline

    override val build: BuildIdentity get() = environment.build

    /**
     * A store updates this build (UPD-05, UPD-06): Google Play, or the Amazon Appstore on Fire OS. Reflux asks the network for
     * nothing, downloads no APK, and uses no in-app update library (D-37).
     */
    override val updates: dev.reflux.ui.state.UpdateSupport by lazy {
        val fire = environment.context.packageManager.hasSystemFeature("amazon.hardware.fire_tv") || Build.MANUFACTURER.equals("Amazon", ignoreCase = true)
        val store = if (fire) dev.reflux.core.update.InstallKind.AMAZON_APPSTORE else dev.reflux.core.update.InstallKind.GOOGLE_PLAY
        // What changed in this version, built in (generateWhatsNew); none for a version not yet written up.
        val whatsNew = runCatching { environment.context.assets.open("whats-new.md").use { it.readBytes().toString(Charsets.UTF_8) } }.getOrNull()
        dev.reflux.ui.state.UpdateSupport(store, whatsNew = whatsNew)
    }

    override val notices: NoticeTarget get() = NoticeTarget.ANDROID

    override val publisherMark: ImageBitmap? by lazy {
        runCatching { BitmapFactory.decodeResource(environment.context.resources, R.drawable.rsx_develops_wordmark)?.asImageBitmap() }.getOrNull()
    }

    override val connections: SourceConnections get() = environment.connections
    override val pinKey: dev.reflux.library.PinKey get() = environment.pinKey

    /** Loudness belongs to the device: a phone's keys, a television's remote. */
    override val systemVolume: Boolean get() = true

    /** The media volume itself, for a finger on the picture and a remote's Volume list; the keys stay the system's. */
    override val masterVolume: dev.reflux.core.playback.SystemVolume get() = environment.mediaVolume

    /**
     * A television's system has no folder picker to hand over to, so there Reflux shows the storage itself
     * and the user walks it with the remote. Everywhere else the system's picker is the way in.
     */
    override val folderBrowser: FolderBrowser? = if (!television) null else StorageFolders(
        volumes = { StorageFolders.volumes(environment.context) },
        allowed = { allowStorage?.invoke() ?: false },
        register = environment::addFolder,
    )

    /** The engine whose video the activity should be showing, if any. */
    var player: Media3Player? by mutableStateOf(null)
        private set

    private val decoded = AndroidArtworkLoader(environment.artwork, environment.registry::resolve)
    override val artwork: ArtworkLoader get() = decoded

    /** What the system's call for memory ([android.content.ComponentCallbacks2.onTrimMemory]) is answered with. */
    fun giveUpMemory() = decoded.giveUpMemory()

    override val device: DeviceCapabilities get() = environment.capabilities

    override val preferredLanguages: List<String> =
        LocaleList.getDefault().let { locales -> (0 until locales.size()).map { locales[it].language } }.filter { it.isNotBlank() }.distinct().ifEmpty { listOf("en") }

    override val accessibility: AccessibilityPreferences get() = environment.accessibility.preferences

    // A device the system calls low on memory is spared the richest material (`design`'s MaterialTiers).
    override val constrainedGraphics: Boolean = environment.context.getSystemService(android.app.ActivityManager::class.java)?.isLowRamDevice == true

    override val canPlay: Boolean get() = true

    override fun report(problem: String, cause: Throwable?) = environment.report(problem, cause)

    /** Hands text to the system's share sheet; set by the activity. False where nothing could take it. */
    var share: ((subject: String, text: String) -> Boolean)? = null

    /** Set by the activity: asks for the notification permission (once), shows whether notifications are off, and opens their settings. */
    var askNotifications: (() -> Unit)? = null
    var notificationsOff: (() -> Boolean)? = null
    var notificationSettings: (() -> Boolean)? = null

    override fun askForDownloadNotifications() { askNotifications?.invoke() }
    override val downloadNotificationsOff: Boolean get() = notificationsOff?.invoke() == true
    override fun openNotificationSettings(): Boolean = notificationSettings?.invoke() == true

    /** Set by the activity: Android 17's permission to reach the home network (SRC-10). */
    override var homeNetwork: LocalNetworkPermission? = null

    /** Background checks for new media and their notifications (BG-02, NOTIF-01): WorkManager's periodic work. */
    override val monitoring: dev.reflux.ui.state.MonitoringPlatform by lazy {
        dev.reflux.android.monitor.AndroidMonitoring(environment.context, television, { askNotifications?.invoke() }, { notificationSettings?.invoke() == true })
    }

    /** Opens an address in a browser; set by the activity. False where there is none. */
    var browse: ((url: String) -> Boolean)? = null

    @get:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    override val platformFacts: List<SupportReport.Fact> get() {
        val context = environment.context
        val fireOs = context.packageManager.hasSystemFeature("amazon.hardware.fire_tv")
        val configuration = context.resources.configuration
        return listOf(
            SupportReport.Fact("Platform", (if (fireOs) "Fire OS, Android " else "Android ") + "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"),
            SupportReport.Fact("Device", "${Build.MANUFACTURER} ${Build.MODEL}"),
            SupportReport.Fact("Form factor", when {
                television -> "television"
                configuration.smallestScreenWidthDp >= 600 -> "tablet"
                else -> "phone"
            } + ", ${configuration.screenWidthDp}x${configuration.screenHeightDp} dp"),
            SupportReport.Fact("Architecture", Build.SUPPORTED_ABIS.joinToString(", ")),
            SupportReport.Fact("Playback engine", "Media3 ${androidx.media3.common.MediaLibraryInfo.VERSION}"),
            SupportReport.Fact("Package", context.packageName),
        )
    }

    override suspend fun recentProblems(): List<String> = withContext(Dispatchers.IO) { environment.recentProblems() }

    /**
     * Phones and tablets hand the report to the share sheet (mail, a chat, a file), where the person decides where
     * it goes. A television has nowhere to share to, so the report is saved in the device's Download folder (Android
     * 10 and later), where a file manager or a connected computer can read it; on older systems in Reflux's own folder.
     */
    override val supportReports = SupportReportOutlet { fileName, text ->
        if (!television && withContext(Dispatchers.Main) { share?.invoke(fileName, text) } == true) {
            "Choose where to send the report."
        } else withContext(Dispatchers.IO) {
            // Android 10 and later: the device's own Download folder, which file managers and a connected computer
            // can read (an app's private folder is closed to them on Fire OS 8). No permission is needed for it.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = environment.context.contentResolver
                val values = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(android.provider.MediaStore.Downloads.MIME_TYPE, "text/plain")
                    put(android.provider.MediaStore.Downloads.RELATIVE_PATH, "Download/Reflux")
                }
                val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: throw java.io.IOException("Downloads refused the file")
                resolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) } ?: throw java.io.IOException("Downloads gave no stream")
                "Saved on this device in Download/Reflux as $fileName."
            } else {
                val folder = environment.context.getExternalFilesDir(null) ?: throw java.io.IOException("no app storage")
                java.io.File(folder, fileName).writeText(text)
                "Saved on this device as Android/data/${environment.context.packageName}/files/$fileName."
            }
        }
    }

    override fun openLink(url: String): Boolean = !television && browse?.invoke(url) == true

    /** The app already fills the screen: on a handheld fullscreen turns the picture sideways, on a television there is none. */
    override val fullscreenMode: FullscreenMode get() = if (television) FullscreenMode.NONE else FullscreenMode.LANDSCAPE

    override var fullscreen: Boolean by mutableStateOf(false)
        private set

    override fun requestFullscreen(fullscreen: Boolean) {
        this.fullscreen = fullscreen
    }

    override suspend fun createPlayer(): Player = withContext(Dispatchers.Main.immediate) {
        Media3Player(environment.context, device).also { player = it }
    }

    override suspend fun releasePlayer(player: Player) = withContext(Dispatchers.Main.immediate) {
        if (this@AndroidPlatform.player === player) this@AndroidPlatform.player = null
        player.close()
    }

    override suspend fun addMediaFolder(): FolderChoice {
        val pick = pickFolder ?: return FolderChoice.Cancelled
        val tree = pick() ?: return FolderChoice.Cancelled
        return when (val added = withContext(Dispatchers.IO) { environment.addFolder(tree) }) {
            is TreeAddition.Added -> FolderChoice.Added(added.source.descriptor.id)
            is TreeAddition.AlreadyCovered -> FolderChoice.AlreadyInLibrary(added.by.id, added.by.displayName)
            is TreeAddition.Unreadable -> FolderChoice.Unreadable(added.name)
        }
    }

    override suspend fun removeSource(id: SourceId) {
        // The server's sign-out goes on by itself; the removal is done here.
        withContext(Dispatchers.IO) { environment.removeSource(id) }
    }
}
