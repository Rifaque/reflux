package dev.reflux.core.playback

/** What a [CapabilityFact]'s answer rests on (PLAY-14). */
enum class CapabilityOrigin {
    /** A playback or a probe on this device showed it. */
    OBSERVED,

    /** The engine or the platform says so, by a fact that can be named (how Reflux sets the engine up, what the codec list holds). */
    ENGINE_STATED,

    /** Nothing has shown it. The answer is [Support.UNKNOWN]; it is neither claimed nor ruled out. */
    UNKNOWN,
}

/** The capabilities whose provenance the player reports. */
enum class CapabilityKind(val label: String) {
    HARDWARE_DECODING("Hardware decoding"),
    AUDIO_PASSTHROUGH("Audio passthrough"),
    HDR_OUTPUT("HDR output"),
    TONE_MAPPING("HDR to SDR conversion"),
    SURROUND_OUTPUT("Surround output"),
}

/**
 * One capability, its answer, and where the answer comes from (PLAY-14, AC-PLAY-14-1). A supported or unsupported answer
 * carries [basis], the named observation or engine fact it stands on; an unknown one carries neither a claim nor a basis.
 * Whoever builds one cannot leave that out: it does not construct.
 */
data class CapabilityFact(
    val kind: CapabilityKind,
    val answer: Support,
    val origin: CapabilityOrigin,
    /** In plain words, what shows it ("a playback decoded H.264 in hardware"); never a file, a title or an address. */
    val basis: String? = null,
) {
    init {
        require((answer == Support.UNKNOWN) == (origin == CapabilityOrigin.UNKNOWN)) { "$kind: an answer without an origin, or an origin without an answer" }
        require(answer == Support.UNKNOWN || !basis.isNullOrBlank()) { "$kind: ${answer.name} needs a named observation or engine fact" }
    }

    /** One line for the playback details and the support report. */
    fun line(): String = when (origin) {
        CapabilityOrigin.UNKNOWN -> "${kind.label}: not known yet" + basis?.let { " ($it)" }.orEmpty()
        else -> "${kind.label}: " + (if (answer == Support.SUPPORTED) "yes" else "no") + ", " +
            (if (origin == CapabilityOrigin.OBSERVED) "observed" else "stated by the engine") + " ($basis)"
    }

    companion object {
        fun observed(kind: CapabilityKind, answer: Boolean, basis: String) =
            CapabilityFact(kind, if (answer) Support.SUPPORTED else Support.UNSUPPORTED, CapabilityOrigin.OBSERVED, basis)

        fun stated(kind: CapabilityKind, answer: Boolean, basis: String) =
            CapabilityFact(kind, if (answer) Support.SUPPORTED else Support.UNSUPPORTED, CapabilityOrigin.ENGINE_STATED, basis)

        fun unknown(kind: CapabilityKind, why: String? = null) = CapabilityFact(kind, Support.UNKNOWN, CapabilityOrigin.UNKNOWN, why)
    }
}

/**
 * What an engine really used for a playback, read after it started (PLAY-14, AC-PLAY-14-2): the names its audio and video
 * outputs gave, and the picture's colour as it left the engine. Null fields are what the engine did not say.
 */
data class OutputInUse(
    /** The audio output's name (`wasapi`, `pipewire`, `pulse`), or null. */
    val audio: String? = null,
    /** The video output's name (`gpu`, `libmpv`), or null. */
    val video: String? = null,
    /** Whether the audio went to the device compressed, as it is in the file: only what the engine reports, never what was asked. */
    val audioPassedThrough: Boolean? = null,
    /** The transfer function of the picture as sent out (`bt.1886`, `pq`, `hlg`), or null. */
    val transfer: String? = null,
    /** The primaries of the picture as sent out (`bt.709`, `bt.2020`), or null. */
    val primaries: String? = null,
) {
    /** Whether the picture left the engine as an HDR signal: PQ or HLG; null when the engine did not say. */
    val hdrSignal: Boolean?
        get() = transfer?.lowercase()?.let { it == "pq" || it == "hlg" }

    /** The output, for the playback details; empty when nothing was said. */
    fun lines(): List<String> = listOfNotNull(
        audio?.let { "Sound output: $it" + if (audioPassedThrough == true) ", passed through" else "" },
        video?.let { "Picture output: $it" },
        transfer?.let { "Picture signal: $it" + primaries?.let { p -> ", $p" }.orEmpty() + if (hdrSignal == true) " (HDR)" else " (SDR)" },
    )
}

/** The facts of one device, as the support report and the playback details list them. */
object CapabilityFacts {
    /** A fact for every [CapabilityKind], in order; a kind [facts] does not hold is reported unknown, never absent. */
    fun complete(facts: List<CapabilityFact>): List<CapabilityFact> =
        CapabilityKind.entries.map { kind -> facts.firstOrNull { it.kind == kind } ?: CapabilityFact.unknown(kind) }

    /** The lines to show: every capability with its answer's source, then what the last playback used. */
    fun lines(facts: List<CapabilityFact>, output: OutputInUse?): List<String> =
        complete(facts).map { it.line() } + output?.lines().orEmpty()
}
