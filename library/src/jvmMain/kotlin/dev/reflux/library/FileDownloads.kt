package dev.reflux.library

import dev.reflux.core.net.Redirects
import dev.reflux.core.offline.DownloadFailure
import dev.reflux.core.offline.StorageSnapshot
import dev.reflux.core.source.PlaybackTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

/**
 * Downloads kept in a directory that belongs to Reflux alone (the application's private storage on
 * Android, its data directory on a desktop), and, on a desktop, in a folder of Reflux's own on another drive that the viewer chose
 * ([prepareFolder], [DownloadPaths]). Nothing outside those is ever touched, and a path that would leave one is refused.
 */
/** Copies kept under [directory]. [room] says how much room there is; by default the disk's own, which tests replace. */
class FileDownloadStore(directory: File, private val room: ((File) -> StorageSnapshot)? = null, private val folders: Boolean = false) : DownloadStore {
    private val root: File = directory.absoluteFile

    /** The place a path is kept in, and its name there. */
    private fun place(path: String): Pair<File, String> = DownloadPaths.folderOf(path)?.let { File(it).absoluteFile to DownloadPaths.nameOf(path) } ?: (root to path)

    private fun file(path: String): File {
        val (base, name) = place(path)
        val resolved = File(base, name).canonicalFile
        require(resolved.path.startsWith(base.canonicalPath + File.separator)) { "path leaves the downloads directory: $path" }
        return resolved
    }

    override fun available(): Boolean = (root.isDirectory || root.mkdirs()) && root.canWrite()

    override val offersFolders: Boolean get() = folders

    /**
     * A chosen folder is there when it is a folder with Reflux's mark in it. An unplugged drive leaves neither, and the mark keeps a
     * mount point that came back empty (or as another drive) from being taken for the folder: nothing is made in its place.
     */
    override fun reachable(path: String): Boolean {
        val folder = DownloadPaths.folderOf(path) ?: return available()
        val directory = File(folder)
        return try {
            directory.isDirectory && File(directory, MARK).isFile && directory.canWrite()
        } catch (_: SecurityException) {
            false
        }
    }

    override fun uri(path: String): String = file(path).toURI().toString().replace("file:/", "file:///").replace("file:////", "file:///")

    override fun length(path: String): Long? = if (!reachable(path)) null else file(path).takeIf { it.isFile }?.length()

    override fun open(path: String, offset: Long): DownloadSink {
        if (!reachable(path)) throw IOException("the folder for this copy is not there")
        val target = file(path)
        target.parentFile?.mkdirs()
        val access = RandomAccessFile(target, "rw")
        access.setLength(offset.coerceAtMost(access.length()))
        access.seek(access.length())
        return object : DownloadSink {
            override fun write(bytes: ByteArray, length: Int) = access.write(bytes, 0, length)
            override fun close() = access.close()
        }
    }

    override fun move(from: String, to: String) {
        val target = file(to)
        target.delete()
        if (!file(from).renameTo(target)) throw IOException("could not finish the download at $to")
    }

    override fun delete(path: String) {
        // A copy on a drive that is not connected is not touched: it is away, not gone.
        if (!reachable(path)) return
        file(path).delete()
    }

    override fun storage(): StorageSnapshot {
        root.mkdirs()
        room?.let { return it(root) }
        return StorageSnapshot(freeBytes = root.usableSpace, totalBytes = root.totalSpace.takeIf { it > 0 })
    }

    override fun storage(path: String): StorageSnapshot {
        val folder = DownloadPaths.folderOf(path) ?: return storage()
        if (!reachable(path)) return StorageSnapshot(freeBytes = 0, totalBytes = null)
        val directory = File(folder)
        return StorageSnapshot(freeBytes = directory.usableSpace, totalBytes = directory.totalSpace.takeIf { it > 0 })
    }

    override fun prepareFolder(parent: String): FolderCheck {
        if (!folders) return FolderCheck.Unsupported
        val chosen = File(parent).absoluteFile
        if (!chosen.isDirectory) return FolderCheck.Refused("That folder isn't there. Connect the drive, or choose another folder.")
        if (!chosen.canWrite()) return FolderCheck.Refused("Reflux can't write to that folder. Choose one you can save files in.")
        // Choosing the folder Reflux made before keeps it; any other folder gets one of Reflux's own inside it, so that nothing of the viewer's is ever in the way.
        val own = if (chosen.name == OWN_FOLDER && File(chosen, MARK).isFile) chosen else File(chosen, OWN_FOLDER)
        return try {
            if (!own.isDirectory && !own.mkdirs()) return FolderCheck.Refused("Reflux couldn't make its folder in there. Choose another folder.")
            val mark = File(own, MARK)
            if (!mark.isFile) mark.writeText("Reflux keeps downloaded copies in this folder. Remove the copies from Reflux, not from here.\n")
            val probe = File(own, "$MARK-check").also { it.writeText("ok") }
            val wrote = probe.isFile && probe.delete()
            if (!wrote) return FolderCheck.Refused("Reflux can't write to that folder. Choose one you can save files in.")
            FolderCheck.Usable(own.canonicalPath, StorageSnapshot(freeBytes = own.usableSpace, totalBytes = own.totalSpace.takeIf { it > 0 }))
        } catch (_: IOException) {
            FolderCheck.Refused("Reflux can't write to that folder. Choose one you can save files in.")
        } catch (_: SecurityException) {
            FolderCheck.Refused("Reflux isn't allowed to use that folder. Choose another one.")
        }
    }

    override fun transfer(from: String, to: String, cancelled: () -> Boolean): Boolean {
        if (!reachable(from)) throw IOException("the copy's folder is not there")
        if (!reachable(to)) throw IOException("the folder for the copy is not there")
        val source = file(from)
        val target = file(to)
        if (!source.isFile) throw FileNotFoundException(source.path)
        val part = File(target.path + ".part")
        try {
            source.inputStream().use { input ->
                part.outputStream().use { output ->
                    val buffer = ByteArray(COPY_BUFFER_BYTES)
                    while (true) {
                        if (cancelled()) return false
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                    }
                }
            }
            if (part.length() != source.length()) throw IOException("only ${part.length()} of ${source.length()} bytes arrived")
            target.delete()
            if (!part.renameTo(target)) throw IOException("could not finish the copy at $to")
            return true
        } finally {
            // Stopped, or failed: what was written is not a copy and is not left behind. The copy it was made from is untouched.
            if (part.exists()) part.delete()
        }
    }

    private companion object {
        /** In every folder Reflux keeps copies in: what makes it Reflux's, and what an unplugged drive does not have. */
        const val MARK = ".reflux-downloads"
        const val OWN_FOLDER = "Reflux Downloads"
        const val COPY_BUFFER_BYTES = 1024 * 1024
    }
}

/**
 * Fetches files over HTTP, continuing part-way with a range request where the server allows it, and
 * straight from a `file:` address for sources that are files already (tests, mounted shares).
 */
class HttpDownloadTransport(private val userAgent: String) : DownloadTransport {
    override suspend fun fetch(target: PlaybackTarget, offset: Long, receiver: DownloadReceiver) = withContext(Dispatchers.IO) {
        if (target.uri.startsWith("file:")) return@withContext fromFile(File(URI(target.uri)), offset, receiver)
        // Redirects are followed here, so that a server's sign-in stays with that server (B-326).
        var address = target.uri
        var headers = target.headers
        var connection = open(address, headers, offset)
        try {
            var status = status(connection)
            var hops = 0
            while (true) {
                val (to, carried) = Redirects.next(status, address, connection.getHeaderField("Location"), headers) ?: break
                if (++hops > Redirects.MOST) throw DownloadException(DownloadFailure.SOURCE_UNAVAILABLE, "too many redirects")
                connection.disconnect()
                address = to
                headers = carried
                connection = open(address, headers, offset)
                status = status(connection)
            }
            when (status) {
                HttpURLConnection.HTTP_PARTIAL -> receiver.started(offset, totalOf(connection.getHeaderField("Content-Range")) ?: connection.contentLengthLong.takeIf { it >= 0 }?.plus(offset))
                HttpURLConnection.HTTP_OK -> receiver.started(0, connection.contentLengthLong.takeIf { it >= 0 })
                // Asked to continue past the end: the part that is there is the whole file.
                REQUESTED_RANGE_NOT_SATISFIABLE -> return@withContext receiver.started(offset, offset)
                HttpURLConnection.HTTP_NOT_FOUND, HttpURLConnection.HTTP_GONE -> throw DownloadException(DownloadFailure.MEDIA_GONE, "HTTP $status")
                HttpURLConnection.HTTP_UNAUTHORIZED, HttpURLConnection.HTTP_FORBIDDEN -> throw DownloadException(DownloadFailure.NOT_ALLOWED, "HTTP $status")
                else -> throw DownloadException(DownloadFailure.SOURCE_UNAVAILABLE, "HTTP $status")
            }
            try {
                connection.inputStream.use { pump(it, receiver) }
            } catch (e: IOException) {
                throw DownloadException(DownloadFailure.INTERRUPTED, "the connection broke", e)
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun open(address: String, headers: Map<String, String>, offset: Long): HttpURLConnection {
        val connection = try {
            URL(address).openConnection() as HttpURLConnection
        } catch (e: Exception) {
            throw DownloadException(DownloadFailure.NOT_ALLOWED, "not something that can be fetched", e)
        }
        connection.connectTimeout = CONNECT_TIMEOUT_MS
        connection.readTimeout = READ_TIMEOUT_MS
        connection.instanceFollowRedirects = false
        connection.setRequestProperty("User-Agent", userAgent)
        // A copy has to be the file itself, not a compressed transfer of it whose length means something else.
        connection.setRequestProperty("Accept-Encoding", "identity")
        headers.forEach { (name, value) -> connection.setRequestProperty(name, value) }
        if (offset > 0) connection.setRequestProperty("Range", "bytes=$offset-")
        return connection
    }

    private fun status(connection: HttpURLConnection): Int = try {
        connection.responseCode
    } catch (e: IOException) {
        throw DownloadException(DownloadFailure.SOURCE_UNAVAILABLE, "the source did not answer", e)
    }

    private suspend fun fromFile(file: File, offset: Long, receiver: DownloadReceiver) {
        val length = try {
            if (!file.isFile) throw FileNotFoundException(file.path)
            file.length()
        } catch (e: IOException) {
            throw DownloadException(DownloadFailure.MEDIA_GONE, "the file is not there", e)
        }
        val from = offset.coerceAtMost(length)
        receiver.started(from, length)
        try {
            file.inputStream().use { input ->
                input.skip(from)
                pump(input, receiver)
            }
        } catch (e: IOException) {
            throw DownloadException(DownloadFailure.INTERRUPTED, "reading the file failed", e)
        }
    }

    private suspend fun pump(input: InputStream, receiver: DownloadReceiver) {
        val buffer = ByteArray(BUFFER_BYTES)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) return
            if (read > 0) receiver.bytes(buffer, read)
        }
    }

    /** The whole size from "bytes 100-199/200". */
    private fun totalOf(contentRange: String?): Long? = contentRange?.substringAfterLast('/', "")?.toLongOrNull()

    private companion object {
        const val CONNECT_TIMEOUT_MS = 10_000
        const val READ_TIMEOUT_MS = 30_000
        const val BUFFER_BYTES = 64 * 1024
        const val REQUESTED_RANGE_NOT_SATISFIABLE = 416
    }
}
