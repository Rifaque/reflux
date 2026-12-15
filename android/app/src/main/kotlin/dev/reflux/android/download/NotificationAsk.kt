package dev.reflux.android.download

/** When Reflux asks for the permission to show the downloads' notification (Android 13 and later): just in time, once, never at start. */
object NotificationAsk {
    const val FIRST_SDK_WITH_PERMISSION = 33

    /** Asked only when a download is started by the viewer, where the permission exists, is not granted, and was not asked before. */
    fun shouldAsk(sdk: Int, granted: Boolean, askedBefore: Boolean): Boolean = sdk >= FIRST_SDK_WITH_PERMISSION && !granted && !askedBefore
}
