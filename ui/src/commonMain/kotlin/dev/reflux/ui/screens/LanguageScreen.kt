package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import dev.reflux.core.playback.ProfilePlayback
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.readable
import dev.reflux.ui.state.AppState
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text

/** As many languages as a profile puts in order: further ones would hardly ever be reached. */
internal const val LANGUAGES_AT_MOST = 3

internal fun languageName(code: String): String = ProfilePlayback.LANGUAGES.firstOrNull { it.first == code }?.second ?: code.uppercase()

/** Languages in the order they are looked for: "English, then Japanese". */
internal fun languageOrder(codes: List<String>, none: String): String = if (codes.isEmpty()) none else codes.joinToString(", then ") { languageName(it) }

/** [codes] with [code] last in them, or without it if it was there. */
internal fun toggled(codes: List<String>, code: String): List<String> = if (code in codes) codes - code else if (codes.size < LANGUAGES_AT_MOST) codes + code else codes

/**
 * The languages of the sound, or of the [subtitles] (PROF-04): those chosen, in their order, and every language there is to choose, by
 * name. Choosing one puts it last; choosing it again takes it out.
 */
@Composable
internal fun LanguageScreen(app: AppState, subtitles: Boolean) {
    val languages = app.playbackLanguages
    val codes = if (subtitles) languages.subtitles else languages.audio
    fun change(next: List<String>) = app.setPlaybackLanguages(if (subtitles) languages.copy(subtitles = next) else languages.copy(audio = next))
    Page {
        item(key = "heading") {
            Heading(
                if (subtitles) "Subtitle languages" else "Audio languages",
                if (subtitles) "Reflux shows the first of these a film or an episode has subtitles in. You can always choose others in the player."
                else "Reflux plays the first of these a film or an episode has sound in. You can always choose another in the player.",
            )
        }
        item(key = "chosen") {
            SettingCard("In this order") {
                if (codes.isEmpty()) {
                    Text(
                        if (subtitles) "Same as the audio languages. Choose one below to change that." else "The device's languages. Choose one below to change that.",
                        Modifier.fillMaxWidth().readable(Shapes.medium).padding(horizontal = 14.dp, vertical = 11.dp), color = RefluxColors.contentSecondary,
                    )
                }
                codes.forEachIndexed { at, code ->
                    val name = languageName(code)
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 14.dp, end = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(26.dp).background(States.layer(0.1f), CircleShape), contentAlignment = Alignment.Center) { Text("${at + 1}", style = LocalTypography.current.captionStrong, figures = true) }
                        Text(name, Modifier.weight(1f).padding(start = 6.dp), style = LocalTypography.current.bodyStrong)
                        if (codes.size > 1) {
                            fun moved(by: Int) = change(codes.toMutableList().apply { add(at + by, removeAt(at)) })
                            // Both stay where they are at either end, so that a press too many does not meet another button.
                            IconButton(Icon.CHEVRON_UP, "Move $name up", { moved(-1) }, size = 40.dp, iconSize = 16.dp, enabled = at > 0)
                            IconButton(Icon.CHEVRON_DOWN, "Move $name down", { moved(1) }, size = 40.dp, iconSize = 16.dp, enabled = at < codes.lastIndex)
                        }
                    }
                }
            }
        }
        item(key = "all") {
            SettingCard("Languages") {
                if (codes.size >= LANGUAGES_AT_MOST) {
                    Text("$LANGUAGES_AT_MOST at most. Take one out to choose another.", Modifier.padding(horizontal = 14.dp, vertical = 6.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
                }
                ProfilePlayback.LANGUAGES.sortedBy { it.second }.forEachIndexed { at, (code, name) ->
                    val place = codes.indexOf(code)
                    LanguageRow(name, place, codes.size < LANGUAGES_AT_MOST, if (at == 0) Modifier.initialFocus() else Modifier) { change(toggled(codes, code)) }
                }
            }
        }
    }
}

@Composable
private fun LanguageRow(name: String, place: Int, room: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val on = place >= 0
    // Not switched off when there is no room: a remote's focus would jump over it, and the card says why nothing is added.
    Pressable(
        onClick, modifier.fillMaxWidth().semantics { toggleableState = ToggleableState(on); if (on) stateDescription = "Chosen, number ${place + 1}" else if (!room) stateDescription = "$LANGUAGES_AT_MOST are chosen already" },
        Shapes.medium, lift = 0f, role = Role.Checkbox,
    ) { _, pointed ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (pointed) 0.07f else 0f)).heightIn(min = 44.dp).padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(name, Modifier.weight(1f), style = LocalTypography.current.bodyStrong, color = if (on) RefluxColors.contentPrimary else if (room) RefluxColors.contentSecondary else RefluxColors.contentTertiary)
            if (on) Icon(Icon.CHECK, size = 18.dp)
        }
    }
}
