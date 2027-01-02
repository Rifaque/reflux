package dev.reflux.ui.screens

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.reflux.core.update.InstallKind
import dev.reflux.core.update.ReleaseFile
import dev.reflux.core.update.UpdateOffer
import dev.reflux.library.currentTime
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.ProgressBar
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.state.UpdateStatus
import dev.reflux.ui.state.UpdateWork
import dev.reflux.ui.state.button
import dev.reflux.ui.state.failed
import dev.reflux.ui.state.kindSentence
import dev.reflux.ui.state.lastCheckedText
import dev.reflux.ui.state.noticeNotes
import dev.reflux.ui.state.sentence
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text

/**
 * Software updates, in Settings' About (UPD-02, UPD-08, UPD-11): the version that runs, what the last check found, and for a newer one what it
 * is and how far it has come. One button goes through the whole way, in its place, so focus stays on it: Download, Pause, Try again, Update
 * now. Where this installation is not updated from inside Reflux, it opens the download in the browser and says what to do with it.
 */
@Composable
internal fun SoftwareUpdates(app: AppState, modifier: Modifier = Modifier) {
    val updates = app.updates
    val status = updates.status
    val offer = (status as? UpdateStatus.Available)?.offer
    val quiet = LocalTypography.current.caption
    Column(modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Software updates", Modifier.heading(), style = LocalTypography.current.bodyStrong)
            Text("Reflux ${app.platform.build.version}, ${updates.channel.label} channel", style = quiet, color = RefluxColors.contentSecondary)
            // The version on offer has its name right beneath: here is only when that was found, or why the last look came to nothing.
            val now = app.library.currentTime()
            val said = when {
                updates.busy -> UpdateStatus.Checking.sentence(null, now)
                offer != null -> updates.problem?.sentence(updates.lastCheckedMs, now) ?: lastCheckedText(updates.lastCheckedMs, now)
                else -> status.sentence(updates.lastCheckedMs, now)
            }
            Text(said, style = quiet, color = RefluxColors.contentSecondary)
            // What a check came to is said, not only shown: the button that began it has focus all the while.
            Box(Modifier.announces(if (updates.busy) "" else status.sentence(updates.lastCheckedMs, now)))
        }
        if (offer != null) Offered(app, offer)
        val back = rememberFocusReturn("settings/updates")
        Button("Check for updates", { updates.checkNow() }, back.modifier, icon = Icon.REFRESH, style = ButtonStyle.GLASS, busy = updates.busy)
    }
}

@Composable
private fun Offered(app: AppState, offer: UpdateOffer) {
    val quiet = LocalTypography.current.caption
    val release = offer.release
    val version = release.version.text
    val file = offer.file
    val install = app.updates.install
    val progress = app.updates.progress.takeIf { file != null }
    val work = progress?.work
    fun open(link: String) { if (!app.platform.openLink(link)) app.notify(link.removePrefix("https://")) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.announces(work?.takeIf { it !is UpdateWork.Downloading }?.sentence(version).orEmpty()))
        Text((if (offer.security != null) "Security update: Reflux $version" else "Reflux $version") + (file?.let { "  ·  ${Formatting.size(it.size)}" } ?: ""), Modifier.heading(), style = LocalTypography.current.bodyStrong)
        offer.security?.let { Text(it.summary, color = RefluxColors.contentPrimary) }
        Text(offer.kindSentence(), style = quiet, color = RefluxColors.contentSecondary)
        if (release.notes.isNotBlank()) Text(offer.noticeNotes(), style = quiet, color = RefluxColors.contentSecondary)
        if (progress == null) ByHand(install, file)
        when (work) {
            is UpdateWork.Downloading -> ProgressBar(if (work.total > 0) work.done.toFloat() / work.total else 0f, Modifier.fillMaxWidth().padding(vertical = 4.dp))
            else -> Unit
        }
        work?.sentence(version)?.let { Text(it, color = if (work.failed) RefluxColors.contentPrimary else RefluxColors.contentSecondary, style = quiet) }
        val main = remember { FocusRequester() }
        val link = file?.url ?: release.notesUrl
        // Arriving from above or below is arriving at what the page is for, whichever button is nearer the middle.
        val arrival = Modifier.focusProperties {
            onEnter = {
                // Asked for, not cancelled first, as on the library's pages (B-277).
                if (link != null && (requestedFocusDirection == FocusDirection.Down || requestedFocusDirection == FocusDirection.Up)) main.requestFocus()
            }
        }.focusGroup()
        FlowRow(Modifier.padding(top = 4.dp).then(arrival), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when {
                progress != null && work != null -> Button(
                    work.button, { progress.press() }, Modifier.focusRequester(main), style = ButtonStyle.PRIMARY, icon = if (work is UpdateWork.Waiting) Icon.DOWNLOAD else null,
                    busy = work == UpdateWork.Verifying || work == UpdateWork.Installing,
                )
                link != null -> Button("Download", { open(link) }, Modifier.focusRequester(main), style = ButtonStyle.PRIMARY, icon = Icon.DOWNLOAD)
            }
            if (work == UpdateWork.Ready) Button("Later", { app.navigator.back() }, style = ButtonStyle.GLASS)
            release.notesUrl?.let { page -> Button("What changes", { open(page) }, style = ButtonStyle.QUIET) }
        }
    }
}

/** What to do with the file, where Reflux does not put it in place itself. */
@Composable
private fun ByHand(install: InstallKind?, file: ReleaseFile?) {
    val quiet = LocalTypography.current.caption
    if (install != null && file != null) {
        Text(install.howTo(file.name), style = quiet, color = RefluxColors.contentSecondary)
        install.command(file.name)?.let { command -> SelectionContainer { Text(command, style = quiet) } }
    } else if (file == null) {
        Text(install?.withoutFile ?: "There is no file for this kind of installation in this release; its page lists them.", style = quiet, color = RefluxColors.contentSecondary)
    }
}

/**
 * The quiet line after an upgrade (UPD-10, AC-UPD-10-1): "Reflux was updated to 1.0.0. See what's new", once, leading to them.
 * It shows only where a build has the text and the version really changed from the one that ran before; a new installation never
 * has it. Settings places it, until what changed was read; Home says it in a notice that leaves by itself ([AppState.tellOfUpdate]).
 */
@Composable
internal fun UpdatedLine(app: AppState, modifier: Modifier = Modifier) {
    val from = app.updates.upgradedFrom ?: return
    if (app.updates.whatsNew == null) return
    Box(modifier) {
        Option(Icon.INFO, "Reflux was updated to ${app.platform.build.version}", "You had $from. See what's new.") {
            app.openReleaseNotes()
        }
    }
}
