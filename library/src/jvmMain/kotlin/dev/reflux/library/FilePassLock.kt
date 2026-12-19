package dev.reflux.library

import java.io.File
import java.io.RandomAccessFile
import java.nio.channels.FileChannel
import java.nio.channels.FileLock
import java.nio.channels.OverlappingFileLockException

/**
 * The pass lock of a device, in files beside the library (BG-01, AC-BG-01-4). A worker holds `monitor.lock` for the length of a
 * pass; an application that starts calls [openApplication], which asks the worker to end its pass and waits up to [waitMs]
 * (five seconds) for it. The worker's pass is safe to end at any point, and the library's writes are atomic, so the application
 * never waits on a long reading.
 */
class FilePassLock(private val directory: File) : PassLock {
    private val lockFile = File(directory, "monitor.lock")
    private val yieldFile = File(directory, "monitor.yield")
    private var channel: FileChannel? = null
    private var held: FileLock? = null

    @Synchronized
    override fun tryAcquire(): Boolean {
        if (held != null) return false
        directory.mkdirs()
        val file = RandomAccessFile(lockFile, "rw")
        val lock = try {
            file.channel.tryLock()
        } catch (_: OverlappingFileLockException) {
            null
        }
        if (lock == null) {
            file.close()
            return false
        }
        channel = file.channel
        held = lock
        yieldFile.delete()
        return true
    }

    @Synchronized
    override fun release() {
        runCatching { held?.release() }
        runCatching { channel?.close() }
        held = null
        channel = null
    }

    override fun yieldRequested(): Boolean = yieldFile.exists()

    /** Asks a running pass to end and waits until it has, or [waitMs] has passed. True when no pass holds the library any more. */
    fun openApplication(waitMs: Long = 5_000): Boolean {
        directory.mkdirs()
        val deadline = System.nanoTime() + waitMs * 1_000_000
        yieldFile.writeText(System.currentTimeMillis().toString())
        try {
            while (true) {
                RandomAccessFile(lockFile, "rw").use { file ->
                    val lock = try { file.channel.tryLock() } catch (_: OverlappingFileLockException) { null }
                    if (lock != null) {
                        lock.release()
                        return true
                    }
                }
                if (System.nanoTime() >= deadline) return false
                Thread.sleep(50)
            }
        } finally {
            yieldFile.delete()
        }
    }
}
