package dev.reflux.android

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.engine.AndroidEnvironment
import dev.reflux.android.storage.DocumentTree
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.android.storage.TreeEntry
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaVersion
import dev.reflux.core.model.SourceId
import dev.reflux.core.playback.Player
import dev.reflux.core.playback.PlayerState
import dev.reflux.core.source.MediaSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.File

internal const val MINUTE = 60_000L

internal val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

/** A real folder in the app's own storage, served as a document tree: what the system picker would hand over, without the picker. */
internal class FolderTree(private val root: File) : DocumentTree {
    var present = true

    /** Folders, by path, whose listing fails: a drive removed partway through a scan. */
    val unreadable = mutableSetOf<String>()
    override val rootDocumentId: String = root.path
    override fun reachable() = present && root.isDirectory
    override fun children(documentId: String): List<TreeEntry> {
        check(present) { "the folder is gone" }
        check(documentId !in unreadable) { "the folder cannot be read" }
        return File(documentId).listFiles().orEmpty().map { TreeEntry(it.path, it.name, it.isDirectory, it.length(), it.lastModified()) }
    }

    override fun open(documentId: String): String = File(documentId).toURI().toString().replace("file:/", "file:///").replace("file:////", "file:///")
}

/** The engine over a fresh, private directory, with one local folder registered as a source. */
internal class DeviceWorld(name: String) {
    // Not the cache directory: a device short of space clears that behind a running test.
    val directory: File = File(context.filesDir, "reflux-test-$name-${System.nanoTime()}").also { it.mkdirs() }
    val media: File = File(directory, "media").also { it.mkdirs() }
    val environment = AndroidEnvironment(context, dataDirectory = File(directory, "data").also { it.mkdirs() }, databaseName = null)
    val tree = FolderTree(media)
    val folder = DocumentTreeSource(tree, "test://$name", "Phone storage")
    private val extra = HashMap<SourceId, MediaSource>()
    val sources = { id: SourceId -> extra[id] ?: environment.registry.resolve(id) }

    init {
        environment.library.addSource(folder, "test://$name")
        environment.registry.register(folder)
    }

    fun add(source: MediaSource, config: String) {
        environment.library.addSource(source, config)
        environment.registry.register(source)
        extra[source.descriptor.id] = source
    }

    /** Puts the generated test clip (three minutes of video with English audio) into the folder at [path]. */
    fun clip(path: String): File = File(media, path).also { file ->
        file.parentFile?.mkdirs()
        InstrumentationRegistry.getInstrumentation().context.assets.open("clip.mp4").use { input -> file.outputStream().use(input::copyTo) }
    }

    /** A file with a media name and nothing playable inside, for tests that are about the library only. */
    fun stub(path: String): File = File(media, path).also { file ->
        file.parentFile?.mkdirs()
        file.writeBytes(ByteArray(16))
    }

    fun movie(title: String): MediaId = environment.library.movies().single { it.item.title == title }.item.id

    fun copyOn(source: MediaSource, item: MediaId): MediaVersion =
        environment.library.versions(item).single { it.version.location.sourceId == source.descriptor.id }.version

    fun close() {
        directory.deleteRecursively()
    }
}

/** Waits for the engine to get somewhere; real decoders on an emulator are not quick. */
internal fun Player.await(what: String, timeoutMs: Long = 30_000, condition: (PlayerState) -> Boolean): PlayerState = runBlocking {
    try {
        withTimeout(timeoutMs) { state.first(condition) }
    } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
        throw AssertionError("Timed out waiting for $what. Paused by: ${(this@await as? dev.reflux.android.playback.Media3Player)?.pausedBy}. Player: ${state.value}", e)
    }
}

/**
 * The system's Back. From Android 17 an accessibility action's Back no longer reaches the application in front while instrumentation is
 * attached (Nothing Phone (2a), 2026-12-20: [android.app.UiAutomation.performGlobalAction] and `cmd accessibility` alike), where a Back
 * key and an edge swipe do; there the key is sent.
 */
internal fun android.app.UiAutomation.systemBack() {
    if (android.os.Build.VERSION.SDK_INT < 37) {
        performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
        return
    }
    android.os.ParcelFileDescriptor.AutoCloseInputStream(executeShellCommand("input keyevent 4")).use { it.readBytes() }
}

/**
 * Lets go of the accessibility tree kept on this side, so that the next read is of the screen as it is. Before Android 14, which has a
 * call for it, setting the service's own description again does the same. Without it a walk on Android 11 went on reading focus on the
 * navigation while focus was seen on the cards (Fire TV, 2026-12-20).
 */
internal fun android.app.UiAutomation.forgetTree() {
    if (android.os.Build.VERSION.SDK_INT >= 34) clearCache() else serviceInfo?.let { serviceInfo = it }
}
