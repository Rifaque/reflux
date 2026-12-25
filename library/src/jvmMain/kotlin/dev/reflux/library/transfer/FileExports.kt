package dev.reflux.library.transfer

import dev.reflux.library.DownloadStore
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.URI
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files

/** The copies Reflux keeps, read where [store] keeps them. */
class StoredCopies(private val store: DownloadStore) : ExportSource {
    fun file(path: String): File = File(URI(store.uri(path)))

    override fun length(item: ExportItem): Long? = store.length(item.path)

    override fun open(item: ExportItem): ExportReader {
        if (store.length(item.path) == null) throw ExportException(ExportFailure.SOURCE_MISSING)
        return StreamReader(file(item.path).inputStream())
    }
}

class StreamReader(private val stream: InputStream) : ExportReader {
    override fun read(buffer: ByteArray): Int = stream.read(buffer)
    override fun close() = stream.close()
}

/** A folder of the computer's. A file is written as ".name.part-reflux" beside where it will be, and renamed once it is on the disk. */
class FolderExports(private val folder: File) : ExportDestination {
    override val label: String get() = folder.path

    override fun names(): Set<String> = folder.list()?.toSet().orEmpty()

    override fun freeBytes(): Long? = if (folder.isDirectory) folder.usableSpace else null

    /** FAT32 has no larger file than 4 GB less a byte, and says only "write failed" at that point: it is said before. */
    override fun largestFile(): Long? =
        runCatching { Files.getFileStore(folder.toPath()).type().lowercase() }.getOrNull()?.let { if (it in FAT) FAT_MOST else null }

    override fun create(item: ExportItem): ExportWriter {
        if (!folder.isDirectory) throw ExportException(ExportFailure.DESTINATION_GONE)
        val part = File.createTempFile(".${ExportNames.split(item.name).first.take(40)}-", PART, folder)
        return Writer(part)
    }

    private inner class Writer(private val part: File) : ExportWriter {
        private val stream = FileOutputStream(part)

        override fun write(buffer: ByteArray, count: Int) = try {
            stream.write(buffer, 0, count)
        } catch (e: IOException) {
            throw if (folder.isDirectory) e else ExportException(ExportFailure.DESTINATION_GONE, e)
        }

        override fun finish(name: String): String {
            // On the disk before it has its name: a stick pulled out right after does not hold a film that is not whole.
            stream.fd.sync()
            stream.close()
            var free = name
            repeat(TRIES) {
                try {
                    // Never over another file: a name taken since the folder was read gets the next number.
                    Files.move(part.toPath(), File(folder, free).toPath())
                    return free
                } catch (_: FileAlreadyExistsException) {
                    free = ExportNames.free(name, names().mapTo(HashSet()) { it.lowercase() })
                }
            }
            throw ExportException(ExportFailure.COULD_NOT_WRITE)
        }

        override fun discard() {
            runCatching { stream.close() }
            part.delete()
        }
    }

    companion object {
        const val PART = ".part-reflux"
        private const val TRIES = 20
        private const val FAT_MOST = 4L * 1024 * 1024 * 1024 - 1
        private val FAT = setOf("fat32", "fat", "vfat", "msdos")
    }
}
