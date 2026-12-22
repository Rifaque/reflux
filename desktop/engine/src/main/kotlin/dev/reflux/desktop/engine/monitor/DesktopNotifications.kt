package dev.reflux.desktop.engine.monitor

import dev.reflux.desktop.engine.CommandRunner
import dev.reflux.library.NewsEvent
import dev.reflux.library.NewsText
import dev.reflux.library.NotificationSink
import dev.reflux.library.PostResult
import java.io.File
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.util.Base64

/**
 * Notifications on a Windows desktop (NOTIF-01): a toast through PowerShell, under an application identity Reflux writes for the person
 * (`HKCU\Software\Classes\AppUserModelId`), because the zip has no registered identity of its own. Posted under a tag made of the event, so
 * that a message that grew replaces the earlier one. What the system refuses (notifications off, Focus assist) is [PostResult.Blocked].
 * Nothing is verified without a screen: the script is built here and tested; its appearance is a device check (docs/product/MONITORING.md).
 */
class WindowsToasts(private val runner: CommandRunner) : NotificationSink {
    override suspend fun post(event: NewsEvent, text: NewsText): PostResult {
        runner.runCatchingProcess(registerIdentity())
        val result = runner.runCatchingProcess(listOf("powershell.exe", "-NoProfile", "-NonInteractive", "-EncodedCommand", encode(script(text.title, text.line, event.id))))
            ?: return PostResult.Blocked("PowerShell could not be started")
        return if (result.exitCode == 0) PostResult.Posted else PostResult.Blocked(result.error.lineSequence().firstOrNull { it.isNotBlank() } ?: "Windows did not show the notification")
    }

    companion object {
        const val APP_ID = "Reflux.Reflux"

        /** Gives Reflux a name to show on its toasts, without a shortcut or an installer. */
        fun registerIdentity(): List<String> = listOf("reg.exe", "add", "HKCU\\Software\\Classes\\AppUserModelId\\$APP_ID", "/v", "DisplayName", "/t", "REG_SZ", "/d", "Reflux", "/f")

        /** The script a toast is made by; [title] and [line] are escaped for its XML and for its quotes. */
        fun script(title: String, line: String, tag: String): String {
            fun xml(value: String) = value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;")
            fun quoted(value: String) = value.replace("'", "''")
            val toast = "<toast><visual><binding template=\"ToastGeneric\"><text>${xml(title)}</text><text>${xml(line)}</text></binding></visual></toast>"
            return """
                [Windows.UI.Notifications.ToastNotificationManager, Windows.UI.Notifications, ContentType = WindowsRuntime] | Out-Null
                [Windows.Data.Xml.Dom.XmlDocument, Windows.Data.Xml.Dom.XmlDocument, ContentType = WindowsRuntime] | Out-Null
                ${'$'}xml = New-Object Windows.Data.Xml.Dom.XmlDocument
                ${'$'}xml.LoadXml('${quoted(toast)}')
                ${'$'}toast = New-Object Windows.UI.Notifications.ToastNotification ${'$'}xml
                ${'$'}toast.Tag = '${quoted(tag.takeLast(60))}'
                ${'$'}toast.Group = 'reflux'
                [Windows.UI.Notifications.ToastNotificationManager]::CreateToastNotifier('$APP_ID').Show(${'$'}toast)
            """.trimIndent()
        }

        /** PowerShell's `-EncodedCommand`: the script in UTF-16LE, in Base64, so that no quote of it meets a command line. */
        fun encode(script: String): String = Base64.getEncoder().encodeToString(script.toByteArray(StandardCharsets.UTF_16LE))
    }
}

/**
 * Notifications on a Linux desktop (NOTIF-01): `notify-send`, which speaks the freedesktop notification service every desktop has. A message
 * that grew is sent again with the number the service gave the first, so it replaces it and does not sound twice; the numbers are kept in
 * [ids]. Without `notify-send` (the `libnotify-bin` package) there is no notification, which is said, and the history has the news.
 */
class LinuxNotifications(
    private val runner: CommandRunner,
    private val ids: File,
    private val desktop: String = System.getenv("XDG_CURRENT_DESKTOP").orEmpty(),
    /** The icon an AppImage or an unpacked archive keeps beside the library for its menu entry: no installed icon is called "reflux" there. */
    private val ownIcon: File = File(ids.absoluteFile.parentFile, "desktop-icon.png"),
) : NotificationSink {
    /**
     * Naming the application's menu entry lets KDE keep the notification under Reflux, in its history. GNOME takes a named
     * application's notification away as soon as the process that sent it ends, which `notify-send` does at once: nobody would
     * see it (B-259). There, and on desktops made from it, the name and the icon say whose it is.
     */
    private val entry: List<String> = if (desktop.split(':').any { it.equals("KDE", ignoreCase = true) }) listOf("--hint=string:desktop-entry:reflux") else emptyList()

    override suspend fun post(event: NewsEvent, text: NewsText): PostResult {
        val known = read()
        val command = buildList {
            addAll(listOf("notify-send", "--app-name=Reflux", "--icon=${if (ownIcon.isFile) ownIcon.path else "reflux"}", "--print-id"))
            addAll(entry)
            known[event.id]?.let { add("--replace-id=$it") }
            add(text.title)
            add(text.line)
        }
        val result = runner.runCatchingProcess(command) ?: return PostResult.Blocked("notify-send is not installed (the libnotify-bin package)")
        if (result.exitCode != 0) return PostResult.Blocked(result.error.lineSequence().firstOrNull { it.isNotBlank() } ?: "the notification service did not take it")
        result.output.trim().toIntOrNull()?.let { write(known + (event.id to it)) }
        return PostResult.Posted
    }

    private fun read(): Map<String, Int> = runCatching {
        ids.readLines().mapNotNull { line -> line.substringAfterLast('\t').toIntOrNull()?.let { line.substringBeforeLast('\t') to it } }.toMap()
    }.getOrDefault(emptyMap())

    private fun write(map: Map<String, Int>) {
        runCatching {
            ids.parentFile?.mkdirs()
            ids.writeText(map.entries.toList().takeLast(MOST_KEPT).joinToString("\n") { "${it.key}\t${it.value}" })
        }
    }

    private companion object {
        const val MOST_KEPT = 200
    }
}

/** Runs [command]; null when the program does not exist or cannot be started. */
internal fun CommandRunner.runCatchingProcess(command: List<String>): CommandRunner.Result? = try {
    run(command, null)
} catch (_: IOException) {
    null
}
