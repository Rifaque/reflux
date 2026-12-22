package dev.reflux.android.monitor

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.content.pm.PackageManager
import android.os.Build
import dev.reflux.android.MainActivity
import dev.reflux.android.download.DownloadActionReceiver
import dev.reflux.android.download.DownloadNewsRules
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
    fun allowed(channel: String = CHANNEL): Boolean = permitted(Build.VERSION.SDK_INT, context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
        manager.areNotificationsEnabled() && !televisionWithoutNotifications &&
        (manager.getNotificationChannel(channel)?.importance ?: NotificationManager.IMPORTANCE_DEFAULT) != NotificationManager.IMPORTANCE_NONE

    override suspend fun post(event: NewsEvent, text: NewsText): PostResult {
        if (televisionWithoutNotifications) return PostResult.Blocked("this television does not show notifications from Reflux")
        val download = DownloadNewsRules.downloadOf(event) != null
        val channel = if (download) DOWNLOAD_CHANNEL else CHANNEL
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "New media", NotificationManager.IMPORTANCE_DEFAULT).apply { setShowBadge(true) })
        manager.createNotificationChannel(NotificationChannel(DOWNLOAD_CHANNEL, "Finished downloads", NotificationManager.IMPORTANCE_DEFAULT).apply { setShowBadge(true) })
        if (!allowed(channel)) return PostResult.Blocked("the system does not allow notifications from Reflux")
        // A finished copy opens its film, by the link of a Watch Next card (which asks for the PIN of a profile that has one).
        val link = DownloadNewsRules.linkOf(event)
        val launch = if (link != null) Intent(Intent.ACTION_VIEW, Uri.parse(link), context, MainActivity::class.java) else context.packageManager.getLaunchIntentForPackage(context.packageName)
        val open = PendingIntent.getActivity(context, event.id.hashCode(), launch, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val generic = Notification.Builder(context, channel).setSmallIcon(ICON).setContentTitle(if (download) "Download" else "New media").setContentText("Open Reflux to see what's new").build()
        val builder = Notification.Builder(context, channel)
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
        if (event.kind == dev.reflux.library.NewsKind.DOWNLOAD_FAILED) DownloadNewsRules.downloadOf(event)?.let { builder.addAction(retry(event, it)) }
        val notification = builder.build()
        manager.notify(event.id, event.id.hashCode(), notification)
        return PostResult.Posted
    }

    /** Try again on a failed download: the same copy is asked for again, from what it has. */
    private fun retry(event: NewsEvent, downloadId: String): Notification.Action {
        val intent = Intent(DownloadActionReceiver.RETRY).setClass(context, DownloadActionReceiver::class.java).putExtra(DownloadActionReceiver.EXTRA_DOWNLOAD, downloadId)
        val pending = PendingIntent.getBroadcast(context, event.id.hashCode(), intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return Notification.Action.Builder(null, "Try again", pending).build()
    }

    companion object {
        const val CHANNEL = "new-media"
        const val DOWNLOAD_CHANNEL = "download-results"
        private const val GROUP = "new-media"
        private val ICON = dev.reflux.android.R.drawable.ic_launcher_monochrome

        /** Whether the notification permission, which exists from Android 13, lets notifications show. */
        fun permitted(sdk: Int, granted: Boolean): Boolean = sdk < 33 || granted
    }
}
