package dev.reflux.desktop

import androidx.compose.ui.graphics.asComposeImageBitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toComposeImageBitmap
import dev.reflux.core.BuildIdentity
import dev.reflux.core.model.SourceId
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.Player
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.desktop.engine.FolderAddition
import dev.reflux.library.Offline
import dev.reflux.library.SourceConnections
import dev.reflux.ui.legal.NoticeTarget
import dev.reflux.ui.state.AccessibilityPreferences
import dev.reflux.ui.state.ArtworkLoader
import dev.reflux.ui.state.FolderChoice
import dev.reflux.ui.state.Platform
import dev.reflux.ui.state.SupportReportOutlet
import dev.reflux.core.diagnostics.SupportReport
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.Window
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import javax.swing.SwingUtilities
import kotlin.concurrent.thread

/** The desktop shell's side of the experience layer: Skia artwork, libmpv in a native surface, AWT windows. */
internal class DesktopPlatform(private val environment: DesktopEnvironment) : Platform {
    override val flatDock: Boolean = !SHAPED_VIDEO

    val video = VideoSurface()

    /** The controllers' motors, where the platform's reader can drive them (Windows XInput; F-002). Set once controllers are read. */
    var rumble: dev.reflux.ui.state.ControllerRumble? = null

    override val controllerRumble: dev.reflux.ui.state.ControllerRumble? get() = rumble

    override val sounds = DesktopSounds()

    /** Present on X11 only; created before any engine so that it sees the toolkit's own error handler. */
    private val x11Errors = X11ErrorGuard.create().also { guard ->
        if (guard == null && X11ErrorGuard.needed) report("Xlib could not be loaded: an X11 error after playback may end Reflux")
    }

    /** The main window, once it exists; dialogs are opened relative to it. */
    var window: Window? = null

    /** Windows and Linux offer the Reflux keyboard's desk picture to a pointer, in the system's own layout (F-P4, D3). */
    override val deskKeyboard: Boolean get() = true

    override fun keyboardLayout(): dev.reflux.ui.state.SystemKeymap? = SystemKeyboardLayout.read()

    override val artwork: ArtworkLoader = desktopArtwork(environment.artwork, environment.registry::resolve)

    /** As observed now: the display the window is on, and what the engine was seen to decode ([DisplayWatcher]). */
    override val device: DeviceCapabilities get() = environment.deviceCapabilities()

    override val offersPassthroughChoice: Boolean get() = true
    override val offersHdrChoice: Boolean get() = true

    override val preferredLanguages: List<String> =
        listOf(Locale.getDefault().language).filter { it.isNotBlank() }.ifEmpty { listOf("en") }

    /** Read once at start and whenever the window comes back to the front: a setting changed meanwhile applies. */
    override var accessibility: AccessibilityPreferences by mutableStateOf(AccessibilityPreferences())
        private set

    private val readingSettings = AtomicBoolean(false)

    /** Reads the system's settings on a thread of their own; on Linux that runs a process. */
    fun refreshAccessibility() {
        if (!readingSettings.compareAndSet(false, true)) return
        thread(name = "reflux-accessibility-settings", isDaemon = true) {
            val read = runCatching { DesktopAccessibility.read() }.getOrDefault(accessibility)
            readingSettings.set(false)
            SwingUtilities.invokeLater { accessibility = read }
        }
    }

    /**
     * The operating system's master volume where Reflux's volume is that volume (PLAY-17, D-58): Windows' default output and
     * the default sink of a Linux sound server. Made on first use; null on any other system.
     */
    override val masterVolume: dev.reflux.core.playback.SystemVolume? get() = followedVolume.value

    private val followedVolume = lazy {
        val record = { problem: String -> environment.diagnostics.record(problem, null) }
        when {
            WINDOWS -> runCatching { WindowsMasterVolume(record) }.onFailure { record("The system volume could not be followed (${it::class.simpleName})") }.getOrNull()
            LINUX -> runCatching { LinuxMasterVolume(record) }.onFailure { record("The system volume could not be followed (${it::class.simpleName})") }.getOrNull()
            else -> null
        }
    }

    /** Stops following the system's volume, if it was followed; the volume itself is left as it is. */
    fun closeMasterVolume() {
        if (followedVolume.isInitialized()) runCatching { followedVolume.value?.close() }
    }

    override val canPlay: Boolean get() = environment.canPlay

    /**
     * The video surface is a native child of the main window, and a child window can be anywhere in its parent: in
     * the mini-player's dock as well as across all of it (DECISIONS.md, 2026-11-12; verified on Windows and X11).
     */
    override val docksVideo: Boolean get() = true

    /** A desk may have only a mouse: Search offers the Reflux keyboard with a button (B-051). */
    override val pointerKeyboard: Boolean get() = true

    override val build: BuildIdentity = readBuildIdentity()

    /** How this copy is updated, and the signed release information it reads when it is Reflux that tells (Phase 8, UPD-02 to UPD-04). */
    /** Closes Reflux as closing its window does; set once there is one. */
    var closeForUpdate: () -> Unit = {}

    override val updates: dev.reflux.ui.state.UpdateSupport by lazy { DesktopUpdates.support(environment.diagnostics::record) { closeForUpdate() } }

    override val notices: NoticeTarget = NoticeTarget.DESKTOP

    override val steam: dev.reflux.ui.state.SteamLibrary? by lazy { dev.reflux.desktop.steam.DesktopSteamLibrary.forThisReflux() }

    override val publisherMark: androidx.compose.ui.graphics.ImageBitmap? by lazy {
        runCatching {
            DesktopPlatform::class.java.getResourceAsStream("/rsx-develops-wordmark.png")!!.use { org.jetbrains.skia.Image.makeFromEncoded(it.readBytes()) }
                .toComposeImageBitmap()
        }.getOrNull()
    }

    override val connections: SourceConnections get() = environment.connections

    /** A schedule of the person's own for checking sources while Reflux is closed (BG-03, BG-04). */
    override val monitoring: dev.reflux.ui.state.MonitoringPlatform? by lazy { DesktopMonitoring.forThisSystem() }
    override val pinKey: dev.reflux.library.PinKey get() = environment.pinKey
    override fun unlockSignIns() { if (environment.askForKeyring()) environment.connections.reconnectUnread() }

    override val offline: Offline get() = environment.offline

    override val playbackSetupHint: String =
        if (System.getProperty("os.name").startsWith("Windows")) {
            "Playback needs libmpv (libmpv-2.dll), which this build does not include yet."
        } else {
            LinuxPlaybackSetup.hint()
        }

    override fun report(problem: String, cause: Throwable?) = environment.diagnostics.record(problem, cause)

    override val platformFacts: List<SupportReport.Fact> get() = listOf(
        SupportReport.Fact("Platform", "${System.getProperty("os.name")} ${System.getProperty("os.version")}"),
        SupportReport.Fact("Architecture", System.getProperty("os.arch")),
        SupportReport.Fact("Form factor", "desktop"),
        SupportReport.Fact("Java runtime", "${System.getProperty("java.vendor")} ${System.getProperty("java.runtime.version")}"),
        SupportReport.Fact("Playback engine", if (environment.canPlay) "libmpv" else "none: libmpv was not found"),
    )

    /** The end of the diagnostics log (and of the one it rotated into, when the current one is short). */
    override suspend fun recentProblems(): List<String> = withContext(Dispatchers.IO) {
        val file = environment.diagnostics.file
        listOf(file.resolveSibling("${file.fileName}.1"), file).flatMap { runCatching { java.nio.file.Files.readAllLines(it) }.getOrDefault(emptyList()) }
    }

    /** Saved where downloads go, which every desktop user knows how to find. */
    override val supportReports = SupportReportOutlet { fileName, text ->
        withContext(Dispatchers.IO) {
            val home = java.nio.file.Path.of(System.getProperty("user.home"))
            val folder = home.resolve("Downloads").takeIf { java.nio.file.Files.isDirectory(it) } ?: home
            java.nio.file.Files.writeString(folder.resolve(fileName), text)
            if (folder == home) "Saved in your home folder as $fileName." else "Saved in your Downloads folder as $fileName."
        }
    }

    /** SEC-04: only a web link is opened; a `file:` or other address would start whatever the system associates with it. */
    override fun openLink(url: String): Boolean = runCatching {
        val link = dev.reflux.core.intake.WebAddress.link(url) ?: return false
        val desktop = java.awt.Desktop.getDesktop().takeIf { java.awt.Desktop.isDesktopSupported() && it.isSupported(java.awt.Desktop.Action.BROWSE) } ?: return false
        desktop.browse(java.net.URI(link))
        true
    }.getOrDefault(false)

    override var fullscreen: Boolean by mutableStateOf(false)
        private set

    override fun requestFullscreen(fullscreen: Boolean) {
        this.fullscreen = fullscreen
    }

    /**
     * The Linux picture drawn by Compose through libmpv's render API (B-084), made once the window is known; null elsewhere.
     * [glPlaying] says whether the engine now playing draws that way (else the native video window does, as the fallback).
     */
    val glVideo: LinuxGlVideo?
        get() = madeGlVideo ?: if (LINUX) window?.let { LinuxGlVideo(it, environment.diagnostics::record) }?.also { madeGlVideo = it } else null

    private var madeGlVideo: LinuxGlVideo? = null

    var glPlaying: Boolean by mutableStateOf(false)
        private set

    override suspend fun createPlayer(): Player? {
        // Linux: the engine renders into the window's own scene where Skiko draws it with OpenGL; otherwise its own window.
        val gl = glVideo
        if (LINUX && gl == null) environment.diagnostics.record("Video renderer: ${LinuxGlVideo.FALLBACK} (the window was not known yet)")
        if (LINUX && gl != null && !gl.available) environment.diagnostics.record("Video renderer: ${LinuxGlVideo.FALLBACK} (${gl.unavailableReason()})")
        if (LINUX && gl?.available == true && System.getenv("REFLUX_NATIVE_VIDEO_WINDOW") == null) {
            val info = window?.let(SkikoGl::renderInfo)
            val hwdec = System.getenv("REFLUX_RENDER_HWDEC") ?: renderedHwdec(info)
            val options = RENDERED_OPTIONS + ("hwdec" to hwdec) + listOfNotNull(drawingNode(info)?.let { "vaapi-device" to it }) +
                listOfNotNull(planarFilter(info, System.getenv("REFLUX_RENDER_PLANAR"))?.let { "vf" to it }) +
                // A diagnostic, like REFLUX_RENDER_HWDEC: B-159's comparisons with libmpv's pixel buffer off (RC 1 Part 6).
                listOfNotNull(System.getenv("REFLUX_RENDER_PBO")?.takeIf { it == "yes" || it == "no" }?.let { "opengl-pbo" to it }) +
                // Also a diagnostic (B-159's incident): further libmpv options, `name=value` separated by `;`.
                System.getenv("REFLUX_RENDER_MPV").orEmpty().split(';').filter { '=' in it }.map { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
            val player = withContext(Dispatchers.IO) { environment.createPlayer(options) }
            val engine = player as? dev.reflux.playback.mpv.MpvPlayer
            // The picture's canvas is composed while glPlaying, and the render context is made in its first draw, before the
            // engine is given anything to play (LinuxGlVideo.attach).
            if (engine != null) glPlaying = true
            if (engine != null && gl.attach(engine)) {
                environment.diagnostics.record("Video renderer: ${LinuxGlVideo.RENDERER} (libmpv render API into Skiko ${SkikoGl.version}'s OpenGL context, vo=libmpv, hwdec=$hwdec" + (options["vf"]?.let { ", vf=$it" } ?: "") + ")")
                timeKept(engine, gl)
                keptAwake(engine)
                return engine
            }
            glPlaying = false
            withContext(Dispatchers.IO) { player?.close() }
            report("Video renderer: ${LinuxGlVideo.FALLBACK} (the integrated picture could not be set up" + (dev.reflux.playback.mpv.MpvPlayer.lastFailure?.let { ": $it" } ?: "") + ")")
        }
        val surface = video.show() ?: run {
            report("The video surface was not created in time")
            return null
        }
        x11Errors?.hold()
        // On X11 the engine keeps its video output until it is destroyed, instead of dropping it whenever
        // playback stops: every teardown is a moment in which an X error would end the process.
        val options = embeddedOptions(surface, linux = LINUX, guarded = x11Errors != null)
        val player = try {
            withContext(Dispatchers.IO) { environment.createPlayer(options) }
        } catch (e: Throwable) {
            x11Errors?.release()
            video.hide()
            throw e
        }
        if (player == null) {
            report("libmpv was found but could not be initialized" + (dev.reflux.playback.mpv.MpvPlayer.lastFailure?.let { ": $it" } ?: ""))
            x11Errors?.release()
            video.hide()
        }
        (player as? dev.reflux.playback.mpv.MpvPlayer)?.let {
            onSurface = java.lang.ref.WeakReference(it)
            timeKept(it, null)
        }
        player?.let(::keptAwake)
        return player
    }

    /** The engine that renders into the native surface. */
    private var onSurface = java.lang.ref.WeakReference<dev.reflux.playback.mpv.MpvPlayer>(null)

    /** The picture on the native surface, as an image that can travel in its place (B-370), or null where there is none to have. */
    suspend fun still(): androidx.compose.ui.graphics.ImageBitmap? {
        val engine = onSurface.get() ?: return null
        val answer = kotlinx.coroutines.CompletableDeferred<dev.reflux.playback.mpv.MpvPlayer.Still?>()
        engine.still { answer.complete(it) }
        val still = answer.await() ?: return null
        return withContext(Dispatchers.Default) {
            runCatching {
                val info = org.jetbrains.skia.ImageInfo(still.width, still.height, org.jetbrains.skia.ColorType.BGRA_8888, org.jetbrains.skia.ColorAlphaType.OPAQUE)
                org.jetbrains.skia.Bitmap().apply {
                    installPixels(info, still.pixels, still.stride)
                    setImmutable()
                }.asComposeImageBitmap()
            }.getOrNull()
        }
    }

    /** The opt-in playback timing log (B-139), for the engine now playing. */
    private var timing: PlaybackTimingLog? = null

    private fun timeKept(engine: dev.reflux.playback.mpv.MpvPlayer, renderer: LinuxGlVideo?) {
        runCatching { timing?.stop() }
        timing = null
        if (!PlaybackTimingLog.enabled) return
        // A diagnostic never stops playback: whatever it fails on is recorded, and the film plays without it.
        timing = try {
            PlaybackTimingLog(engine, renderer, environment.diagnostics::record).also { it.start() }
        } catch (e: Throwable) {
            environment.diagnostics.record("Playback timing: could not start (${e::class.simpleName})")
            null
        }
    }

    /**
     * B-158: on Linux the screen is kept from dimming and locking while the engine now playing has a film under way; mpv
     * would do it itself only through a window of its own, which the integrated picture does not have.
     */
    private fun keptAwake(engine: Player) {
        awake?.cancel()
        if (!LINUX) return
        awake = awakeScope.launch {
            engine.state.map { LinuxIdleInhibitor.wanted(it.status) }.distinctUntilChanged().collect(idle::hold)
        }
    }

    private var awake: Job? = null
    private val awakeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val idle by lazy { LinuxIdleInhibitor(environment.diagnostics::record) }

    override suspend fun releasePlayer(player: Player) {
        runCatching { timing?.stop() }
        timing = null
        awake?.cancelAndJoin()
        awake = null
        if (LINUX) withContext(Dispatchers.IO) { idle.hold(false) }
        if (glPlaying) {
            // The render context goes first, with OpenGL current, as libmpv requires; then the engine.
            try {
                glVideo?.release()
            } finally {
                // The engine is closed whatever happened to the release.
                withContext(kotlinx.coroutines.NonCancellable + Dispatchers.IO) {
                    player.close()
                    // The engine decoded into frame pools in system memory (copy-back decoding), on threads of its own; glibc
                    // keeps what they freed in its per-thread arenas. Handed back now, so playback after playback does not
                    // add up (measured 2026-11-24, CACHY-011).
                    GlibcTrim.trim()
                }
                glPlaying = false
            }
            return
        }
        // The engine leaves the surface before the surface goes away.
        try {
            withContext(Dispatchers.IO) { x11Errors?.closely { player.close() } ?: player.close() }
        } finally {
            x11Errors?.release()
            video.hide()
        }
    }

    override val transfer: dev.reflux.ui.state.TransferPlatform = DesktopTransfer(environment) { window }

    override suspend fun addMediaFolder(): FolderChoice {
        val folder = FolderPicker.choose(window) ?: return FolderChoice.Cancelled
        val name = folder.fileName?.toString() ?: folder.toString()
        return when (val added = withContext(Dispatchers.IO) { environment.addLocalFolder(folder) }) {
            is FolderAddition.Added -> FolderChoice.Added(added.source.descriptor.id)
            is FolderAddition.AlreadyCovered -> FolderChoice.AlreadyInLibrary(added.by.id, added.by.displayName)
            is FolderAddition.Unreadable -> FolderChoice.Unreadable(name)
            is FolderAddition.NotAFolder -> FolderChoice.NotAFolder(name)
        }
    }

    override suspend fun removeSource(id: SourceId) {
        // The server's sign-out goes on by itself; the removal is done here.
        withContext(Dispatchers.IO) { environment.removeSource(id) }
    }

    internal companion object {
        private val LINUX = System.getProperty("os.name").startsWith("Linux")
        private val WINDOWS = System.getProperty("os.name").startsWith("Windows")

        /** Reflux draws its own controls and handles all input, so mpv's are switched off. */
        private val EMBEDDED_OPTIONS = mapOf(
            "input-cursor" to "no",
            "cursor-autohide" to "no",
            "osd-level" to "0",
        )

        /**
         * What the engine is given to draw into [surface], Reflux's own native window.
         *
         * On Linux that window is always an X11 one: the toolkit is X11, and on a Wayland session it runs through XWayland. Left
         * to choose, mpv's GPU output tries Wayland first when the session has one. A Wayland surface cannot be put inside an X11
         * window, so mpv made a surface of its own above Reflux's windows: it covered the player's controls window (only the
         * parts above the picture showed, and the pointer never reached the controls) and sat out of place (B-058, the Ubuntu
         * 26.04 GNOME walk, 2026-11-20). So the GPU output is held to X11 contexts, EGL first.
         *
         * @param guarded the X11 error guard is in place: the engine then keeps its video output until it is destroyed.
         */
        fun embeddedOptions(surface: Long, linux: Boolean, guarded: Boolean): Map<String, String> = buildMap {
            putAll(EMBEDDED_OPTIONS)
            put("wid", surface.toString())
            if (linux) put("gpu-context", X11_CONTEXTS)
            if (guarded) put("force-window", "yes")
        }

        /**
         * The engine for the Linux picture drawn in Reflux's scene (LinuxGlVideo): no window of its own, its frames rendered
         * through libmpv's render API, hardware decoding where the machine has it.
         *
         * Each decoded frame reaches libmpv's textures through a pixel buffer (`opengl-pbo`), copied into them by the GPU, rather
         * than written into them directly (B-159). Written directly, in Skiko's GLX context on Intel Arrow Lake (Mesa 26.0.8,
         * `vaapi-copy`, HEVC 10-bit), about one playback in three showed black dashes and coloured specks in fixed places for the
         * whole playback: they were in the window's own pixels and stayed when Reflux's frame texture was made again, so they
         * were in libmpv's texture for the picture; with Mesa's lossless compression off (`INTEL_DEBUG=noccs`) or through a
         * buffer they did not appear (0 of 30 plays, against 13 of 44 without, on the physical laptop, 2026-12-08). The cause in
         * the driver is not established. A libmpv without the option ignores it and plays as before.
         *
         * RC 1 Part 6 measured it on the laptop's own screen and found the buffer made no clear difference (6 of 10 playbacks
         * dashed with it, 5 of 10 without): what brings the dashes is two-plane frames, which [planarFilter] keeps from the
         * picture. The buffer stays, as it was released.
         */
        val RENDERED_OPTIONS: Map<String, String> = EMBEDDED_OPTIONS + mapOf("vo" to "libmpv", "opengl-pbo" to "yes")

        /**
         * The filter that keeps two-plane frames from the integrated picture on Intel's OpenGL (B-159), or null where it is not
         * needed: the drawing GPU not Intel ([info], Skiko's render info), or turned off for comparisons (`REFLUX_RENDER_PLANAR=no`).
         *
         * Frames in a two-plane layout (NV12, P010: the luma plane, then one plane with both chroma samples side by side), drawn
         * by libmpv into Skiko's GLX context on Intel Arrow Lake (Mesa 26.0.8, the physical laptop's own session), came out with
         * black dashes and coloured specks in fixed places for a whole playback in about half of the playbacks, while the same
         * frames in three planes never did. Measured on screen, 10 playbacks of one paused frame each (RC 1 Part 6, 2026-12-10):
         * `vaapi-copy` as decoded (P010) 23 of 40 corrupted; the same converted to three planes 0 of 20; software decoding (three
         * planes) 0 of 20, and software decoding converted *into* P010 or NV12 3 of 10 and 7 of 10. The decoded frames themselves
         * were right in every playback (mpv's own copy of each, made without OpenGL, identical across all ten). `vaapi-copy`
         * always gives two-plane frames, which is why it looked like a fault of hardware decoding; the pixel buffer (`opengl-pbo`)
         * and Mesa's compression off (`INTEL_DEBUG=noccs`) only made it rarer or smaller. Which part of the driver goes wrong
         * is not established.
         *
         * FFmpeg's `noformat` converts only the formats named and passes every other format through untouched; a frame in one of
         * them goes to the nearest format not named, which for each two-plane layout is its three-plane equivalent at the same
         * depth (NV12 to `yuv420p`, P010 to `yuv420p10`). The big-endian three-plane formats are named too: left to choose,
         * FFmpeg took `yuv420p10be`, which libmpv's OpenGL cannot draw, and libmpv then converted it back to P010, so a list of
         * the two-plane layouts alone changed nothing (measured: 10 of 20 playbacks still dashed). Hardware decoding stays on.
         * The names are all ones FFmpeg 4.4 already knows. Not on NVIDIA, whose frames reach the picture through CUDA uncopied.
         */
        internal fun planarFilter(info: String?, setting: String? = null): String? =
            if (setting == "no" || !drawnByIntel(info)) null else PLANAR_FILTER

        /** Whether Skiko's render info ([info]) names Intel's GPU: by its vendor, or by its model where Mesa names itself. */
        internal fun drawnByIntel(info: String?): Boolean {
            val vendor = info?.lineSequence()?.firstOrNull { it.startsWith("Vendor:") }?.lowercase() ?: return false
            return "intel" in vendor || ("mesa" in vendor && info.contains("Intel", ignoreCase = true))
        }

        /** The two-plane layouts (both byte orders), and the big-endian three-plane formats FFmpeg would otherwise pick. */
        val PLANAR_AVOIDED = listOf(
            "nv12", "nv21", "p010le", "p010be", "p016le", "p016be", "nv16", "nv20le", "nv20be", "nv24", "nv42",
            "yuv420p10be", "yuv420p12be", "yuv420p16be", "yuv422p10be", "yuv444p10be",
        )

        val PLANAR_FILTER = "lavfi=[noformat=pix_fmts=${PLANAR_AVOIDED.joinToString("|")}]"

        /**
         * The decoding asked for with the integrated picture, by the OpenGL Skiko draws with ([info], its render info). Skiko
         * draws with GLX, and mpv's zero-copy hand-over of VA-API frames needs EGL, so on Mesa (Intel, AMD) only copying
         * decoders work there; mpv's own order would take nvdec-copy first, waking a second (NVIDIA) GPU to decode frames that
         * are then copied across to the one that draws. Decoding on the GPU that draws (vaapi-copy) costs least and leaves the
         * other asleep. On NVIDIA's OpenGL, CUDA's interop works with GLX: auto-safe finds nvdec without a copy.
         * Measured 2026-11-24 (CACHY-011, docs/BETA-BUG-TRACKER.md).
         */
        internal fun renderedHwdec(info: String?): String =
            if (info?.contains("NVIDIA", ignoreCase = true) == true) "auto-safe" else "vaapi-copy,auto-copy-safe"

        /**
         * The render node of the GPU Skiko draws with ([info]), for libmpv to decode on (B-104): left to itself, libmpv's VA-API
         * opens the first node, which on a laptop whose discrete GPU has it is the GPU that does not draw, and fails there, so
         * that decoding went to the discrete GPU and woke it. Null, for libmpv's own choice as before, where it is not certain:
         * the vendor unknown or NVIDIA's (no VA-API), no node of it, or more than one.
         */
        internal fun drawingNode(info: String?, drm: java.io.File = java.io.File("/sys/class/drm")): String? {
            val drawn = info?.lineSequence()?.firstOrNull { it.startsWith("Vendor:") }?.lowercase() ?: return null
            val vendor = when {
                "intel" in drawn -> "0x8086"
                "amd" in drawn || "ati technologies" in drawn -> "0x1002"
                // Mesa's own name for the vendor of some drivers: the model says whose GPU it is.
                "mesa" in drawn -> when {
                    info.contains("Intel", ignoreCase = true) -> "0x8086"
                    info.contains("AMD", ignoreCase = true) || info.contains("Radeon", ignoreCase = true) -> "0x1002"
                    else -> return null
                }
                else -> return null
            }
            val nodes = drm.listFiles { file -> file.name.startsWith("renderD") }.orEmpty().filter { node ->
                runCatching { node.resolve("device/vendor").readText().trim() }.getOrNull().equals(vendor, ignoreCase = true)
            }
            return nodes.singleOrNull()?.let { "/dev/dri/${it.name}" }
        }

        /** mpv's X11 GPU contexts, in order: EGL, then GLX, then Vulkan. */
        const val X11_CONTEXTS = "x11egl,x11,x11vk"
    }
}

/** What this build recorded about its commit (see `generateBuildIdentity`); the version alone where it recorded nothing. */
internal fun readBuildIdentity(): BuildIdentity =
    BuildIdentity.parse(DesktopPlatform::class.java.getResource("/dev/reflux/desktop/build-identity.properties")?.readText())
