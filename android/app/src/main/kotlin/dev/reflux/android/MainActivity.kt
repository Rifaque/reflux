package dev.reflux.android

import android.annotation.SuppressLint
import android.app.Application
import android.Manifest
import android.app.PictureInPictureParams
import android.app.PictureInPictureUiState
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.Lifecycle
import android.app.UiModeManager
import android.content.Intent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color.TRANSPARENT
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.os.SystemClock
import dev.reflux.core.diagnostics.StartLog
import dev.reflux.core.diagnostics.StartTrace
import android.util.Rational
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.SurfaceView
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.ui.platform.LocalLayoutDirection
import dev.reflux.ui.SystemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.text.Cue
import dev.reflux.android.download.VisibleActivities
import dev.reflux.android.engine.AndroidEnvironment
import dev.reflux.android.launcher.WatchNextLink
import dev.reflux.android.launcher.WatchNextPublisher
import dev.reflux.android.playback.Media3Player
import dev.reflux.core.input.GamepadButton
import dev.reflux.library.LibraryBackupException
import dev.reflux.library.NewerLibraryException
import dev.reflux.core.input.InputMapping
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.ui.RefluxApp
import dev.reflux.ui.player.MiniPlayerSurface
import dev.reflux.ui.player.PlayerOverlay
import dev.reflux.ui.player.SystemWindowOverlay
import dev.reflux.ui.player.VideoStage
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.ui.layout.layout
import dev.reflux.ui.player.VideoPlacement
import dev.reflux.ui.player.rememberVideoPlacement
import dev.reflux.ui.state.BackRoute
import dev.reflux.ui.state.PlayerPresentation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.syncMonitoringSchedule
import dev.reflux.ui.theme.RefluxColors
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus

/** Holds the engine for the life of the process, so that it outlives any one screen. */
class RefluxApplication : Application() {
    private val made = lazy { AndroidEnvironment(this) }
    val environment: AndroidEnvironment by made

    /** Whether a window of Reflux is in view, for what is told only when none is. */
    val visible = VisibleActivities()

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(visible)
    }

    /** Whether the library is open, for a test of the start itself. */
    internal val opened: Boolean get() = made.isInitialized()

    private var opening: Deferred<AndroidEnvironment>? = null

    /**
     * Opens the library and what is connected to it, off the thread that draws: it reads the database, copies it before a format
     * change, and unseals what was stored of each server (PERF-05). Once for the process; one that failed is tried again.
     */
    @Synchronized
    fun open(): Deferred<AndroidEnvironment> = if (opened && opening == null) CompletableDeferred(environment.also { it.startOffline(scope) }) else opening?.takeUnless { it.isCancelled }
        ?: CoroutineScope(SupervisorJob() + Dispatchers.IO).async { environment.also { it.startOffline(scope) } }.also { opening = it }

    /** For what must not stop when a screen goes away: a copy being made for offline is one. */
    val scope = CoroutineScope(SupervisorJob() + CoroutineExceptionHandler { _, error -> environment.report("An unexpected error was not handled", error) })

    /** The launcher's Watch Next row, where the device has one. */
    val watchNext: WatchNextPublisher by lazy { WatchNextPublisher(this, environment.library, environment.artwork, environment::report) }
}

/**
 * The Android shell: one activity that hosts the shared experience layer over a video surface, hands it
 * normalized input, and carries out what only the platform can (the folder picker, system bars,
 * orientation, keeping the screen on).
 */
class MainActivity : ComponentActivity() {
    private lateinit var platform: AndroidPlatform
    private lateinit var app: AppState
    private val sticks = StickDirections()

    /**
     * What the app's work runs in. Not the activity's lifecycle scope: that is cancelled before [onDestroy] runs, and what the
     * playback has still to do when it ends (record its place, let go of the engine and the stream) would be cancelled with
     * it. It ends when the playback has been let go (see [onDestroy]).
     */
    private lateinit var work: CoroutineScope

    /** Where the picture is in the window: the system's window animates out of and into it. */
    private var pictureBounds by mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)

    private var pendingFolder: CompletableDeferred<Uri?>? = null
    private val folderPicker = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
        pendingFolder?.complete(tree)
        pendingFolder = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // The platform's launch screen hands over to the first frame as soon as the library is open: nothing else holds it.
        val launch = installSplashScreen()
        followStart()
        enableEdgeToEdge(SystemBarStyle.dark(TRANSPARENT), SystemBarStyle.dark(TRANSPARENT))
        super.onCreate(savedInstanceState)
        getSystemService(android.hardware.input.InputManager::class.java)?.registerInputDeviceListener(stickWatcher, null)
        val opening = (application as RefluxApplication).open()
        if (opening.isCompleted) return begin(opening, savedInstanceState == null)
        launch.setKeepOnScreenCondition { !begun && !isFinishing }
        lifecycleScope.launch {
            opening.join()
            begin(opening, savedInstanceState == null)
        }
    }

    /** Whether there is an app behind this activity yet: until the library is open the system's calls find none. */
    private val begun: Boolean get() = ::app.isInitialized

    /** Everything that needs the library, once it is open: in [onCreate] itself when Reflux was running already. */
    private fun begin(opening: Deferred<AndroidEnvironment>, fresh: Boolean) {
        @OptIn(ExperimentalCoroutinesApi::class)
        when (val failure = opening.getCompletionExceptionOrNull()) {
            null -> Unit
            is NewerLibraryException, is LibraryBackupException -> return libraryNotOpened(failure.message!!)
            else -> throw failure
        }
        @OptIn(ExperimentalCoroutinesApi::class)
        val environment = opening.getCompleted()
        StartTrace.mark("environment")
        platform = AndroidPlatform(environment, television()).also {
            it.pickFolder = ::pickFolder
            it.transfer.pickDestination = ::pickFolder
            it.transfer.send = { intent -> runCatching { startActivity(intent) }.isSuccess }
            it.allowStorage = ::allowStorage
            it.share = ::share
            it.askNotifications = ::askForNotifications
            it.notificationsOff = { !getSystemService(android.app.NotificationManager::class.java).areNotificationsEnabled() }
            it.notificationSettings = ::openNotificationSettings
            if (Build.VERSION.SDK_INT >= dev.reflux.core.net.LocalNetworkAccess.ENFORCED_FROM_SDK) it.homeNetwork = LocalNetworkPermission(
                this, ::shouldShowRequestPermissionRationale, ::askForHomeNetwork, ::startActivity,
            )
            it.browse = ::browse
            it.systemLock = SystemLock(this)
            it.haptics = AndroidDeviceHaptics(this)
            it.rumble = AndroidControllerRumble(this)
            it.fullyDrawn = { runCatching { reportFullyDrawn() } }
        }
        // The last line of defence: a failure nobody handled is written down instead of ending the app.
        work = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate + CoroutineExceptionHandler { _, error -> platform.report("An unexpected error was not handled", error) })
        app = AppState(environment.library, environment.pipeline, environment.registry::resolve, platform, work).also { it.start() }
        // The background schedule says what the profiles want (NOTIF-06), also for a device set up before this build.
        app.syncMonitoringSchedule()
        platform.enterSystem = ::enterPictureInPicture

        // Back is handled where the state says so, by handlers that are enabled only while Reflux has something to do with it
        // (see Shell): nothing is enabled at the root, so the system's own Back runs there, with its animation.
        setContent { Shell() }
        StartTrace.mark("content set")
        // Outside touch mode Android gives the window's focus back to the first control it finds whenever the focused one
        // goes (a page left, a button gone), and when a controller takes the window out of touch mode. Reflux is told, so
        // that such focus counts as none and the page's own start, or the item to come back to, takes it (B-155).
        window.decorView.viewTreeObserver.addOnGlobalFocusChangeListener { old, new ->
            if (old == null && new != null && !new.isInTouchMode) app.onFocusPlacedByPlatform()
        }
        keepWatchNextCurrent()
        // Launched from a Watch Next card: the first time only, not again when the activity is recreated.
        if (fresh) continueFromLauncher(intent)
    }

    /**
     * Where a start's time goes (PERF-04), in the log under `RefluxStart`, only when asked for:
     * `adb shell setprop log.tag.RefluxStart DEBUG`. Counted from the process's own start.
     */
    private fun followStart() {
        if (!Log.isLoggable(START_TAG, Log.DEBUG)) return
        StartTrace.follow(StartLog(Process.getStartElapsedRealtime(), SystemClock::elapsedRealtime, guard = { synchronized(StartTrace, it) }) { Log.d(START_TAG, it) })
        StartTrace.mark("activity")
        window.decorView.post { StartTrace.mark("first pass") }
    }

    /** The library is left as it is, and this activity ends before it began: [LibraryNotOpenedActivity] says why (UPD-09). */
    private fun libraryNotOpened(why: String) {
        startActivity(LibraryNotOpenedActivity.saying(this, why))
        finish()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (begun) continueFromLauncher(intent) else setIntent(intent)
    }

    /**
     * A Watch Next card names a work and the profile whose Continue Watching it was; Reflux opens it in that profile
     * and plays it from where that viewer is (docs/product/WATCH_STATE.md, "Profiles").
     */
    private fun continueFromLauncher(intent: Intent?) {
        openedFile(intent)?.let { return app.openFromOutside(it) }
        val target = WatchNextLink.target(intent?.dataString) ?: return
        app.continueFromOutside(target.itemId, target.profile)
    }

    /** A video another app asked Reflux to play (SRC-08): read as hostile input, and nothing but a video's address is taken. */
    private fun openedFile(intent: Intent?): dev.reflux.core.intake.OpenTarget? =
        intent?.takeIf { it.action == Intent.ACTION_VIEW }?.let { dev.reflux.core.intake.OpenRequests.parse(it.dataString, it.type) }

    /**
     * The launcher's row follows the user's state: whenever it may have changed (a playback stopped, a
     * work was marked, a scan brought news), shortly after, once things are quiet; and when the user leaves.
     */
    @OptIn(FlowPreview::class)
    private fun keepWatchNextCurrent() {
        val watchNext = (application as RefluxApplication).watchNext
        if (!watchNext.supported) return
        lifecycleScope.launch {
            snapshotFlow { app.revision }.debounce(WATCH_NEXT_QUIET_MS).collectLatest { watchNext.publish() }
        }
    }

    /** Whether this device is a television: what the system says it is, not what size its screen happens to be. */
    private fun television(): Boolean =
        getSystemService(UiModeManager::class.java)?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
            packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)

    private var pendingStorage: CompletableDeferred<Boolean>? = null
    private val storagePermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        pendingStorage?.complete(granted)
        pendingStorage = null
    }

    private var pendingHomeNetwork: CompletableDeferred<Unit>? = null
    private val homeNetworkPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        pendingHomeNetwork?.complete(Unit)
        pendingHomeNetwork = null
    }

    /** The system's question about the home network; it ends when it is answered. */
    private suspend fun askForHomeNetwork(permission: String) {
        val answer = pendingHomeNetwork ?: CompletableDeferred<Unit>().also {
            pendingHomeNetwork = it
            homeNetworkPermission.launch(permission)
        }
        answer.await()
    }

    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    /** Asks for the permission to show the downloads' notification, at the first download the viewer starts and never again; a refusal leaves the download running. */
    private fun askForNotifications() {
        val preferences = getSharedPreferences("downloads", MODE_PRIVATE)
        val granted = checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!dev.reflux.android.download.NotificationAsk.shouldAsk(android.os.Build.VERSION.SDK_INT, granted, preferences.getBoolean("askedNotifications", false))) return
        preferences.edit().putBoolean("askedNotifications", true).apply()
        runOnUiThread { runCatching { notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS) } }
    }

    private fun openNotificationSettings(): Boolean = runCatching {
        startActivity(Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, packageName))
        true
    }.getOrDefault(false)

    /** The system's own question, asked when the user first goes to choose a folder on a television. */
    /** The system's share sheet with [text]: the person chooses where it goes. */
    private fun share(subject: String, text: String): Boolean = runCatching {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_SUBJECT, subject).putExtra(Intent.EXTRA_TEXT, text)
        startActivity(Intent.createChooser(send, "Send the support report"))
        true
    }.getOrDefault(false)

    /** A browser on [url], where the device has one. */
    private fun browse(url: String): Boolean = runCatching {
        // SEC-04: only a web link is opened, whatever a server or a feed said.
        val link = dev.reflux.core.intake.WebAddress.link(url) ?: return@runCatching false
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)).addCategory(Intent.CATEGORY_BROWSABLE))
        true
    }.getOrDefault(false)

    private suspend fun allowStorage(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_VIDEO else Manifest.permission.READ_EXTERNAL_STORAGE
        if (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) return true
        pendingStorage?.complete(false)
        val result = CompletableDeferred<Boolean>().also { pendingStorage = it }
        storagePermission.launch(permission)
        return result.await()
    }

    private suspend fun pickFolder(): Uri? {
        pendingFolder?.complete(null)
        val result = CompletableDeferred<Uri?>().also { pendingFolder = it }
        folderPicker.launch(null)
        return result.await()
    }

    @Composable
    private fun Shell() {
        val session = app.playback
        val player = platform.player
        val presentation = session?.presentation
        // The session's state is read here so that what Back does (it depends on whether something is playing) is current.
        val status = session?.state?.collectAsState()?.value?.status
        val placement = rememberVideoPlacement(app, travels = true)
        val route = app.backRoute
        val reduceMotion = platform.accessibility.reduceMotion

        Box(Modifier.fillMaxSize().background(RefluxColors.background)) {
            // Edge to edge: Reflux draws under the system's bars and keeps its controls clear of them itself. Only the
            // keyboard, beyond the bars it covers, still makes room.
            // The bars' room is the page's whether or not they are in sight: only the full player hides them, over the page, and a
            // page that took their room and gave it back was laid out anew at every frame of their coming, its dock with it (B-370).
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            val insets = WindowInsets.systemBarsIgnoringVisibility.union(WindowInsets.displayCutout).asPaddingValues()
            val direction = LocalLayoutDirection.current
            val bars = SystemBars(
                top = insets.calculateTopPadding(),
                bottom = insets.calculateBottomPadding(),
                start = insets.calculateStartPadding(direction),
                end = insets.calculateEndPadding(direction),
            )
            // In the system's own window there is no page to read: the window is the picture.
            val page = if (presentation == PlayerPresentation.SYSTEM) Modifier.clearAndSetSemantics { } else Modifier
            // The keyboard's room is given to the pages, not taken from the window the layout is chosen from: a
            // tablet with its keyboard up is still a tablet (it had turned into a phone on its side on the Pad 7).
            // Whether the system keyboard is up: the phone's bar steps aside only while it is (B-036).
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            val imeShown = WindowInsets.isImeVisible
            SideEffect { app.systemKeyboardShown = imeShown }
            RefluxApp(app, page, bars = bars, keyboard = Modifier.windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.systemBars)))
            // Video is a platform surface beneath the controls: the engine keeps its direct path to the display. One surface
            // for the whole of a playback, put where the experience layer says (the window, the dock, out of sight) by
            // laying it out, never by making another (docs/product/PLAYBACK.md, "One session, several presentations").
            if (player != null) {
                // A surface per engine: a new playback's picture starts on a surface of its own, never on the last
                // frame another engine left in a buffer (B-001). The same engine keeps its one surface across the full
                // player, the dock, and the system's window, as before.
                key(player) {
                    // On a television nothing travels, and the film's pace is what matters.
                    val paced = platform.television || placement.full && app.playback?.controlsShown == false
                    LaunchedEffect(player, paced) {
                        // Only once it is at rest: the engine asks on a thread of its own, and what is taken back at once it asks for afterwards.
                        if (paced) kotlinx.coroutines.delay(PICTURE_AT_REST_MS)
                        player.pacesDisplay(paced)
                    }
                    VideoLayer(player, placement, subtitles = presentation != PlayerPresentation.MINI && placement.full, onPicture = { pictureBounds = it })
                }
                // In the dock, and on the way there and back, the picture is only the way back to the player.
                if (session != null && presentation != PlayerPresentation.SYSTEM && !(presentation == PlayerPresentation.FULL && placement.full)) {
                    VideoStage(placement, Modifier.fillMaxSize()) { MiniPlayerSurface(app, session, silent = false) }
                }
            }
            if (session != null && presentation == PlayerPresentation.FULL && placement.full) {
                PlayerOverlay(app, session, safe = Modifier.windowInsetsPadding(WindowInsets.safeDrawing))
            }
            // The system's window shows the picture, and what the viewer must not miss: its controls are the system's own.
            if (session != null && presentation == PlayerPresentation.SYSTEM) SystemWindowOverlay(app, session)
        }

        // Back, from the state alone. At most one of these is enabled, and none at the root: a callback that is always
        // enabled takes Back from the system, back-to-home animation and all. Android 16 sends Back only here.
        PredictiveBackHandler(enabled = (route == BackRoute.COLLAPSE || route == BackRoute.DISMISS) && !reduceMotion) { progress ->
            try {
                progress.collect { event -> app.backPreview = event.progress }
                app.backPreview = null
                app.dispatch(SemanticAction.BACK)
            } catch (cancelled: CancellationException) {
                // The gesture was taken back: nothing but the preview moved, so letting it go is all there is to restore.
                app.backPreview = null
                throw cancelled
            }
        }
        BackHandler(enabled = route == BackRoute.APP || route == BackRoute.SYSTEM_PRESENTATION || ((route == BackRoute.COLLAPSE || route == BackRoute.DISMISS) && reduceMotion)) {
            if (!app.dispatch(SemanticAction.BACK)) moveTaskToBack(true)
        }
        // Before Android 12 there is no system animation to keep, and the root activity would otherwise be finished.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) BackHandler(enabled = route == BackRoute.SYSTEM) { moveTaskToBack(true) }

        // The system's next and previous controls are the same semantic actions as everyone else's.
        DisposableEffect(player) {
            player?.onSkip = { forward -> runOnUiThread { app.dispatch(if (forward) SemanticAction.NEXT else SemanticAction.PREVIOUS) } }
            onDispose { player?.onSkip = null }
        }
        // Leaving the app while something plays keeps it on screen in a small window, shaped like the picture.
        val aspect = player?.videoAspect?.collectAsState()?.value
        val eligible = PictureInPicture.eligible(presentation, status, session?.error != null, session?.upNext != null)
        // Told to the system, not to this composition, and once the picture has come to rest: it changes at every frame of its way.
        LaunchedEffect(eligible, aspect) {
            var first = true
            snapshotFlow { pictureBounds }.collectLatest { bounds ->
                if (!first) delay(PICTURE_RESTS_MS)
                first = false
                continuesInWindow(eligible, aspect, bounds)
            }
        }

        // While the full player has the screen the system bars are away; browsing with a mini-player has them, and the screen
        // stays on while something plays, in whichever window.
        val watching = presentation == PlayerPresentation.FULL
        val playing = status.let { it == PlayerStatus.PLAYING || it == PlayerStatus.BUFFERING || it == PlayerStatus.LOADING }
        DisposableEffect(watching) {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            if (watching) {
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            }
            onDispose { controller.show(WindowInsetsCompat.Type.systemBars()) }
        }
        DisposableEffect(playing && session != null) {
            if (playing && session != null) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            onDispose { window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
        }
        // Fullscreen on a handheld is the picture across the long side of the screen. A television has one side.
        if (!platform.television) LaunchedEffect(platform.fullscreen) {
            requestedOrientation = if (platform.fullscreen) ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    @SuppressLint("RestrictedApi") // the toolkit marks this override as its own; it is how an activity sees every key
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (!begun) return super.dispatchKeyEvent(event)
        val button = Input.gamepadButton(event)
        if (button != null) platform.rumble?.used(event.deviceId)
        if (heldBack(event, button)) return true
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) keyDevices[event.keyCode] = event.deviceId
        if (button == GamepadButton.TRIGGER_RIGHT && event.repeatCount == 0) app.onTriggerHold(event.deviceId.toString(), down = event.action == KeyEvent.ACTION_DOWN)
        if (event.action == KeyEvent.ACTION_DOWN) {
            val handled = when {
                button != null -> app.onGamepadButton(button, Input.family(event.device))
                // A held key repeats as presses with a count: a held seek is one seek (docs/product/INPUT_MODEL.md).
                else -> Input.key(event)?.let { app.onKey(it, repeat = event.repeatCount > 0) } ?: false
            }
            if (handled) return true
            // A controller's cancel button where Reflux has no use for Back is the system's Back, as a remote's is: the
            // system's own handling of it is suppressed below, so it is given on here.
            if (button != null && button == InputMapping.cancelButton(Input.family(event.device)) && app.backRoute == BackRoute.SYSTEM) {
                if (event.repeatCount == 0) onBackPressedDispatcher.onBackPressed()
                return true
            }
        } else if (event.action == KeyEvent.ACTION_UP && button == null) {
            keyDevices.remove(event.keyCode)
            val key = Input.key(event)
            // Taken back by the system, it was neither pressed nor let go.
            if (key != null && event.isCanceled) app.onKeyLost(key)
            if (key != null && app.onKeyReleased(key)) return true
        }
        // A controller's buttons are Reflux's; the system's fallbacks for them (B as Back) would act twice.
        if (button != null && (event.isFromSource(InputDevice.SOURCE_GAMEPAD) || event.keyCode in KeyEvent.KEYCODE_BUTTON_A..KeyEvent.KEYCODE_BUTTON_MODE)) return true
        return super.dispatchKeyEvent(event)
    }

    /** Which device each key that is down is on: one that goes away does not say that they were let go. */
    private val keyDevices = HashMap<Int, Int>()

    /** The controllers whose right trigger is pulled, where it is an axis: some have no button for it at all. */
    private val pulledTriggers = HashSet<Int>()

    private fun rightTrigger(event: MotionEvent) {
        val travel = maxOf(event.getAxisValue(MotionEvent.AXIS_RTRIGGER), event.getAxisValue(MotionEvent.AXIS_GAS))
        val before = event.deviceId in pulledTriggers
        val pulled = dev.reflux.core.input.TriggerPull.pulled(travel, before)
        if (pulled == before) return
        if (pulled) pulledTriggers += event.deviceId else pulledTriggers -= event.deviceId
        app.onTriggerHold(event.deviceId.toString(), pulled)
    }

    /** A Back (a controller's cancel button, or a remote's Back) waiting for its release while the mini-player is up (B-052). */
    private var backDown: Int? = null
    private var backHeldDone = false
    private val backHold = Runnable {
        if (backDown != null && !backHeldDone) {
            backHeldDone = true
            app.onBackHeld()
        }
    }

    /**
     * B-052: with the mini-player up, a short Back is Back, and a held one closes what plays. Back then acts when it is let
     * go, or after [dev.reflux.ui.state.BACK_HOLD_MS] held; never both. Elsewhere this does nothing and Back is as it always was.
     */
    // A remote's Back is read as a key only before Android 13, where the system still delivers it as one (a television such as
    // Fire OS 7 among them). From 13 Back belongs to the back callbacks (predictive back), which have no notion of a held key, so
    // there the mini-player is closed with Stop or by a controller's B, a gamepad button rather than Back.
    @SuppressLint("GestureBackNavigation")
    private fun heldBack(event: KeyEvent, button: GamepadButton?): Boolean {
        val family = Input.family(event.device)
        val isBack = if (button != null) button == InputMapping.cancelButton(family) else event.keyCode == KeyEvent.KEYCODE_BACK && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        if (!isBack) return false
        val main = window?.decorView ?: return false
        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount > 0) return backDown == event.keyCode
                if (!app.backWaitsForRelease) return false
                backDown = event.keyCode
                backHeldDone = false
                app.backHold(true)
                main.removeCallbacks(backHold)
                main.postDelayed(backHold, dev.reflux.ui.state.BACK_HOLD_MS)
                return true
            }
            KeyEvent.ACTION_UP -> {
                if (backDown != event.keyCode) return false
                backDown = null
                main.removeCallbacks(backHold)
                app.backHold(false)
                if (!backHeldDone) {
                    // Let go in time: the Back it was.
                    val handled = if (button != null) app.onGamepadButton(button, family) else app.onKey(dev.reflux.core.input.Key.BACK)
                    if (!handled && app.backRoute == BackRoute.SYSTEM) onBackPressedDispatcher.onBackPressed()
                }
                return true
            }
        }
        return false
    }

    /** The controller whose right stick is off centre now (B-029): its going away ends what the stick was doing. */
    private var stickDevice: Int? = null

    private val stickWatcher = object : android.hardware.input.InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = Unit
        override fun onInputDeviceChanged(deviceId: Int) = Unit
        override fun onInputDeviceRemoved(deviceId: Int) {
            if (deviceId == directionsDevice) {
                directionsDevice = null
                stopDirections()
            }
            pulledTriggers -= deviceId
            if (begun) {
                app.onTriggerHold(deviceId.toString(), down = false)
                keyDevices.filterValues { it == deviceId }.keys.forEach { code ->
                    keyDevices.remove(code)
                    Input.key(KeyEvent(KeyEvent.ACTION_UP, code))?.let(app::onKeyLost)
                }
            }
            if (deviceId != stickDevice || !begun) return
            stickDevice = null
            app.onRightStick(null, dev.reflux.core.input.ControllerFamily.GENERIC)
        }
    }

    /** The right stick's horizontal axis: Android's `AXIS_Z` on a standard gamepad, where it is a stick (−1 to 1), not a trigger. */
    private fun rightStickX(event: MotionEvent): Float? {
        val range = event.device?.getMotionRange(MotionEvent.AXIS_Z, InputDevice.SOURCE_JOYSTICK) ?: return null
        if (range.min >= 0f) return null
        return event.getAxisValue(MotionEvent.AXIS_Z).takeIf { kotlin.math.abs(it) > range.flat.coerceAtLeast(0.12f) } ?: 0f
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (!begun) return super.dispatchGenericMotionEvent(event)
        if (event.isFromSource(InputDevice.SOURCE_JOYSTICK) && event.action == MotionEvent.ACTION_MOVE) {
            rightStickX(event)?.let { value ->
                if (value != 0f || stickDevice == event.deviceId) app.onRightStick(value, Input.family(event.device))
                stickDevice = if (value != 0f) event.deviceId else null
            }
            rightTrigger(event)
            val presses = sticks.presses(event, SystemClock.uptimeMillis())
            if (presses.isNotEmpty()) {
                platform.rumble?.used(event.deviceId)
                directionsFamily = Input.family(event.device)
                directionsDevice = event.deviceId
            }
            presses.forEach { app.onGamepadButton(it, Input.family(event.device)) }
            repeatDirections()
            // Every joystick motion is Reflux's: one left unhandled is turned by the system into directional keys of its
            // own, which moved focus a second time and raced while the stick was held (B-153).
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }

    private var directionsFamily = dev.reflux.core.input.ControllerFamily.GENERIC
    private var directionsDevice: Int? = null
    private val directionRepeat = Runnable {
        sticks.repeat(SystemClock.uptimeMillis())?.let { app.onGamepadButton(it, directionsFamily) }
        repeatDirections()
    }

    /** Schedules the held direction's next press, or stops when nothing is held. */
    private fun repeatDirections() {
        window.decorView.removeCallbacks(directionRepeat)
        val at = sticks.nextRepeatAt ?: return
        window.decorView.postDelayed(directionRepeat, (at - SystemClock.uptimeMillis()).coerceAtLeast(0L))
    }

    private fun stopDirections() {
        sticks.reset()
        window.decorView.removeCallbacks(directionRepeat)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // A stick held while a system window took the input never reports its release here.
        if (!hasFocus) {
            stopDirections()
            keyDevices.clear()
            if (begun) app.forgetHolds()
        }
    }

    private var windowOnLeave = false
    private var windowShape: Rational? = null
    private var windowSource: android.graphics.Rect? = null

    /** Tells the system whether leaving the app should shrink it into a floating window, of what shape, and out of what part of the screen. */
    private fun continuesInWindow(enabled: Boolean, aspect: Float?, picture: androidx.compose.ui.geometry.Rect?) {
        if (!leavesIntoWindow(platform.television, packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE))) return
        windowOnLeave = enabled
        windowShape = PictureInPicture.shape(aspect)?.let { (width, height) -> Rational(width, height) }
        // The picture, not the letterbox around it: the window grows out of what the viewer sees.
        windowSource = picture?.takeIf { it.width > 0f && it.height > 0f }?.let {
            android.graphics.Rect(it.left.toInt(), it.top.toInt(), it.right.toInt(), it.bottom.toInt())
        }
        runCatching { setPictureInPictureParams(pictureInPictureParams()) }
    }

    private fun pictureInPictureParams(): PictureInPictureParams = PictureInPictureParams.Builder().apply {
        windowShape?.let(::setAspectRatio)
        windowSource?.let(::setSourceRectHint)
        if (Build.VERSION.SDK_INT >= 31) {
            setAutoEnterEnabled(windowOnLeave)
            setSeamlessResizeEnabled(true)
        }
    }.build()

    /** The experience layer asked for the system's window (Back at Home with something playing); the window is reported by [onPictureInPictureModeChanged]. */
    private fun enterPictureInPicture(): Boolean =
        leavesIntoWindow(platform.television, packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) &&
            runCatching { enterPictureInPictureMode(pictureInPictureParams()) }.getOrDefault(false)

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // Newer systems enter by themselves (the gesture animates into the window); older ones are asked here.
        if (windowOnLeave && Build.VERSION.SDK_INT < 31) runCatching { enterPictureInPictureMode(pictureInPictureParams()) }
    }

    /** Android 15 and later say the window is on its way: the controls go before the animation starts, so it shows only the picture. */
    @RequiresApi(31)
    override fun onPictureInPictureUiStateChanged(pipState: PictureInPictureUiState) {
        super.onPictureInPictureUiStateChanged(pipState)
        if (Build.VERSION.SDK_INT >= 35 && begun) app.systemTransition = pipState.isTransitioningToPip
        Log.i(TAG, "pip ui state: transitioning=${if (Build.VERSION.SDK_INT >= 35) pipState.isTransitioningToPip else null} stashed=${pipState.isStashed}")
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        if (!begun) return
        app.systemTransition = false
        Log.i(TAG, "pip mode changed: in=$isInPictureInPictureMode lifecycle=${lifecycle.currentState}")
        if (isInPictureInPictureMode) {
            app.playback?.enterSystem()
            return
        }
        // Brought back, or closed: a closed window stops the activity, and an expanded one keeps it going.
        val expanded = PictureInPicture.expanded(lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
        app.playback?.leaveSystem(expanded)
    }

    override fun onStart() {
        super.onStart()
        if (!begun) return
        platform.player?.wake()
        app.windowShown = true
    }

    override fun onResume() {
        super.onResume()
        // The permission may have been changed in the system's settings meanwhile.
        if (begun) platform.homeNetwork?.read()
    }

    override fun onPause() {
        // A profile with a PIN leaves nothing of its content in the system's list of recent applications (PROF-07).
        if (begun && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) setRecentsScreenshotEnabled(!app.concealsContent)
        super.onPause()
    }

    override fun onStop() {
        super.onStop()
        if (!begun) return
        app.windowShown = false
        // Leaving Reflux asks for the PIN on return, for a profile that chose so.
        app.leftReflux()
        // Nothing keeps playing unseen: an activity in a floating window is not stopped, one that was
        // closed, covered, or left with the screen off is. Unseen, it holds no decoder either.
        platform.player?.let {
            it.pause()
            it.standBy()
        }
        // Leaving Reflux is when the launcher should know where the user is; the work playing records its place first.
        val application = application as RefluxApplication
        if (application.watchNext.supported) application.scope.launch {
            // Pausing reports the position; it is written before the row is.
            delay(WATCH_NEXT_QUIET_MS)
            app.playback?.recorded()
            application.watchNext.publish()
        }
    }

    /** Short of memory, in front or behind other applications: the kept artwork goes, which a stick with little of it needs most. */
    @Suppress("DEPRECATION") // The levels while in front are no longer sent from Android 14; Fire OS still does.
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (begun && (level == TRIM_MEMORY_RUNNING_CRITICAL || level >= TRIM_MEMORY_BACKGROUND)) platform.giveUpMemory()
    }

    override fun onDestroy() {
        getSystemService(android.hardware.input.InputManager::class.java)?.unregisterInputDeviceListener(stickWatcher)
        if (!begun) return super.onDestroy() // the library was not opened
        platform.rumble?.let { it.stop(); it.close() }
        platform.sounds.close()
        // However the activity ends (finished, recreated for a change it does not handle, taken by the system), what plays is
        // ended with it: its place is recorded and its engine, surface, and audio focus are let go. A new activity starts with
        // nothing playing; a playback left running with no activity to show it would be a second one beside the next.
        val release = app.playback?.close()
        if (release == null) work.cancel() else release.invokeOnCompletion { work.cancel() }
        super.onDestroy()
    }
}

private const val TAG = "RefluxPip"

/**
 * Whether leaving the app while something plays shrinks it into a floating window: on a handheld whose system
 * offers one. A television's remote cannot reach such a window, and Fire OS pauses the playing session as Home
 * is pressed, which left a frozen picture over its home screen; there, leaving pauses and the place is kept.
 */
internal fun leavesIntoWindow(television: Boolean, systemOffersIt: Boolean): Boolean = systemOffersIt && !television

/** How long the user's state is quiet before the launcher's row is brought up to date (the platform asks for under 5 s). */
private const val WATCH_NEXT_QUIET_MS = 2_000L

/** The log tag of a start's steps (PERF-04). */
private const val START_TAG = "RefluxStart"

/** How long the picture has been where it is before the system hears of it. */
private const val PICTURE_RESTS_MS = 100L
private const val PICTURE_AT_REST_MS = 500L

/**
 * The video, letterboxed to its own shape, with subtitles drawn over it.
 *
 * It is laid out once, across the window, and drawn where [placement] says: on the way to the dock and back only the layer that holds it
 * is moved and scaled, by the compositor. Laid out again at every frame, the system's surface made each of them wait for it (B-370).
 */
@Composable
private fun VideoLayer(player: Media3Player, placement: VideoPlacement, subtitles: Boolean, onPicture: (androidx.compose.ui.geometry.Rect) -> Unit) {
    val fileAspect by player.videoAspect.collectAsState()
    val picture by player.pictureAdjust.collectAsState()
    val aspect = fileAspect?.let { dev.reflux.core.playback.PictureLayout.aspect(it, picture) }
    val size by player.videoSize.collectAsState()
    val cues by player.cues.collectAsState()
    val clearance by player.subtitleClearance.collectAsState()
    val style by player.subtitleStyle.collectAsState()
    var view by remember { mutableStateOf<SurfaceView?>(null) }
    // A buffer of the picture's own size, so that putting the surface in the dock and back is the compositor scaling it, not a
    // buffer made again (VERIFICATION.md, M10 probe P1: no jank counted under it, 95% of frames legacy-janky without).
    LaunchedEffect(view, size) { size?.let { (width, height) -> view?.holder?.setFixedSize(width, height) } }
    // The engine is given the surface by what is shown, not by when the view happened to be made: this engine and this
    // view, attached while both are here and let go when either leaves. Made in the view's factory alone, an engine that
    // replaced another without a frame between them was never attached: its sound played over the last one's picture (B-001).
    DisposableEffect(player, view) {
        val surface = view
        if (surface != null) player.attach(surface)
        onDispose { if (surface != null) player.attach(null) }
    }
    val density = androidx.compose.ui.platform.LocalDensity.current
    BoxWithConstraints(
        // Out of sight is outside the window: the engine goes on rendering into it, undisturbed.
        Modifier.fillMaxSize().layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            layout(placeable.width, placeable.height) { placeable.place(if (placement.hidden) -2 * placeable.width else 0, 0) }
        }
            .graphicsLayer { clip = true; shape = BoxShape(placement.boundsIn(this.size.width, this.size.height), placement.pictureRadius.toPx()) }.background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        val container = maxWidth / maxHeight
        val (wide, high) = with(density) { maxWidth.toPx() to maxHeight.toPx() }
        val shape = aspect ?: container
        // How the picture, fitted in the window, is drawn: as it fits in the box it is in now.
        fun fitted(width: Float, height: Float) = minOf(width, height * shape)
        fun drawnAt(box: androidx.compose.ui.geometry.Rect) = fitted(box.width, box.height) / fitted(wide, high)
        // The viewer's fill and zoom (PLAY-09): the picture grows inside its box, which clips what overflows; subtitles stay put.
        fun grown(box: androidx.compose.ui.geometry.Rect) = dev.reflux.core.playback.PictureLayout.scale(shape, box.width / box.height, picture)
        val textSize = (minOf(maxWidth, maxHeight).value / 19f).coerceIn(14f, 30f)
        // While the controls show, text stays above them: their share of the window, less the band below the picture.
        val picture = if (shape < container) maxHeight else maxWidth / shape
        val lift = maxHeight * clearance - (maxHeight - picture) / 2
        LaunchedEffect(view, wide, high, shape) {
            val surface = view ?: return@LaunchedEffect
            snapshotFlow { placement.boundsIn(wide, high) to placement.pictureRadius }.collect { (box, radius) ->
                val drawn = drawnAt(box)
                surface.roundTo(box.width / drawn, box.height / drawn, with(density) { radius.toPx() } / drawn)
            }
        }
        Box(
            Modifier.aspectRatio(shape, matchHeightConstraintsFirst = shape < container).graphicsLayer {
                val box = placement.boundsIn(wide, high)
                val drawn = drawnAt(box)
                scaleX = drawn
                scaleY = drawn
                translationX = box.center.x - wide / 2f
                translationY = box.center.y - high / 2f
            }.onGloballyPositioned { onPicture(it.boundsInWindow()) },
        ) {
            AndroidView(
                factory = { context -> SurfaceView(context).also { surface -> view = surface } },
                modifier = Modifier.fillMaxSize().graphicsLayer { grown(placement.boundsIn(wide, high)).let { scaleX = it; scaleY = it } },
                // The picture says nothing to a screen reader, and the view holding it must not count as something over the
                // dock's picture box, which is the stop that speaks and acts: a node covered by another is left out of what
                // can be reached (PlayerAccessibilityOnDeviceTest).
                update = { surface ->
                    surface.importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    (surface.parent as? android.view.View)?.importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                },
                onRelease = { view = null },
            )
            // The dock's picture is too small to read lines on; they are on in the full player and in the system's window.
            if (subtitles) Subtitles(cues, textSize, lift, style)
        }
    }
}

/** The box the picture is in, within the window it is laid out in. */
private data class BoxShape(val box: androidx.compose.ui.geometry.Rect, val radius: Float) : androidx.compose.ui.graphics.Shape {
    override fun createOutline(size: androidx.compose.ui.geometry.Size, layoutDirection: androidx.compose.ui.unit.LayoutDirection, density: androidx.compose.ui.unit.Density) =
        androidx.compose.ui.graphics.Outline.Rounded(androidx.compose.ui.geometry.RoundRect(box, androidx.compose.ui.geometry.CornerRadius(radius)))
}

/**
 * Rounds what a surface puts on screen. A compositor layer ignores the toolkit's clip, so the dock's rounded corners are
 * given to the surface itself as its outline: the corners of the box it sits in (which may be larger than the picture, a
 * film of another shape being letterboxed in it), meeting the picture's own edges. Without a radius there is no outline.
 */
private fun SurfaceView.roundTo(containerWidth: Float, containerHeight: Float, radius: Float) {
    if (radius <= 0.5f) {
        if (clipToOutline) { clipToOutline = false; outlineProvider = android.view.ViewOutlineProvider.BACKGROUND }
        return
    }
    outlineProvider = object : android.view.ViewOutlineProvider() {
        override fun getOutline(view: android.view.View, outline: android.graphics.Outline) {
            val dx = (containerWidth - view.width) / 2f
            val dy = (containerHeight - view.height) / 2f
            val picture = android.graphics.Path().apply { addRect(0f, 0f, view.width.toFloat(), view.height.toFloat(), android.graphics.Path.Direction.CW) }
            val box = android.graphics.Path().apply { addRoundRect(-dx, -dy, view.width + dx, view.height + dy, radius, radius, android.graphics.Path.Direction.CW) }
            // The meeting of two convex shapes is convex, which every Android version this runs on can clip to.
            if (picture.op(box, android.graphics.Path.Op.INTERSECT)) outline.setConvexPath(picture) else outline.setRect(0, 0, view.width, view.height)
        }
    }
    clipToOutline = true
    invalidateOutline()
}

/** Where an image subtitle goes on a picture of [Placement]'s box, in the box's units. */
internal data class Placement(val x: Float, val y: Float, val width: Float, val height: Float)

/**
 * Image subtitles are placed on the canvas they were authored for, which is not always the picture: a 1920x818 film
 * carries PGS for 1920x1080, and placed by the picture their last line falls off it. The fractions a cue gives say
 * how tall that canvas is, and it is centred on the picture, as the film was on it.
 *
 * @param bitmapHeight the image's height as a share of its canvas; unset, the canvas is taken to be the picture.
 */
internal fun imagePlacement(left: Float, top: Float, size: Float, bitmapHeight: Float, imageWidth: Int, imageHeight: Int, boxWidth: Float, boxHeight: Float): Placement {
    val width = boxWidth * size.coerceIn(0f, 1f)
    val height = width * imageHeight / imageWidth.coerceAtLeast(1)
    val canvas = if (bitmapHeight == Cue.DIMEN_UNSET || bitmapHeight <= 0f) boxHeight else height / bitmapHeight
    return Placement(boxWidth * left, (boxHeight - canvas) / 2 + canvas * top, width, height)
}

/** Subtitle text along the bottom of the picture, and image subtitles where their stream places them. */
@Composable
private fun Subtitles(cues: List<Cue>, textSize: Float, lift: Dp, style: dev.reflux.core.playback.SubtitleStyle = dev.reflux.core.playback.SubtitleStyle.DEFAULT) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // The viewer's place (raised above the usual one) and the bar's are one lift, never added (SubtitleStyle.lift).
        val raised = maxHeight * (style.position / 100f)
        val scale = style.size / 100f
        for (cue in cues) {
            val image = cue.bitmap ?: continue
            val left = if (cue.position == Cue.DIMEN_UNSET) 0f else cue.position
            val top = if (cue.line == Cue.DIMEN_UNSET || cue.lineType != Cue.LINE_TYPE_FRACTION) 0f else cue.line
            val width = if (cue.size == Cue.DIMEN_UNSET) 1f else cue.size
            val made = imagePlacement(left, top, width, cue.bitmapHeight, image.width, image.height, maxWidth.value, maxHeight.value)
            // A picture subtitle takes the size and the place (about its bottom centre), never colours: it is a picture.
            val up = maxOf(raised.value, lift.value - (maxHeight.value - (made.y + made.height))).coerceAtLeast(0f)
            val place = made.copy(
                x = made.x + made.width * (1 - scale) / 2, y = made.y + made.height * (1 - scale) - up,
                width = made.width * scale, height = made.height * scale,
            )
            Image(
                bitmap = image.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                // Not limited to the box: a cropped film's subtitles sit on a taller canvas than its picture.
                modifier = Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
                    .offset(place.x.dp, place.y.dp).requiredSize(place.width.dp, place.height.dp),
            )
        }
        val text = cues.mapNotNull { it.text?.toString()?.trim()?.takeIf(String::isNotEmpty) }.joinToString("\n")
        if (text.isNotEmpty()) {
            val base = TextStyle(fontSize = (textSize * scale).sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            val back = style.background
            Box(
                Modifier.align(Alignment.BottomCenter).padding(horizontal = 24.dp).padding(bottom = maxOf(maxHeight * 0.07f + raised, lift))
                    .then(if (back != null) Modifier.background(Color(back.argb).copy(alpha = style.backgroundOpacity / 100f), androidx.compose.foundation.shape.RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 2.dp) else Modifier),
            ) {
                // The outline is the same text stroked beneath it; the shadow is the text's own.
                if (style.outline.sizePx > 0f) {
                    BasicText(text, style = base.copy(color = Color.Black, drawStyle = androidx.compose.ui.graphics.drawscope.Stroke(width = style.outline.sizePx * 1.5f)))
                }
                BasicText(
                    text,
                    style = base.copy(
                        color = Color(style.text.argb),
                        shadow = if (style.shadow) Shadow(Color.Black, Offset(0f, 1.5f), blurRadius = 6f) else null,
                    ),
                )
            }
        }
    }
}
