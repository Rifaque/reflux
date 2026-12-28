package dev.reflux.core.input

/**
 * Whether an analogue trigger counts as pulled. It is taken up at one point and let go at a lower one, so that a finger resting
 * near either, and a trigger that trembles there, is one pull and not many (B-375).
 */
object TriggerPull {
    /** How far of its travel (0 to 1) a trigger is clearly pulled, and not only touched. */
    const val ENGAGE = 0.4f

    /** Under this it has been let go. */
    const val RELEASE = 0.25f

    fun pulled(travel: Float, before: Boolean): Boolean = travel >= if (before) RELEASE else ENGAGE
}
