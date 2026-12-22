package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.reflux.core.update.UpdateKind
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.readable
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.UpdateStatus
import dev.reflux.ui.state.kindSentence
import dev.reflux.ui.state.noticeNotes
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.Text

/** Whether Home has an update line to show ([UpdateNotice] or [UpdatedLine]): without one, Home gives it no place at all. */
internal fun AppState.hasUpdateLine(): Boolean {
    val available = updates.status as? UpdateStatus.Available
    return available?.quiet == true || (updates.upgradedFrom != null && updates.whatsNew != null)
}

/**
 * The one quiet notice of a newer version (UPD-02, UPD-08, UPD-11): the version and what changed, in the words of its kind, with
 * Download, Later and Skip. Never a dialog and never over playback; shown where it is placed (Settings, and Home's top), only
 * while an update exists that has not been put away. A security fix says "Security update" in words, not in colour alone,
 * and in Settings stays until dealt with, coming back to Home a week after it is put away (AC-UPD-11-2). Reflux only links: it downloads nothing and runs nothing itself.
 */
@Composable
internal fun UpdateNotice(app: AppState, modifier: Modifier = Modifier, stays: Boolean = false) {
    val available = app.updates.status as? UpdateStatus.Available ?: return
    // A security fix stays where it is placed until dealt with (UPD-11); only Home's own line obeys "Later".
    if (!available.quiet && !(stays && available.offer.security != null)) return
    val offer = available.offer
    val version = offer.release.version.text
    val security = offer.security
    val title = if (security != null) "Security update: Reflux $version" else "Reflux $version is available"
    val install = app.updates.install
    val target = offer.file?.url ?: offer.release.notesUrl
    Box(modifier) {
        Column(
            Modifier.fillMaxWidth().readable(Shapes.large).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, Modifier.heading(), style = LocalTypography.current.bodyStrong)
            security?.let { Text(it.summary, color = RefluxColors.contentPrimary) }
            Text(offer.kindSentence(), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
            if (offer.release.notes.isNotBlank()) Text(offer.noticeNotes(), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
            val file = offer.file
            if (install != null && file != null) {
                Text(install.howTo(file.name), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
                install.command(file.name)?.let { command -> SelectionContainer { Text(command, style = LocalTypography.current.caption) } }
            } else if (file == null) {
                install?.withoutFile?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary) }
                    ?: Text("There is no file for this kind of installation in this release; its page lists them.", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
            }
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (target != null) Button(
                    "Download", { if (!app.platform.openLink(target)) app.notify(target.removePrefix("https://")) },
                    style = ButtonStyle.PRIMARY, icon = Icon.DOWNLOAD,
                )
                // A major version has a page of its own that says what changes (UPD-08).
                val page = offer.release.notesUrl
                if (offer.kind == UpdateKind.MAJOR && page != null) Button("What changes", { if (!app.platform.openLink(page)) app.notify(page.removePrefix("https://")) }, style = ButtonStyle.GLASS)
                Button("Later", { app.updates.dismiss(skip = false) }, style = ButtonStyle.QUIET)
                Button("Skip this version", { app.updates.dismiss(skip = true) }, style = ButtonStyle.QUIET)
            }
        }
        // Said once as it appears, not again as the page redraws.
        Box(Modifier.announces(title + (security?.summary?.let { ". $it" } ?: "")))
    }
}

/**
 * The quiet line after an upgrade (UPD-10, AC-UPD-10-1): "Reflux was updated to 1.0.0. See what's new", once, leading to them.
 * It shows only where a build has the text and the version really changed from the one that ran before; a new installation never
 * has it. Home and Settings place it; it is never a dialog.
 */
@Composable
internal fun UpdatedLine(app: AppState, modifier: Modifier = Modifier) {
    val from = app.updates.upgradedFrom ?: return
    if (app.updates.whatsNew == null) return
    Box(modifier) {
        Option(Icon.INFO, "Reflux was updated to ${app.platform.build.version}", "You had $from. See what's new.") {
            app.navigator.open(dev.reflux.ui.state.Destination.ReleaseNotes)
        }
    }
}
