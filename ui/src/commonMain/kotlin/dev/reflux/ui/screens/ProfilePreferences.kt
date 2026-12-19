package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.reflux.core.playback.ProfilePlayback
import dev.reflux.core.playback.SubtitleMode
import dev.reflux.design.MaterialRole
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconSwap
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.state.AppState
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass

// What belongs to one profile beyond its name and PIN (PROF-04, PROF-05), and what the people of a device share out (PROF-01,
// PROF-02, PROF-10). Each is a group on the Profile page, folded away until it is opened.

/** A title that opens and closes a group of settings: what is in it under the title, and whether it is open said in words as well. */
@Composable
internal fun FoldHeader(icon: Icon, title: String, summary: String, open: Boolean, onToggle: () -> Unit) {
    val shape = Shapes.large
    Pressable(onToggle, Modifier.fillMaxWidth().semantics { stateDescription = if (open) "Open" else "Closed" }, shape, lift = 0.15f) { active ->
        Row(
            Modifier.fillMaxWidth().glass(MaterialRole.ELEVATED, shape).background(States.layer(if (active) 0.07f else 0f)).padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.layout.Box(Modifier.size(44.dp).background(States.layer(0.07f), CircleShape), contentAlignment = Alignment.Center) { IconSwap(icon, size = 22.dp) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = LocalTypography.current.bodyStrong)
                Text(summary, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
            }
            IconSwap(if (open) Icon.CHEVRON_UP else Icon.CHEVRON_DOWN, size = 16.dp, tint = RefluxColors.contentTertiary)
        }
    }
}

/** A setting with a few answers, the open one marked in words as well as by its look. */
@Composable
private fun <T> Choice(title: String, body: String?, options: List<Pair<T, String>>, chosen: T, onChoose: (T) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = LocalTypography.current.bodyStrong)
        body?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((value, label) in options) {
                val on = value == chosen
                Button(
                    label, { onChoose(value) }, Modifier.semantics { selected = on; stateDescription = if (on) "Chosen" else "" },
                    icon = if (on) Icon.CHECK else null, style = if (on) ButtonStyle.GLASS else ButtonStyle.QUIET,
                )
            }
        }
    }
}

/** One place in an ordered list of languages: the language there, or none. It opens to the languages Reflux can put in order. */
@Composable
private fun LanguageSlot(title: String, none: String, codes: List<String>, slot: Int, onChange: (List<String>) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val current = codes.getOrNull(slot)
    val name = ProfilePlayback.LANGUAGES.firstOrNull { it.first == current }?.second ?: current
    Option(Icon.AUDIO, title, name ?: none, Modifier.semantics { stateDescription = if (open) "Open" else "Closed" }) { open = !open }
    if (open) {
        val options = listOf<String?>(null) + ProfilePlayback.LANGUAGES.map { it.first }
        Choice(
            title, null, options.map { it to (ProfilePlayback.LANGUAGES.firstOrNull { l -> l.first == it }?.second ?: none) }, current,
        ) { picked ->
            // The place is filled, or emptied (which closes the gap); no language is in the list twice.
            val before = codes.toMutableList()
            if (picked == null) { if (slot < before.size) before.removeAt(slot) } else {
                before.remove(picked)
                before.add(slot.coerceAtMost(before.size), picked)
            }
            onChange(before.take(3))
            open = false
        }
    }
}

/** Languages and subtitles of the open profile (PROF-04): what a playback starts with, before the viewer changes it in the player. */
internal fun LazyListScope.playbackSettings(app: AppState) {
    item(key = "lang-audio-1") {
        LanguageSlot("First audio language", "The device's language", app.playbackLanguages.audio, 0) { app.setPlaybackLanguages(app.playbackLanguages.copy(audio = it)) }
    }
    item(key = "lang-audio-2") {
        if (app.playbackLanguages.audio.isNotEmpty()) LanguageSlot("Second audio language", "None", app.playbackLanguages.audio, 1) { app.setPlaybackLanguages(app.playbackLanguages.copy(audio = it)) }
    }
    item(key = "lang-subs-1") {
        LanguageSlot("Subtitle language", "Same as the audio languages", app.playbackLanguages.subtitles, 0) { app.setPlaybackLanguages(app.playbackLanguages.copy(subtitles = it)) }
    }
    item(key = "lang-subs-2") {
        if (app.playbackLanguages.subtitles.isNotEmpty()) LanguageSlot("Second subtitle language", "None", app.playbackLanguages.subtitles, 1) { app.setPlaybackLanguages(app.playbackLanguages.copy(subtitles = it)) }
    }
    item(key = "lang-when") {
        Choice(
            "When subtitles show", "Where the file has a subtitle in your language.",
            listOf(SubtitleMode.OFF to "Never", SubtitleMode.AUTO to "When the sound is foreign", SubtitleMode.FORCED_ONLY to "Only forced lines", SubtitleMode.ALWAYS to "Always"),
            app.playbackLanguages.mode,
        ) { app.setPlaybackLanguages(app.playbackLanguages.copy(mode = it)) }
    }
    item(key = "lang-captions") {
        SwitchRow("Captions for the hard of hearing", "Prefer them to plain subtitles where the file has both.", app.playbackLanguages.captions) {
            app.setPlaybackLanguages(app.playbackLanguages.copy(captions = !app.playbackLanguages.captions))
        }
    }
    item(key = "lang-reset") {
        if (!app.playbackLanguages.isDefault) Button("Use the device's languages", { app.setPlaybackLanguages(ProfilePlayback.DEFAULT) }, style = ButtonStyle.QUIET)
    }
}

/** How Reflux looks and moves for the open profile (PROF-05). The device's own request for more contrast or less motion always stands. */
internal fun LazyListScope.lookSettings(app: AppState) {
    item(key = "look-atmosphere") {
        SwitchRow("Media Atmosphere", "Let artwork tint the space around it, on Home and on a title's page.", app.mediaAtmosphere) { app.setMediaAtmosphere(!app.mediaAtmosphere) }
    }
    item(key = "look-contrast") {
        SwitchRow("More contrast", "Stronger edges and plainer surfaces for this profile, on top of the device's own choice.", app.profileMoreContrast) { app.setMoreContrast(!app.profileMoreContrast) }
    }
    item(key = "look-motion") {
        SwitchRow("Less motion", "Changes happen at once instead of travelling, for this profile, on top of the device's own choice.", app.profileLessMotion) { app.setLessMotion(!app.profileLessMotion) }
    }
    libraryPresentationSettings(app)
}

/** What the people of this device agree on: guests, who asks who is watching, who manages, and who sees which source. Only for a profile that manages. */
internal fun LazyListScope.sharedDeviceSettings(app: AppState) {
    item(key = "sh-guest") {
        SwitchRow("Guests", "Offer a Guest in Who's watching. A guest sees only the sources marked for guests, keeps nothing, and is sent to no server.", app.guestOffered) { app.setGuestOffered(!app.guestOffered) }
    }
    item(key = "sh-ask") {
        SwitchRow("Ask who is watching at start", "Otherwise Reflux opens the profile that was open last.", app.askWhoAtStart) { app.setAskWhoAtStart(!app.askWhoAtStart) }
    }
    val people = app.profilesByRecent
    if (people.size > 1) {
        item(key = "sh-managers-title") { Text("Who manages this device", Modifier.padding(top = 8.dp), style = LocalTypography.current.bodyStrong) }
        people.forEach { person ->
            item(key = "sh-manages/${person.id.value}") {
                SwitchRow(person.name, "May add sources, change this device's settings, and delete profiles.", person.manages) { app.setManages(person.id, !person.manages) }
            }
        }
        item(key = "sh-managers-note") {
            Text(
                "Managing is only as strong as the PIN on the profile: without one, anyone who opens it manages the device. Somebody always does.",
                style = LocalTypography.current.caption, color = RefluxColors.contentTertiary,
            )
        }
    }
    if (app.sharedList.isNotEmpty()) {
        item(key = "sh-guests-title") { Text("Sources guests see", Modifier.padding(top = 8.dp), style = LocalTypography.current.bodyStrong) }
        app.sharedList.forEach { source ->
            item(key = "sh-forguests/${source.id.value}") {
                SwitchRow(source.displayName, "Shown to a guest.", source.forGuests) { app.setSourceSeenByGuests(source.id, !source.forGuests) }
            }
        }
        if (people.size > 1) {
            people.forEach { person ->
                item(key = "sh-hidden-title/${person.id.value}") { Text("Sources ${person.name} sees", Modifier.padding(top = 8.dp), style = LocalTypography.current.bodyStrong) }
                app.sharedList.forEach { source ->
                    item(key = "sh-hidden/${person.id.value}/${source.id.value}") {
                        val hidden = source.id in app.hiddenFrom[person.id].orEmpty()
                        SwitchRow(source.displayName, if (hidden) "Hidden from ${person.name}." else "Shown to ${person.name}.", !hidden) { app.setSourceHiddenFrom(source.id, person.id, !hidden) }
                    }
                }
            }
        }
        item(key = "sh-sources-note") {
            Text(
                "Hiding is a choice of what each profile is shown on this device, not a protection of the files: a person with the device can still reach them, and a copy kept for offline is not encrypted.",
                style = LocalTypography.current.caption, color = RefluxColors.contentTertiary,
            )
        }
    }
}
