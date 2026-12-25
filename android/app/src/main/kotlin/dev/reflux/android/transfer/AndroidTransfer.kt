package dev.reflux.android.transfer

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.system.Os
import dev.reflux.android.engine.AndroidEnvironment
import dev.reflux.library.transfer.ExportDestination
import dev.reflux.library.transfer.ExportException
import dev.reflux.library.transfer.ExportFailure
import dev.reflux.library.transfer.ExportItem
import dev.reflux.library.transfer.ExportNames
import dev.reflux.library.transfer.ExportWriter
import dev.reflux.library.transfer.Exporter
import dev.reflux.ui.state.TransferPlatform
import java.io.FileNotFoundException
import java.io.FileOutputStream

/**
 * Copies taken elsewhere on Android: a folder chosen in the system's picker, whose leave covers that folder alone, and the share
 * sheet. Offered only where the device has them: Fire OS and most televisions have no picker that answers.
 */
class AndroidTransfer(private val environment: AndroidEnvironment, private val television: Boolean) : TransferPlatform {
    private val context: Context get() = environment.context

    /** The system's folder picker, opened for writing. Set by the activity. */
    var pickDestination: (suspend () -> Uri?)? = null

    /** Opens the share sheet. Set by the activity. */
    var send: ((Intent) -> Boolean)? = null

    override val exporter: Exporter get() = environment.exporter

    override val offersExport: Boolean by lazy {
        val picker = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).resolveActivity(context.packageManager)
        // A television's stand-in for the picker only says that there is none.
        picker != null && !(television && picker.className.contains("Stub"))
    }

    override val offersShare: Boolean get() = !television

    override suspend fun chooseDestination(): ExportDestination? {
        val tree = pickDestination?.invoke() ?: return null
        keep(tree)
        return TreeExports(context, tree)
    }

    /**
     * The leave the picker gave ends with the activity, and an export goes on without one: it is held until another folder is chosen.
     * Only what was held for an export is given back; a folder that is also a source keeps its own.
     */
    private fun keep(tree: Uri) {
        val resolver = context.contentResolver
        val both = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        val sources = environment.library.sources().map { it.config }
        for (held in resolver.persistedUriPermissions) if (held.isWritePermission && held.uri != tree) runCatching {
            val source = sources.any { held.uri.toString() in it }
            resolver.releasePersistableUriPermission(held.uri, if (source) Intent.FLAG_GRANT_WRITE_URI_PERMISSION else both)
        }
        runCatching { resolver.takePersistableUriPermission(tree, both) }.onFailure { environment.report("The leave to write to a chosen folder could not be kept", it) }
    }

    override suspend fun share(items: List<ExportItem>): Boolean {
        val uris = items.map { CopyProvider.uriFor(context.packageName, it) }
        val first = uris.firstOrNull() ?: return false
        val types = items.map { CopyTypes.of(it.name) }.distinct()
        val intent = Intent(if (uris.size == 1) Intent.ACTION_SEND else Intent.ACTION_SEND_MULTIPLE).setType(types.singleOrNull() ?: "video/*")
        if (uris.size == 1) intent.putExtra(Intent.EXTRA_STREAM, first) else intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        // The leave to read is given through the clip: it covers every one of them, and the sheet's preview.
        intent.clipData = ClipData.newRawUri(null, first).apply { uris.drop(1).forEach { addItem(ClipData.Item(it)) } }
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        return send?.invoke(Intent.createChooser(intent, null).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)) == true
    }
}

/** A folder chosen in the system's picker: on the device, a card or stick, or an application that offers storage. */
class TreeExports(private val context: Context, private val tree: Uri) : ExportDestination {
    private val resolver = context.contentResolver
    private val root: Uri = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
    private val children: Uri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))

    override val label: String by lazy {
        runCatching {
            resolver.query(root, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null }
        }.getOrNull() ?: "the folder you chose"
    }

    override fun names(): Set<String> = resolver.query(children, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { rows ->
        buildSet { while (rows.moveToNext()) rows.getString(0)?.let(::add) }
    }.orEmpty()

    /** Asked of the folder itself, which a storage application may not answer; then nothing is known, and nothing is claimed. */
    override fun freeBytes(): Long? = runCatching {
        resolver.openFileDescriptor(root, "r")?.use { Os.fstatvfs(it.fileDescriptor).let { room -> room.f_bavail * room.f_frsize } }
    }.getOrNull()

    override fun create(item: ExportItem): ExportWriter {
        // Not a video until it is whole: a gallery does not show it, and its name says what it is.
        val part = try {
            DocumentsContract.createDocument(resolver, root, "application/octet-stream", ".${ExportNames.split(item.name).first.take(40)}.part-reflux")
        } catch (e: FileNotFoundException) {
            throw ExportException(ExportFailure.DESTINATION_GONE, e)
        } ?: throw ExportException(ExportFailure.COULD_NOT_WRITE)
        return Writer(part)
    }

    private inner class Writer(private val part: Uri) : ExportWriter {
        private val file = resolver.openFileDescriptor(part, "w") ?: throw ExportException(ExportFailure.COULD_NOT_WRITE)
        private val stream = FileOutputStream(file.fileDescriptor)

        override fun write(buffer: ByteArray, count: Int) = stream.write(buffer, 0, count)

        override fun finish(name: String): String {
            // Not every storage application can: a file it sent on already is as safe as it makes it.
            runCatching { file.fileDescriptor.sync() }
            stream.close()
            file.close()
            // The storage gives another name where this one was taken meanwhile; the one it has is what is told.
            val named = DocumentsContract.renameDocument(resolver, part, name) ?: part
            return resolver.query(named, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null } ?: name
        }

        override fun discard() {
            runCatching { stream.close() }
            runCatching { file.close() }
            runCatching { DocumentsContract.deleteDocument(resolver, part) }
        }
    }
}
