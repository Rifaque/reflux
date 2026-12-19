package dev.reflux.android.monitor

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import dev.reflux.library.NewsEvent
import dev.reflux.library.NewsText
import dev.reflux.library.NotificationSink
import dev.reflux.library.PostResult

/**
 * Notifications of new media on Android (NOTIF-01): one channel, the system's own style with Reflux's icon, the title and the line the
 * library words, and the time the news arrived. A message that grows is posted again under the same number, so it replaces itself and
 * does not sound twice (NOTIF-05). On a lock screen only a generic line shows (SEC-02: a title of personal media is sensitive).
 */
class AndroidNewsNotifications(private val context: Context, private val televisionWithoutNotifications: Boolean = false) : NotificationSink {
    private val manager = context.getSystemService(NotificationManager::class.java)

    /** Whether the system will show what Reflux posts: the permission (Android 13 and later) and the switches of the channel and the app. */
    fun allowed(): Boolean = permitted(Build.VERSION.SDK_INT, context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
        manager.areNotificationsEnabled() && !televisionWithoutNotifications &&
        (manager.getNotificationChannel(CHANNEL)?.importance ?: NotificationManager.IMPORTANCE_DEFAULT) != NotificationManager.IMPORTANCE_NONE

    override suspend fun post(event: NewsEvent, text: NewsText): PostResult {
        if (televisionWithoutNotifications) return PostResult.Blocked("this television does not show notifications from Reflux")
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "New media", NotificationManager.IMPORTANCE_DEFAULT).apply { setShowBadge(true) })
        if (!allowed()) return PostResult.Blocked("the system does not allow notifications from Reflux")
        val open = PendingIntent.getActivity(
            context, event.id.hashCode(), context.packageManager.getLaunchIntentForPackage(context.packageName),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val generic = Notification.Builder(context, CHANNEL).setSmallIcon(ICON).setContentTitle("New media").setContentText("Open Reflux to see what's new").build()
        val notification = Notification.Builder(context, CHANNEL)
            .setSmallIcon(ICON)
            .setContentTitle(text.title)
            .setContentText(text.line)
            .setStyle(Notification.BigTextStyle().bigText(text.line))
            .setWhen(event.updatedAt)
            .setShowWhen(true)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_RECOMMENDATION)
            .setGroup(GROUP)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setPublicVersion(generic)
            .setContentIntent(open)
            .build()
        manager.notify(event.id, event.id.hashCode(), notification)
        return PostResult.Posted
    }

    companion object {
        const val CHANNEL = "new-media"
        private const val GROUP = "new-media"
        private val ICON = dev.reflux.android.R.drawable.ic_launcher_monochrome

        /** Whether the notification permission, which exists from Android 13, lets notifications show. */
        fun permitted(sdk: Int, granted: Boolean): Boolean = sdk < 33 || granted
    }
}
