package dev.reflux.ui.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.update.CheckOutcome
import dev.reflux.core.update.FeedVerifier
import dev.reflux.core.update.InstallKind
import dev.reflux.core.update.ReleaseChannel
import dev.reflux.core.update.ReleaseVersion
import dev.reflux.core.update.SignatureCheck
import dev.reflux.core.update.Told
import dev.reflux.core.update.TrustedKeys
import dev.reflux.core.update.UpdateChecker
import dev.reflux.core.update.UpdateOffer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * What a shell gives the update check (UPD-02 to UPD-06): how this copy was installed, and, where Reflux itself is the one that
 * tells, the way to the website, the keys to trust, and a way to open a link. A store build has only [install]: its store
 * updates it, and nothing is ever asked of the network.
 */
class UpdateSupport(
    val install: InstallKind,
    val fetcher: HttpFetcher? = null,
    val baseUrl: String = "",
    val keys: TrustedKeys = TrustedKeys(emptyList()),
    val signatures: SignatureCheck? = null,
    /** The changelog's section for this version, plain text, built in, for "What's new" (UPD-10); null where none is. */
    val whatsNew: String? = null,
    /** What can put a newer version in place of this one; null where the person does it, and the download is a link. */
    val installer: UpdateInstaller? = null,
    /** Closes Reflux as closing its window does, once [installer] has been handed the update. */
    val close: () -> Unit = {},
)

/** Where the check is, for Settings and for the quiet line. */
sealed interface UpdateStatus {
    /** Nothing updates this build and nothing is asked: a development build. */
    data object Unavailable : UpdateStatus

    /** A store updates this build (UPD-05, UPD-06). */
    data class Store(val through: String) : UpdateStatus

    /** Reflux would be the one to tell, but this build holds no key to believe the answer with: nothing is ever asked. */
    data object NoKey : UpdateStatus

    /** The viewer turned the checks at start and once a day off. "Check for updates" still asks. */
    data object Off : UpdateStatus

    /** On, and nothing asked yet this session. */
    data object Idle : UpdateStatus

    data object Checking : UpdateStatus

    data object UpToDate : UpdateStatus

    /** A newer version. It stays here until it is installed, or a still newer one takes its place. */
    data class Available(val offer: UpdateOffer) : UpdateStatus

    data class Failed(val reason: String) : UpdateStatus

    data object Offline : UpdateStatus
}

/** What Settings and About say in a build made without the update keys. */
const val NO_KEY_SENTENCE = "This build can't check for updates: it was made without the key that update information is signed with."

/** Where the controller keeps what it remembers for this device: the app's settings table, or a map in a test. */
interface UpdateStore {
    suspend fun get(key: String): String?
    suspend fun set(key: String, value: String?)
}

/**
 * The application's side of updates (UPD-02, UPD-07, UPD-10, UPD-11): a check when Reflux starts and once a day while it runs,
 * unless the viewer turned that off, and "Check for updates"; one notice for a newer version, and its place in Settings until it
 * is installed; then Download and Update now, each only when it is pressed ([UpdateProgress]). What is offered follows the version
 * that is installed: a beta is offered betas, candidates and releases, a release only releases.
 */
class UpdateController(
    private val support: UpdateSupport?,
    private val current: ReleaseVersion?,
    private val store: UpdateStore,
    private val clock: () -> Long,
    private val scope: CoroutineScope,
) {
    private val checker: UpdateChecker? = if (support != null && current != null && support.install.checks && support.keys.keys.isNotEmpty() && support.fetcher != null && support.signatures != null) {
        UpdateChecker(support.fetcher, FeedVerifier(support.keys, support.signatures), support.baseUrl, current, support.install)
    } else null

    /** Whether Reflux looks by itself, at its start and once a day. */
    var enabled by mutableStateOf(checker != null)
        private set
    val channel: ReleaseChannel = current?.let(ReleaseChannel::defaultFor) ?: ReleaseChannel.STABLE
    var lastCheckedMs by mutableStateOf<Long?>(null)
        private set
    var status by mutableStateOf<UpdateStatus>(initial())
        private set

    /** The version Reflux last ran as, when it differs from this one: set once after an upgrade, never on a new installation (AC-UPD-10-1). */
    var upgradedFrom by mutableStateOf<String?>(null)
        private set

    /** What a person is told this device updates through, or null where Reflux itself tells (a store, a package manager). */
    val updatedThrough: String? get() = support?.install?.updatedThrough

    val install: InstallKind? get() = support?.install

    /** This version's "What's new", built in and so readable offline (UPD-10); null where the build has none. */
    val whatsNew: String? get() = support?.whatsNew

    /** Whether the viewer can choose to be told: where Reflux is the one that tells. */
    val canCheck: Boolean get() = checker != null

    /** Download, and Update now; null where this installation is not updated from inside Reflux. */
    val progress: UpdateProgress? = support?.installer?.takeIf { checker != null }?.let { UpdateProgress(it, scope, support.close) }

    private var told by mutableStateOf<Told?>(null)
    private var toldReady by mutableStateOf<String?>(null)
    private var lastGenerated: String? = null
    private var checking = false

    /** A check is under way, whatever [status] still shows. */
    var busy by mutableStateOf(false)
        private set

    /** Why the last check came to nothing, where an update found earlier is still shown. */
    var problem by mutableStateOf<UpdateStatus?>(null)
        private set

    private fun initial(): UpdateStatus = when {
        support == null || support.install == InstallKind.DEVELOPMENT -> UpdateStatus.Unavailable
        support.install.store != null -> UpdateStatus.Store(support.install.store!!)
        support.install.checks && support.keys.keys.isEmpty() -> UpdateStatus.NoKey
        checker == null -> UpdateStatus.Unavailable
        else -> UpdateStatus.Idle
    }

    /** What a notice has to say now, or null: that a version is ready to be installed, once; that one exists, once a week at most. */
    val toTell: String?
        get() {
            val offer = (status as? UpdateStatus.Available)?.offer ?: return null
            val version = offer.release.version.text
            return when (progress?.work) {
                UpdateWork.Ready -> "Reflux $version is ready to install".takeIf { toldReady != version }
                is UpdateWork.Waiting, null -> when {
                    told?.covers(offer, clock()) == true -> null
                    offer.security != null -> "A security update is available: Reflux $version"
                    else -> "Reflux $version is available"
                }
                is UpdateWork.InstallFailed -> "Reflux $version was not installed".takeIf { toldReady != version }
                else -> null
            }
        }

    /** The notice was shown. Settings goes on offering the update. */
    fun told() {
        val version = (status as? UpdateStatus.Available)?.offer?.release?.version?.text ?: return
        if (progress?.work == UpdateWork.Ready || progress?.work is UpdateWork.InstallFailed) toldReady = version
        val now = Told(version, clock())
        told = now
        scope.launch { store.set(TOLD, now.encode()) }
    }

    /** Reads what was kept, decides again from the kept file (no request), checks, and from then on checks when a day has passed. */
    suspend fun start() {
        if (support == null) return // a build nothing updates keeps nothing and asks nothing
        load()
        if (checker == null) return
        if (enabled) check()
        while (true) {
            delay(HOUR_MS)
            if (enabled && due()) check()
        }
    }

    internal suspend fun load() {
        enabled = checker != null && store.get(ENABLED) != "off"
        lastCheckedMs = store.get(LAST_CHECKED)?.toLongOrNull()
        lastGenerated = store.get(GENERATED)
        told = Told.decode(store.get(TOLD))
        noteVersionRun()
        if (checker == null) return
        progress?.started(current!!.text)
        recall()
        if (status == UpdateStatus.Idle && !enabled) status = UpdateStatus.Off
    }

    /** UPD-10: remember which version ran; a different one than last time says it is an upgrade, none says a new installation. */
    private suspend fun noteVersionRun() {
        val now = current?.text ?: return
        val before = store.get(LAST_RUN)
        if (before != null && before != now) upgradedFrom = before
        if (before != now) store.set(LAST_RUN, now)
    }

    /** The "What's new" line was seen: it is not shown again for this upgrade. */
    fun whatsNewSeen() {
        upgradedFrom = null
    }

    private fun due(): Boolean = lastCheckedMs?.let { clock() - it >= DAY_MS } ?: true

    fun turn(on: Boolean) {
        if (checker == null || enabled == on) return
        enabled = on
        scope.launch {
            store.set(ENABLED, if (on) "on" else "off")
            if (on) check() else if (status !is UpdateStatus.Available) status = UpdateStatus.Off
        }
    }

    /** "Check for updates": the person's own press, so also where the checks by themselves are off. */
    fun checkNow() {
        if (checker != null) scope.launch { check() }
    }

    suspend fun check() {
        val checker = checker ?: return
        // One at a time, and none while the person is on the way to install what was found.
        if (checking || progress?.work == UpdateWork.Installing) return
        checking = true
        try {
            val before = status
            if (before !is UpdateStatus.Available) status = UpdateStatus.Checking
            busy = true
            val now = clock()
            var believed: Pair<ByteArray, ByteArray>? = null
            val outcome = checker.check(channel, now, lastGenerated) { feed, signature -> believed = feed to signature }
            if (outcome != CheckOutcome.Offline) {
                lastCheckedMs = now
                store.set(LAST_CHECKED, now.toString())
            }
            believed?.let { (feed, signature) ->
                store.set(FEED, feed.decodeToString()); store.set(SIGNATURE, signature.decodeToString())
            }
            problem = when (outcome) {
                is CheckOutcome.Failed -> UpdateStatus.Failed(outcome.reason)
                CheckOutcome.Offline -> UpdateStatus.Offline
                else -> null
            }
            // What was found before is still there when the website cannot be reached.
            if (problem != null && before is UpdateStatus.Available) status = before else apply(outcome)
        } finally {
            checking = false
            busy = false
        }
    }

    private suspend fun recall() {
        val checker = checker ?: return
        val feed = store.get(FEED)?.encodeToByteArray()
        val signature = store.get(SIGNATURE)?.encodeToByteArray()
        val outcome = if (feed != null && signature != null) checker.recall(feed, signature, channel, clock(), lastGenerated) else null
        if (outcome != null) apply(outcome)
    }

    private suspend fun apply(outcome: CheckOutcome) {
        status = when (outcome) {
            is CheckOutcome.UpToDate -> { remember(outcome.generatedAt); UpdateStatus.UpToDate }
            is CheckOutcome.Available -> {
                remember(outcome.generatedAt)
                UpdateStatus.Available(outcome.offer)
            }
            is CheckOutcome.Failed -> UpdateStatus.Failed(outcome.reason)
            CheckOutcome.Offline -> UpdateStatus.Offline
            is CheckOutcome.ManagedElsewhere -> UpdateStatus.Store(outcome.through)
        }
        val offer = (status as? UpdateStatus.Available)?.offer
        if (offer != null || status == UpdateStatus.UpToDate) progress?.offered(offer?.file, offer?.release?.version?.text.orEmpty())
    }

    private suspend fun remember(generatedAt: String) {
        if (lastGenerated == null || generatedAt > lastGenerated!!) {
            lastGenerated = generatedAt
            store.set(GENERATED, generatedAt)
        }
    }

    companion object {
        const val ENABLED = "updates.check"
        const val LAST_CHECKED = "updates.lastChecked"
        const val GENERATED = "updates.generatedAt"
        const val TOLD = "updates.told"
        const val FEED = "updates.feed"
        const val SIGNATURE = "updates.signature"
        const val LAST_RUN = "updates.lastRunVersion"
        const val DAY_MS = 86_400_000L
        private const val HOUR_MS = 3_600_000L
    }
}

/** What each kind of update says about itself (UPD-08): a patch is short, a minor has its notes in full, a major its own warning. */
fun UpdateOffer.kindSentence(): String = when (kind) {
    dev.reflux.core.update.UpdateKind.PATCH -> "A small fix release. Your library is not changed."
    dev.reflux.core.update.UpdateKind.MINOR -> "A new version with new things. Reflux keeps a copy of your library before it changes it."
    dev.reflux.core.update.UpdateKind.MAJOR -> "A major version. It changes things you may rely on: read what changes before you update."
    dev.reflux.core.update.UpdateKind.PRE_RELEASE -> "A pre-release, still being tested. It may have rough edges."
}

/** The notes a notice shows: a patch's first few lines, every other kind's in full (UPD-08). */
fun UpdateOffer.noticeNotes(): String =
    if (kind == dev.reflux.core.update.UpdateKind.PATCH) release.notes.lines().take(3).joinToString("\n") else release.notes

/** "Last checked …" in words, from the times alone, so it can be said the same in a test. */
fun lastCheckedText(lastMs: Long?, nowMs: Long): String {
    lastMs ?: return "Not checked yet."
    val ago = nowMs - lastMs
    return when {
        ago < 60_000 -> "Last checked just now."
        ago < UpdateController.DAY_MS && dev.reflux.core.update.isoUtc(lastMs).take(10) == dev.reflux.core.update.isoUtc(nowMs).take(10) -> "Last checked today."
        else -> "Last checked ${dev.reflux.core.update.isoUtc(lastMs).take(10)}."
    }
}

/** The status in one sentence, for Settings' row (UPD-02: checking, up to date, update available, failed with a reason, offline). */
fun UpdateStatus.sentence(lastMs: Long?, nowMs: Long): String = when (this) {
    UpdateStatus.Unavailable -> "This build is not updated by Reflux."
    UpdateStatus.NoKey -> NO_KEY_SENTENCE
    is UpdateStatus.Store -> "Updated through $through."
    UpdateStatus.Off -> "Reflux does not look for updates by itself."
    UpdateStatus.Idle -> lastCheckedText(lastMs, nowMs)
    UpdateStatus.Checking -> "Checking…"
    UpdateStatus.UpToDate -> "Reflux is up to date. ${lastCheckedText(lastMs, nowMs)}"
    is UpdateStatus.Available -> "Reflux ${offer.release.version.text} is available. ${lastCheckedText(lastMs, nowMs)}"
    is UpdateStatus.Failed -> "Couldn't check for updates. $reason"
    UpdateStatus.Offline -> "You're offline, or the website can't be reached. Reflux will try again later."
}
