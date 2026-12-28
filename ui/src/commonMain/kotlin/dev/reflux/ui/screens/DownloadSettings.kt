package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.reflux.core.model.MediaId
import dev.reflux.core.offline.FinishedPolicy
import dev.reflux.core.offline.WaitReason
import dev.reflux.library.NextEpisodesReport
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.Tab
import dev.reflux.ui.components.readable
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.DownloadsExtras
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.state.OfflineWords
import dev.reflux.ui.state.SettingsCategory
import dev.reflux.ui.state.ShowRule
import dev.reflux.ui.state.chooseFinishedPolicy
import dev.reflux.ui.state.downloadsExtras
import dev.reflux.ui.state.keepNextEpisodesNow
import dev.reflux.ui.state.keepNextEpisodesOf
import dev.reflux.ui.state.limitAutomaticDownloads
import dev.reflux.ui.state.offlineState
import dev.reflux.ui.state.storagePlaces
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text

// The few choices that belong to downloading (docs/product/SETTINGS.md, "Downloads"): what is kept ready by itself, what happens to what was
// watched, how much of the room automatic copies may take, and where copies are kept. The Downloads page has the copies themselves.

/** The limit on copies Reflux makes by itself; a copy asked for by hand is not held to it, so the name says which. */
internal const val AUTOMATIC_STORAGE = "Storage for automatic downloads"

internal fun downloadSettings(app: AppState): List<Setting> = buildList {
    if (!app.keepsCopies) return@buildList
    val words = "download downloads offline copies keep"
    add(Setting("downloads-next", "Keep what's next ready", "$words next episodes automatic show series", SettingsCategory.DOWNLOADS, SettingScope.PROFILE) { modifier -> KeepNext(app, modifier) })
    add(Setting("downloads-finished", "When you've watched a copy", "$words watched remove delete finished after", SettingsCategory.DOWNLOADS, SettingScope.PROFILE) { modifier -> WhenFinished(app, modifier) })
    add(Setting("downloads-limit", AUTOMATIC_STORAGE, "$words room limit space storage size gb automatic", SettingsCategory.DOWNLOADS, SettingScope.DEVICE) { modifier -> AutomaticLimit(app, modifier) })
    if (app.platform.offline?.offersFolders == true) {
        add(Setting("downloads-folder", "Where copies are kept", "$words folder drive disk location path move storage", SettingsCategory.DOWNLOADS, SettingScope.DEVICE) { modifier -> Kept(app) { extras -> FolderChoice(app, extras.places, modifier) } })
    }
    add(Setting("downloads-space", "Storage used", "$words room space storage used size", SettingsCategory.DOWNLOADS, SettingScope.DEVICE, onPage = true) { modifier -> SpaceUsed(app, modifier) })
}

/** What the page of copies knows besides them, for the settings about them. Nothing is drawn until it is read. */
@Composable
private fun Kept(app: AppState, content: @Composable (DownloadsExtras) -> Unit) {
    val extras = LocalKept.current ?: keptExtras(app)
    extras?.let { content(it) }
}

/** What Settings, Downloads read once for all of its settings (B-306); null where a setting stands by itself, as what a search found. */
internal val LocalKept = staticCompositionLocalOf<DownloadsExtras?> { null }

@Composable
internal fun keptExtras(app: AppState): DownloadsExtras? {
    val offline = app.platform.offline ?: return null
    val device = app.platform.device
    return app.offlineState { runCatching { downloadsExtras(offline, device).copy(places = storagePlaces(offline)) }.getOrNull() }.value
}

/** Where words begin in a card: under the names of its rows. */
internal val InCard = Modifier.padding(horizontal = 14.dp)

@Composable
internal fun Titled(title: String, content: @Composable () -> Unit) {
    Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, Modifier.padding(horizontal = 14.dp).semantics { heading() }, style = LocalTypography.current.bodyStrong)
        content()
    }
}

/** Per show, off until switched on: the next episodes after the last one watched, how many, and what was added or why it stopped. */
@Composable
private fun KeepNext(app: AppState, modifier: Modifier) = Kept(app) { extras ->
    // What keeping the next ones ready added and why it stopped, as it was told when it last ran.
    var notes by remember { mutableStateOf<Map<MediaId, NextEpisodesReport>>(emptyMap()) }
    val ruled = extras.rules.any { it.ahead != null }
    LaunchedEffect(ruled) { if (ruled) app.keepNextEpisodesNow { reports -> notes = reports.associateBy { it.show } } }
    Titled("Keep what's next ready") {
        if (extras.rules.isEmpty()) {
            DownloadNote(OfflineWords.NO_RULES + " Shows you have downloaded something of are listed here.", modifier.fillMaxWidth().readable(Shapes.medium).padding(horizontal = 14.dp, vertical = 8.dp))
        } else {
            DownloadNote("Off until you switch it on for a show. Reflux then keeps the next ones after the last you watched, never more than the storage and the limit below allow.", InCard)
            extras.rules.forEachIndexed { at, rule -> NextRule(app, rule, notes[rule.show], if (at == 0) modifier else Modifier) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NextRule(app: AppState, rule: ShowRule, report: NextEpisodesReport?, modifier: Modifier) {
    val on = rule.ahead != null
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SwitchRow(
            "Keep what's next in ${rule.title} ready",
            if (on) "The next ${rule.ahead} after the one you watched last." else "Off. Nothing is downloaded for it by itself.",
            on, modifier,
        ) { app.keepNextEpisodesOf(rule.show, if (on) null else 3) {} }
        if (on) {
            val ahead = rule.ahead ?: 3
            Row(Modifier.padding(start = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Button("Fewer", { app.keepNextEpisodesOf(rule.show, ahead - 1) {} }, enabled = ahead > 1, style = ButtonStyle.QUIET, name = "Keep fewer ready for ${rule.title}, now $ahead")
                Text("$ahead ahead", style = LocalTypography.current.bodyStrong, figures = true)
                Button("More", { app.keepNextEpisodesOf(rule.show, ahead + 1) {} }, enabled = ahead < 10, style = ButtonStyle.QUIET, name = "Keep more ready for ${rule.title}, now $ahead")
            }
            val said = listOfNotNull(report?.let(::reportWords), rule.note)
            for (line in said) DownloadNote(line, Modifier.padding(start = 14.dp))
        }
    }
}

/** What keeping the next ones ready did, in words: how many were added, and which limit stopped it, if one did. */
internal fun reportWords(report: NextEpisodesReport): String? {
    val added = report.added.size
    val why = when (report.endedBy) {
        WaitReason.METERED_NETWORK -> "the network is metered"
        WaitReason.BATTERY_LOW -> "the battery is low"
        WaitReason.OVER_LIMIT -> "the limit for automatic downloads is reached"
        WaitReason.NOT_ENOUGH_SPACE -> "there isn't room on this device"
        WaitReason.SYSTEM_STOPPED -> "the system stopped the download"
        null -> null
    }
    return when {
        added > 0 && why != null -> "Added $added, then stopped because $why."
        added > 0 -> "Added $added."
        why != null -> "Stopped because $why."
        else -> null
    }
}

/** Keep (the default), ask, or remove after watching. */
@Composable
private fun WhenFinished(app: AppState, modifier: Modifier) = Kept(app) { extras ->
    Titled("When you've watched a copy") {
        fun mark(policy: FinishedPolicy) = if (extras.policy == policy) modifier else Modifier
        Choice(FinishedPolicy.KEEP, "Keep it", "Nothing is ever removed for you.", extras.policy == FinishedPolicy.KEEP, mark(FinishedPolicy.KEEP)) { app.chooseFinishedPolicy(FinishedPolicy.KEEP) }
        Choice(FinishedPolicy.ASK, "Ask me", "Watched copies are listed on the Downloads page, with their size, for you to remove.", extras.policy == FinishedPolicy.ASK, mark(FinishedPolicy.ASK)) { app.chooseFinishedPolicy(FinishedPolicy.ASK) }
        Choice(
            FinishedPolicy.REMOVE, "Remove after watching",
            "What you have watched of a show goes in a day, or when Reflux next starts, and you can keep it until then. A film, or anything not watched to the end, stays.",
            extras.policy == FinishedPolicy.REMOVE, mark(FinishedPolicy.REMOVE),
        ) { app.chooseFinishedPolicy(FinishedPolicy.REMOVE) }
    }
}

@Composable
private fun Choice(policy: FinishedPolicy, title: String, body: String, selected: Boolean, modifier: Modifier = Modifier, onChoose: () -> Unit) {
    Pressable(onChoose, modifier.fillMaxWidth().semantics { this.selected = selected }, Shapes.medium, lift = 0f, role = androidx.compose.ui.semantics.Role.RadioButton) { _, pointed ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (selected) 0.1f else if (pointed) 0.07f else 0f)).padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            RetentionPicture(policy, selected)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = LocalTypography.current.bodyStrong, color = if (selected) RefluxColors.contentPrimary else RefluxColors.contentSecondary)
                Text(body, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
            }
            if (selected) Icon(Icon.CHECK, size = 20.dp, tint = RefluxColors.contentPrimary) else Spacer(Modifier.width(20.dp))
        }
    }
}

private const val GB = 1L shl 30
private val LIMITS = listOf(2L, 5L, 10L, 20L, 50L)

/** How much of the room copies Reflux asks for by itself may take together. A copy asked for by hand is not held to it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AutomaticLimit(app: AppState, modifier: Modifier) = Kept(app) { extras ->
    Titled(AUTOMATIC_STORAGE) {
        DownloadNote(
            "Up to ${Formatting.size(extras.limitBytes)} in all${if (extras.limitChosen) "" else ", a tenth of the free storage"}. " +
                "What you ask for yourself is not held to it, but Reflux asks first when it would pass it.", InCard,
        )
        FlowRow(InCard.padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Tab("Automatic", !extras.limitChosen, if (!extras.limitChosen) modifier else Modifier) { app.limitAutomaticDownloads(null) }
            for (size in LIMITS) {
                val chosen = extras.limitChosen && extras.limitBytes == size * GB
                Tab("$size GB", chosen, if (chosen) modifier else Modifier) { app.limitAutomaticDownloads(size * GB) }
            }
        }
    }
}

/** Where the room went, by films, shows and source; and what being offline means for copies, said once beside it (DOWN-12). */
@Composable
private fun SpaceUsed(app: AppState, modifier: Modifier) = Kept(app) { extras ->
    Column(modifier.fillMaxWidth().readable(Shapes.medium), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (extras.storage.isNotEmpty()) Titled("Storage used") {
            extras.storage.forEach { line ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(line.label, Modifier.weight(1f), style = LocalTypography.current.body, color = RefluxColors.contentSecondary)
                    Text(Formatting.size(line.bytes), style = LocalTypography.current.body, figures = true)
                }
            }
        }
        Titled("Offline") { DownloadNote(OfflineWords.EXPLAINED, InCard.padding(bottom = 10.dp)) }
    }
}
