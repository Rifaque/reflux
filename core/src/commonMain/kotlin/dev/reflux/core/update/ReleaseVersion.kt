package dev.reflux.core.update

/** How far a version is from a release: `alpha < beta < rc < (release)` (docs/release/VERSIONING.md). */
enum class Stage { ALPHA, BETA, RC, RELEASE }

/**
 * A product version as VERSIONING.md writes it, `MAJOR.MINOR.PATCH[-stage.N]`, ordered by SemVer's precedence:
 * `0.9.0-beta.3 < 1.0.0-rc.1 < 1.0.0 < 1.0.1 < 1.1.0-beta.1` (AC-UPD-02-2). Build metadata (`+BUILD`) is dropped and
 * never takes part. Anything that is not this grammar does not parse, so a malformed name is never offered.
 */
data class ReleaseVersion(val major: Int, val minor: Int, val patch: Int, val stage: Stage = Stage.RELEASE, val number: Int = 0) : Comparable<ReleaseVersion> {
    val preRelease: Boolean get() = stage != Stage.RELEASE

    /** The text of this version, without build metadata. */
    val text: String
        get() = "$major.$minor.$patch" + if (preRelease) "-${stage.name.lowercase()}.$number" else ""

    override fun compareTo(other: ReleaseVersion): Int =
        compareValuesBy(this, other, { it.major }, { it.minor }, { it.patch }, { it.stage }, { it.number })

    /** What kind of update [target] is from this version (UPD-08). */
    fun kindOf(target: ReleaseVersion): UpdateKind = when {
        target.preRelease -> UpdateKind.PRE_RELEASE
        target.major != major -> UpdateKind.MAJOR
        target.minor != minor -> UpdateKind.MINOR
        else -> UpdateKind.PATCH
    }

    companion object {
        private val GRAMMAR = Regex("""(0|[1-9]\d{0,3})\.(0|[1-9]\d{0,3})\.(0|[1-9]\d{0,3})(?:-(alpha|beta|rc)\.([1-9]\d{0,1}))?""")

        fun parse(text: String): ReleaseVersion? {
            val match = GRAMMAR.matchEntire(text.substringBefore('+')) ?: return null
            val (major, minor, patch, stage, number) = match.destructured
            val parsed = if (stage.isEmpty()) Stage.RELEASE else Stage.valueOf(stage.uppercase())
            return ReleaseVersion(major.toInt(), minor.toInt(), patch.toInt(), parsed, number.toIntOrNull() ?: 0)
        }
    }
}

/** The kinds of update the versioning policy has (UPD-08): a patch is short, a minor has full notes, a major its own page. */
enum class UpdateKind { PATCH, MINOR, MAJOR, PRE_RELEASE }

/**
 * A release channel (UPD-07): which versions an installed one is offered, by its own kind. Stable is releases only; the release-candidate channel adds
 * candidates; beta adds betas. Alphas are never offered.
 */
enum class ReleaseChannel(val key: String, val label: String, val sentence: String) {
    STABLE("stable", "Stable", "Finished versions only."),
    RC("rc", "Release candidates", "Finished versions and release candidates, the last step before one."),
    BETA("beta", "Beta", "Everything, including betas that are still being tested.");

    /** Whether a version of [stage] is one this channel offers. */
    fun carries(stage: Stage): Boolean = when (stage) {
        Stage.RELEASE -> true
        Stage.RC -> this != STABLE
        Stage.BETA -> this == BETA
        Stage.ALPHA -> false
    }

    companion object {
        fun of(key: String?): ReleaseChannel? = entries.firstOrNull { it.key == key }

        /** The channel a version belongs to in the release information. Alphas have none. */
        fun ofVersion(version: ReleaseVersion): ReleaseChannel? = when (version.stage) {
            Stage.RELEASE -> STABLE
            Stage.RC -> RC
            Stage.BETA -> BETA
            Stage.ALPHA -> null
        }

        /** A pre-release build starts on its own channel, so testers are not stranded; a release build on stable (UPD-07). */
        fun defaultFor(current: ReleaseVersion): ReleaseChannel = when (current.stage) {
            Stage.RELEASE -> STABLE
            Stage.RC -> RC
            Stage.BETA, Stage.ALPHA -> BETA
        }
    }
}
