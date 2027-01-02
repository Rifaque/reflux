package dev.reflux.desktop

import dev.reflux.core.update.ReleaseFile
import dev.reflux.ui.state.UpdateProblem
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import java.nio.file.StandardOpenOption.APPEND
import java.nio.file.StandardOpenOption.CREATE
import java.security.DigestInputStream
import java.security.MessageDigest
import java.time.Duration
import java.util.HexFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The downloaded update, in a folder of its own beside the library (docs/release/UPDATES.md): `<name>.part` while it comes, and `<name>`
 * once all of it is here with the size and the SHA-256 that the signed release information gives. Only HTTPS is asked, redirects included, and
 * the address is asked for afresh each time, so a link that has expired meanwhile does not matter. What is here of a file is gone on with.
 */
internal class UpdateDownloads(
    private val folder: Path,
    private val client: HttpClient = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(15)).build(),
    private val freeBytes: (Path) -> Long = { Files.getFileStore(it).usableSpace },
    /** Where an address really leads: itself, except in a build made to try updates ([UpdateTrial]). */
    private val route: (String) -> URI = { httpsOnly(it) },
    private val waits: List<Long> = listOf(2_000, 5_000, 15_000),
    private val stallMs: Long = 45_000,
    private val record: (String) -> Unit = {},
) {
    fun whole(file: ReleaseFile): Path = folder.resolve(safe(file.name))
    private fun part(file: ReleaseFile): Path = folder.resolve(safe(file.name) + ".part")

    fun begun(file: ReleaseFile): Long = runCatching { Files.size(part(file)) }.getOrDefault(0L).coerceAtMost(file.size)

    /** Read again each time: what was checked when it came may have been changed since. */
    fun ready(file: ReleaseFile): Boolean = runCatching { Files.size(whole(file)) == file.size && sha256(whole(file)) == file.sha256.lowercase() }.getOrDefault(false)

    suspend fun fetch(file: ReleaseFile, onProgress: (Long) -> Unit, onVerifying: () -> Unit) = withContext(Dispatchers.IO) {
        try {
            Files.createDirectories(folder)
        } catch (e: IOException) {
            throw UpdateProblem("Reflux can't write to its own folder, so the update can't be downloaded.", cause = e)
        }
        val part = part(file)
        if (!ready(file)) {
            val missing = file.size - begun(file)
            val free = freeBytes(folder)
            if (free < missing + SPARE) throw UpdateProblem("There is not enough space for the update: ${megabytes(missing + SPARE)} MB is needed, ${megabytes(free)} MB is free.")
            var tries = 0
            while (begun(file) < file.size) {
                val before = begun(file)
                val problem = try { take(file, part, onProgress); null } catch (e: IOException) { e }
                if (begun(file) >= file.size) break
                // A connection that breaks is begun again, and one that still gets further is not given up.
                if (begun(file) > before) tries = 0
                val wait = waits.getOrNull(tries++) ?: throw stopped(problem)
                record("The update's download broke off at ${begun(file)} of ${file.size} bytes (${problem?.javaClass?.simpleName}); trying again")
                delay(wait)
            }
            onVerifying()
            if (Files.size(part) != file.size || sha256(part) != file.sha256.lowercase()) {
                Files.deleteIfExists(part)
                record("The downloaded update is not the published file; it was deleted")
                throw UpdateProblem("What arrived is not the file Reflux published, so it was deleted. Nothing was installed.", verification = true)
            }
            Files.move(part, whole(file), REPLACE_EXISTING)
        }
        record("The update's file is here and checked: ${file.name}")
        Unit
    }

    private fun stopped(problem: IOException?): UpdateProblem = when (problem) {
        is Refused -> UpdateProblem("The website answered with status ${problem.status}. Try again later.", cause = problem)
        else -> UpdateProblem("The download stopped: the connection was lost. What is here is kept; try again.", cause = problem)
    }

    private class Refused(val status: Int) : IOException("status $status")

    /** One request, from where the file is to its end or to where the connection breaks. */
    private suspend fun take(file: ReleaseFile, part: Path, onProgress: (Long) -> Unit) {
        val from = begun(file)
        val request = HttpRequest.newBuilder(route(file.url)).timeout(Duration.ofSeconds(30)).header("User-Agent", "Reflux-update").apply { if (from > 0) header("Range", "bytes=$from-") }.GET().build()
        val answer = runInterruptible { client.send(request, HttpResponse.BodyHandlers.ofInputStream()) }
        answer.body().use { body ->
            when (answer.statusCode()) {
                206 -> if (from == 0L || answer.headers().firstValue("Content-Range").orElse("").startsWith("bytes $from-")) Unit else { Files.deleteIfExists(part); throw IOException("another part") }
                200 -> Files.deleteIfExists(part)
                416 -> { Files.deleteIfExists(part); throw IOException("no such part") }
                else -> throw Refused(answer.statusCode())
            }
            write(body, part, file.size, onProgress)
        }
    }

    private suspend fun write(body: InputStream, part: Path, size: Long, onProgress: (Long) -> Unit) {
        val buffer = ByteArray(256 * 1024)
        var at = runCatching { Files.size(part) }.getOrDefault(0L)
        onProgress(at)
        Files.newOutputStream(part, CREATE, APPEND).use { out ->
            while (true) {
                val count = withTimeoutOrNull(stallMs) { runInterruptible { body.read(buffer) } } ?: throw IOException("nothing came for ${stallMs / 1000} s")
                if (count < 0) return
                // More than was published is not the published file: no more of it is taken than shows that.
                if (at + count > size) { out.write(buffer, 0, (size - at).toInt()); out.write(0); return }
                out.write(buffer, 0, count)
                at += count
                onProgress(at)
            }
        }
    }

    /** Everything here but [keep] and what is here of it. */
    fun discard(keep: ReleaseFile?) {
        val stays = keep?.let { setOf(whole(it), part(it)) }.orEmpty()
        runCatching { Files.newDirectoryStream(folder).use { all -> all.filter { it !in stays && Files.isRegularFile(it) && OURS.matches(it.fileName.toString()) }.forEach(Files::deleteIfExists) } }
    }

    companion object {
        const val SPARE = 50L * 1_048_576
        private val OURS = Regex("""reflux-.*\.(exe|zip|tar\.gz|AppImage)(\.part)?""")
        private fun megabytes(bytes: Long) = (bytes + 1_048_575) / 1_048_576

        /** The release information is refused with a path in a name; this is the last door all the same. */
        private fun safe(name: String): String = name.also { require(OURS.matches(it) && '/' !in it && '\\' !in it && ".." !in it) { "not a file of a release" } }

        fun httpsOnly(url: String): URI = URI(url).also { if (it.scheme != "https") throw UpdateProblem("The update has no secure address.") }

        fun sha256(file: Path): String {
            val digest = MessageDigest.getInstance("SHA-256")
            DigestInputStream(Files.newInputStream(file), digest).use { it.copyTo(OutputStream.nullOutputStream(), 1 shl 20) }
            return HexFormat.of().formatHex(digest.digest())
        }
    }
}
