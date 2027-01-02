package dev.reflux.ui.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.reflux.core.update.ReleaseFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * What puts a newer version in place of this one (UPD-03, UPD-04): given by a shell whose kind of installation can do it, and absent
 * everywhere else, where the notice only links. It downloads what the signed release information names and nothing else, hands
 * out only a file with the size and SHA-256 written there, and replaces nothing while Reflux runs.
 */
interface UpdateInstaller {
    /** Why this installation can't be updated from here (a folder that can't be written to), in a sentence; null where it can. Asked before a download. */
    suspend fun problem(): String?

    /** How much of [file] is here from a download that was interrupted. */
    suspend fun begun(file: ReleaseFile): Long

    /** Whether all of [file] is here, checked again now. */
    suspend fun ready(file: ReleaseFile): Boolean

    /** Downloads the rest of [file] and checks it. What was downloaded stays when this is cancelled or the connection goes. Throws [UpdateProblem]. */
    suspend fun fetch(file: ReleaseFile, onProgress: (Long) -> Unit, onVerifying: () -> Unit)

    /** Starts what replaces this Reflux once it has closed, and opens the new one. Throws [UpdateProblem] where it could not be started. */
    suspend fun handOver(file: ReleaseFile, version: String)

    /** At a start: what became of the last [handOver]. Clears away what is no longer needed; null where there was none, or it worked. */
    suspend fun outcome(running: String): String?

    /** Nothing downloaded is wanted any more, but for [keep]. */
    suspend fun discard(keep: ReleaseFile?)
}

/** Why an update did not go on, in a sentence for the person. [verification]: the file arrived and is not the published one. */
class UpdateProblem(message: String, val verification: Boolean = false, cause: Throwable? = null) : Exception(message, cause)

/** How far the update to the version on offer has come. Nothing here says it is installed: only the new version running does. */
sealed interface UpdateWork {
    /** Not begun, or put off; [begun] bytes are here from before. */
    data class Waiting(val begun: Long = 0) : UpdateWork

    data class Downloading(val done: Long, val total: Long) : UpdateWork

    data object Verifying : UpdateWork

    data class DownloadFailed(val reason: String) : UpdateWork

    /** The file was thrown away: it is not the published one. */
    data class VerificationFailed(val reason: String) : UpdateWork

    /** Here and checked. Nothing happens until the person says so. */
    data object Ready : UpdateWork

    /** Said so: Reflux is closing for it. */
    data object Installing : UpdateWork

    /** It was not installed; the Reflux that runs is the one that was there. */
    data class InstallFailed(val reason: String) : UpdateWork
}

/** Carries the version on offer from Download to the hand-over. One file at a time; every step that changes anything is the person's press. */
class UpdateProgress(private val installer: UpdateInstaller, private val scope: CoroutineScope, private val close: () -> Unit) {
    var work by mutableStateOf<UpdateWork>(UpdateWork.Waiting())
        private set

    private var file: ReleaseFile? = null
    private var version = ""
    private var job: Job? = null

    /** What is on offer now; null where there is nothing. A newer version takes the place of one that is only waiting, or ready. */
    internal suspend fun offered(offer: ReleaseFile?, text: String) {
        if (offer == file || work is UpdateWork.Installing) return
        // One that is being downloaded is no longer the newest: what is here of it is of no use.
        job?.cancel()
        job?.join()
        file = offer
        version = text
        installer.discard(keep = offer)
        work = when {
            offer == null -> UpdateWork.Waiting()
            installer.ready(offer) -> UpdateWork.Ready
            else -> UpdateWork.Waiting(installer.begun(offer))
        }
        lastFailure?.let { if (offer != null) work = UpdateWork.InstallFailed(it) }
        lastFailure = null
    }

    /** Why the last hand-over left this version running, told once the same version is on offer again. */
    private var lastFailure: String? = null

    internal suspend fun started(running: String) {
        lastFailure = installer.outcome(running)
    }

    /** Download, go on with a download, or try again. */
    fun download() {
        val file = file ?: return
        if (job?.isActive == true || work is UpdateWork.Ready || work is UpdateWork.Installing) return
        work = UpdateWork.Downloading(0, file.size)
        job = scope.launch {
            work = try {
                installer.problem()?.let { throw UpdateProblem(it) }
                work = UpdateWork.Downloading(installer.begun(file), file.size)
                installer.fetch(file, onProgress = { done -> scope.launch { if (work is UpdateWork.Downloading) work = UpdateWork.Downloading(done, file.size) } }) {
                    scope.launch { if (work is UpdateWork.Downloading) work = UpdateWork.Verifying }
                }
                UpdateWork.Ready
            } catch (e: CancellationException) {
                throw e
            } catch (e: UpdateProblem) {
                if (e.verification) UpdateWork.VerificationFailed(e.message!!) else UpdateWork.DownloadFailed(e.message!!)
            } catch (ignored: Exception) {
                // Its words can name a path or an address; the log has the kind of it from the installer.
                UpdateWork.DownloadFailed("The download stopped. What is here is kept; try again.")
            }
        }
    }

    /** Stops the download; what is here is kept for the next [download]. */
    fun stop() {
        val file = file ?: return
        val running = job?.takeIf { it.isActive } ?: return
        scope.launch {
            running.cancel()
            running.join()
            if (this@UpdateProgress.file == file) work = UpdateWork.Waiting(installer.begun(file))
        }
    }

    /** "Update now": what replaces Reflux is started, and Reflux closes as it does when its window is closed. */
    fun install() {
        val file = file ?: return
        if (work != UpdateWork.Ready && work !is UpdateWork.InstallFailed) return
        work = UpdateWork.Installing
        job = scope.launch {
            try {
                if (!installer.ready(file)) {
                    work = UpdateWork.Waiting(installer.begun(file))
                    return@launch
                }
                installer.handOver(file, version)
                close()
            } catch (e: CancellationException) {
                throw e
            } catch (e: UpdateProblem) {
                work = UpdateWork.InstallFailed(e.message!!)
            }
        }
    }

    /** What the one button does now ([UpdateWork.button]). */
    fun press() = when (work) {
        is UpdateWork.Waiting, is UpdateWork.DownloadFailed, is UpdateWork.VerificationFailed -> download()
        is UpdateWork.Downloading -> stop()
        UpdateWork.Ready, is UpdateWork.InstallFailed -> install()
        UpdateWork.Verifying, UpdateWork.Installing -> Unit
    }
}

internal val UpdateWork.button: String
    get() = when (this) {
        is UpdateWork.Waiting -> if (begun > 0) "Resume download" else "Download"
        is UpdateWork.Downloading -> "Pause"
        UpdateWork.Verifying -> "Checking"
        is UpdateWork.DownloadFailed, is UpdateWork.VerificationFailed, is UpdateWork.InstallFailed -> "Try again"
        UpdateWork.Ready -> "Update now"
        UpdateWork.Installing -> "Updating"
    }

internal val UpdateWork.failed: Boolean
    get() = this is UpdateWork.DownloadFailed || this is UpdateWork.VerificationFailed || this is UpdateWork.InstallFailed

/** Where it stands, in a sentence; null where the button says all there is. */
internal fun UpdateWork.sentence(version: String): String? = when (this) {
    is UpdateWork.Waiting -> if (begun > 0) "${Formatting.size(begun)} of it is here." else null
    is UpdateWork.Downloading -> "Downloading: ${Formatting.size(done)} of ${Formatting.size(total)}"
    UpdateWork.Verifying -> "Checking that it is the published file."
    is UpdateWork.DownloadFailed -> reason
    is UpdateWork.VerificationFailed -> reason
    UpdateWork.Ready -> "Downloaded and checked. Update now closes Reflux, puts $version in place and opens it again. Your library stays as it is."
    UpdateWork.Installing -> "Getting ready. Reflux closes in a moment and opens again by itself."
    is UpdateWork.InstallFailed -> reason
}
