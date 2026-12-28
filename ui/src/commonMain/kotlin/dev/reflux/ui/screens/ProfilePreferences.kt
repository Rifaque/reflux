package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.reflux.core.playback.ProfilePlayback
import dev.reflux.core.playback.SubtitleMode
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.readable
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.SettingsCategory
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.Text

// What belongs to one profile beyond its name and PIN (PROF-04, PROF-05), and what the people of a device share out (PROF-01,
// PROF-02, PROF-10). Their places in Settings are in docs/product/SETTINGS.md.

/** A setting with a few answers, the open one marked in words as well as by its look. */
@Composable
private fun <T> Choice(title: String, body: String?, options: List<Pair<T, String>>, chosen: T, modifier: Modifier = Modifier, onChoose: (T) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = LocalTypography.current.bodyStrong)
        body?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((value, label) in options) {
                val on = value == chosen
                Button(
                    label, { onChoose(value) }, (if (on) modifier else Modifier).semantics { selected = on; stateDescription = if (on) "Chosen" else "" },
                    icon = if (on) Icon.CHECK else null, style = if (on) ButtonStyle.GLASS else ButtonStyle.QUIET,
                )
            }
        }
    }
}

/** The languages a playback starts with, before the viewer changes them in the player (PROF-04): the sound's under Audio, the subtitles' under Subtitles. */
internal fun languageSettings(app: AppState): List<Setting> = buildList {
    val heard = "language audio dub spoken original first second"
    val read = "language subtitle captions first second"
    // One row for each, which leads to the page they are put in order on. The second place is found by its name too, on the same page.
    fun row(key: String, title: String, subtitles: Boolean, onPage: Boolean, says: String) =
        add(Setting(key, title, if (subtitles) read else heard, if (subtitles) SettingsCategory.SUBTITLES else SettingsCategory.AUDIO, SettingScope.PROFILE, onPage, group = "languages") { modifier ->
            val back = rememberFocusReturn("settings/$key")
            Option(if (subtitles) Icon.SUBTITLES else Icon.AUDIO, title, says, modifier.then(back.modifier)) { back.leaving(); app.navigator.open(Destination.Languages(subtitles)) }
        })
    val chosen = app.playbackLanguages
    row("lang-audio-1", "Audio languages", subtitles = false, onPage = true, languageOrder(chosen.audio, "The device's languages"))
    if (chosen.audio.isNotEmpty()) row("lang-audio-2", "Second audio language", subtitles = false, onPage = false, chosen.audio.getOrNull(1)?.let(::languageName) ?: "None")
    row("lang-subs-1", "Subtitle languages", subtitles = true, onPage = true, languageOrder(chosen.subtitles, "Same as the audio languages"))
    if (chosen.subtitles.isNotEmpty()) row("lang-subs-2", "Second subtitle language", subtitles = true, onPage = false, chosen.subtitles.getOrNull(1)?.let(::languageName) ?: "None")
    add(Setting("lang-when", "When subtitles show", "subtitles never always forced foreign off on", SettingsCategory.SUBTITLES, SettingScope.PROFILE, group = "showing") { modifier ->
        Choice(
            "When subtitles show", "Where the file has a subtitle in your language.",
            listOf(SubtitleMode.OFF to "Never", SubtitleMode.AUTO to "When the sound is foreign", SubtitleMode.FORCED_ONLY to "Only forced lines", SubtitleMode.ALWAYS to "Always"),
            app.playbackLanguages.mode, modifier,
        ) { app.setPlaybackLanguages(app.playbackLanguages.copy(mode = it)) }
    })
    add(Setting("lang-captions", "Captions for the hard of hearing", "subtitles sdh deaf accessibility", SettingsCategory.SUBTITLES, SettingScope.PROFILE, group = "showing") { modifier ->
        SwitchRow("Captions for the hard of hearing", "Prefer them to plain subtitles where the file has both.", app.playbackLanguages.captions, modifier) {
            app.setPlaybackLanguages(app.playbackLanguages.copy(captions = !app.playbackLanguages.captions))
        }
    })
    add(Setting("subtitles", "Subtitle appearance", "captions text size color background font", SettingsCategory.SUBTITLES, SettingScope.PROFILE, group = "showing") { modifier ->
        // Set where it can be seen on a picture: told, not led to.
        Column(modifier.fillMaxWidth().readable(Shapes.medium).semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp, vertical = 11.dp)) {
            Text("Subtitle appearance", style = LocalTypography.current.bodyStrong)
            Text("In the player, under Subtitles, while something plays: size, color, background, and place, seen on the picture as you choose.", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
        }
    })
    if (!app.playbackLanguages.isDefault) add(Setting("lang-reset", "Use the device's languages", "reset languages default", SettingsCategory.AUDIO, SettingScope.PROFILE, group = "languages") { modifier ->
Option(Icon.REFRESH, "Use the device's languages", "For sound and subtitles, and when subtitles show. Forgets what is chosen here.", modifier) { app.setPlaybackLanguages(ProfilePlayback.DEFAULT) }
    })
}

/** How Reflux looks and moves for the open profile (PROF-05). The device's own request for more contrast or less motion always stands. */
internal fun lookSettings(app: AppState): List<Setting> = listOf(
    Setting("look-presentation", "Library", "poster posters size cards wide captions titles open on start page grid", SettingsCategory.APPEARANCE, SettingScope.PROFILE) { modifier -> LibraryPresentationChoices(app, modifier) },
    Setting("atmosphere", "Media Atmosphere", "color colour tint background theme artwork glow", SettingsCategory.APPEARANCE, SettingScope.PROFILE, group = "look") { modifier ->
        SwitchRow("Media Atmosphere", "Let artwork tint the space around it, on Home and on a title's page.", app.mediaAtmosphere, modifier) { app.setMediaAtmosphere(!app.mediaAtmosphere) }
    },
    Setting("look-contrast", "More contrast", "accessibility edges readable", SettingsCategory.APPEARANCE, SettingScope.PROFILE, group = "look") { modifier ->
        SwitchRow("More contrast", "Stronger edges and plainer surfaces for this profile, on top of the device's own choice.", app.profileMoreContrast, modifier) { app.setMoreContrast(!app.profileMoreContrast) }
    },
    Setting("look-motion", "Less motion", "accessibility animation reduce still", SettingsCategory.APPEARANCE, SettingScope.PROFILE, group = "look") { modifier ->
        SwitchRow("Less motion", "Changes happen at once instead of travelling, for this profile, on top of the device's own choice.", app.profileLessMotion, modifier) { app.setLessMotion(!app.profileLessMotion) }
    },
)

/** What the people of this device agree on: guests, who asks who is watching, who manages, and who sees which source: Settings, Privacy. */
internal fun sharedDeviceSettings(app: AppState): List<Setting> = buildList {
    val people = app.profilesByRecent
    val shared = "guest shared family people profiles"
    add(Setting("guests", "Guests", "$shared visitor", SettingsCategory.PRIVACY, SettingScope.DEVICE, group = "people", groupTitle = "People") { modifier ->
        SwitchRow("Guests", "Offer a Guest in Who's watching. A guest sees only the sources marked for guests, keeps nothing, and is sent to no server.", app.guestOffered, modifier) { app.setGuestOffered(!app.guestOffered) }
    })
    add(Setting("ask-at-start", "Ask who is watching at start", "$shared who profile start open", SettingsCategory.PRIVACY, SettingScope.DEVICE, group = "people") { modifier ->
        SwitchRow("Ask who is watching at start", "Otherwise Reflux opens the profile that was open last.", app.askWhoAtStart, modifier) { app.setAskWhoAtStart(!app.askWhoAtStart) }
    })
    if (people.size > 1) add(Setting("managers", "Who manages this device", "$shared manage admin rights parental", SettingsCategory.PRIVACY, SettingScope.DEVICE, group = "people") { modifier ->
        Several("Who manages this device", "Managing is only as strong as the PIN on the profile: without one, anyone who opens it manages the device. Somebody always does.") {
            people.forEachIndexed { at, person ->
                SwitchRow(person.name, "May add sources, change this device's settings, and delete profiles.", person.manages, if (at == 0) modifier else Modifier) { app.setManages(person.id, !person.manages) }
            }
        }
    })
    if (app.sharedList.isEmpty()) return@buildList
    add(Setting("source-guests", "Sources guests see", "$shared hide show source", SettingsCategory.PRIVACY, SettingScope.DEVICE, group = "sight", groupTitle = "Who sees which source") { modifier ->
        Several("Sources guests see", null) {
            app.sharedList.forEachIndexed { at, source ->
                SwitchRow(source.displayName, if (source.forGuests) "Shown to a guest." else "Hidden from a guest.", source.forGuests, if (at == 0) modifier else Modifier) { app.setSourceSeenByGuests(source.id, !source.forGuests) }
            }
        }
    })
    if (people.size > 1) add(Setting("source-sight", "Sources each profile sees", "$shared hide show source kids children parental", SettingsCategory.PRIVACY, SettingScope.DEVICE, group = "sight", groupTitle = "Who sees which source") { modifier ->
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            people.forEachIndexed { row, person ->
                Several("Sources ${person.name} sees", null) {
                    app.sharedList.forEachIndexed { at, source ->
                        val hidden = source.id in app.hiddenFrom[person.id].orEmpty()
                        SwitchRow(source.displayName, if (hidden) "Hidden from ${person.name}." else "Shown to ${person.name}.", !hidden, if (row == 0 && at == 0) modifier else Modifier) { app.setSourceHiddenFrom(source.id, person.id, !hidden) }
                    }
                }
            }
            Text(
                "Hiding is a choice of what each profile is shown on this device, not a protection of the files: a person with the device can still reach them, and a copy kept for offline is not encrypted.",
                Modifier.padding(horizontal = 14.dp).padding(bottom = 8.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary,
            )
        }
    })
}

/** Several switches that answer one question, under it. */
@Composable
private fun Several(title: String, note: String?, content: @Composable () -> Unit) {
    Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, Modifier.padding(horizontal = 14.dp).padding(bottom = 4.dp).heading(), style = LocalTypography.current.bodyStrong)
        content()
        note?.let { Text(it, Modifier.padding(horizontal = 14.dp, vertical = 6.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary) }
    }
}
