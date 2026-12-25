package dev.reflux.android.transfer

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import dev.reflux.android.RefluxApplication
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.transfer.ExportItem
import dev.reflux.library.visibleDownloads
import java.io.File
import java.io.FileNotFoundException

/**
 * Lends a finished copy to the application the viewer shared it with (DOWN-10). It is not exported: only an address Reflux itself
 * handed out, with leave to read it, opens anything, and that leave ends with the receiving task. A copy is named by its id and
 * looked up among the open profile's, never by a path, so no address leads to another file. Nothing can be written through it.
 */
class CopyProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        if (mode != "r") throw SecurityException("A copy is read-only")
        return ParcelFileDescriptor.open(file(uri) ?: throw FileNotFoundException("No such copy"), ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun getType(uri: Uri): String = CopyTypes.of(uri.lastPathSegment.orEmpty())

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? {
        val file = file(uri) ?: return null
        val columns = (projection ?: arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)).filter { it == OpenableColumns.DISPLAY_NAME || it == OpenableColumns.SIZE }
        return MatrixCursor(columns.toTypedArray(), 1).apply {
            addRow(columns.map { if (it == OpenableColumns.SIZE) file.length() else uri.lastPathSegment })
        }
    }

    private fun file(uri: Uri): File? {
        val id = uri.pathSegments.takeIf { it.size == 2 }?.first() ?: return null
        val environment = (context?.applicationContext as? RefluxApplication)?.environment ?: return null
        val copy = environment.library.visibleDownloads().firstOrNull { it.id == id && it.state == DownloadState.COMPLETED } ?: return null
        return environment.exports.file(copy.path).takeIf { it.isFile }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = throw SecurityException("A copy is read-only")
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = throw SecurityException("A copy is read-only")
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = throw SecurityException("A copy is read-only")

    companion object {
        /** The copy's address: its id, then the name the receiving application shows. */
        fun uriFor(packageName: String, item: ExportItem): Uri =
            Uri.Builder().scheme("content").authority("$packageName.copies").appendPath(item.id).appendPath(item.name).build()
    }
}

/** What kind of file a name says it is. Android's own list lacks some, and an unknown one would become a ".bin". */
internal object CopyTypes {
    private val known = mapOf(
        "mkv" to "video/x-matroska", "mp4" to "video/mp4", "m4v" to "video/mp4", "webm" to "video/webm", "avi" to "video/x-msvideo",
        "mov" to "video/quicktime", "ts" to "video/mp2t", "m2ts" to "video/mp2t", "mpg" to "video/mpeg", "mpeg" to "video/mpeg", "wmv" to "video/x-ms-wmv",
    )

    fun of(name: String): String = known[name.substringAfterLast('.', "").lowercase()] ?: "video/*"
}
