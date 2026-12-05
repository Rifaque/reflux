package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.reflux.core.profile.PinPolicy
import dev.reflux.design.MaterialRole
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.InputKind
import dev.reflux.ui.components.PanelReturn
import dev.reflux.ui.components.TextInput
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.pane
import dev.reflux.ui.components.rememberPanelReturn
import dev.reflux.ui.components.returnsFocus
import dev.reflux.ui.components.takesFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass

/**
 * The open profile's own settings, which one panel at a time opens in place: renaming, setting or removing its PIN,
 * clearing its watch history. Each panel gives focus back to the row that opened it when it closes.
 */
@Stable
internal class ProfileSettingsState(val nameReturn: PanelReturn, val pinReturn: PanelReturn, val clearReturn: PanelReturn) {
    var renaming by mutableStateOf(false)
    var settingPin by mutableStateOf(false)
    var removingPin by mutableStateOf(false)
    var clearing by mutableStateOf(false)

    fun closePin(app: AppState) {
        settingPin = false
        removingPin = false
        app.dismissPinRefusal()
        pinReturn.back()
    }
}

@Composable
internal fun rememberProfileSettings(): ProfileSettingsState {
    val name = rememberPanelReturn()
    val pin = rememberPanelReturn()
    val clear = rememberPanelReturn()
    return remember { ProfileSettingsState(name, pin, clear) }
}

/**
 * The open profile's settings on its Profile page, their one home (docs/product/NAVIGATION.md, section 1; RC 1 Part 2,
 * A): its name, its PIN, and its watch history on this device. What belongs to the device is in Settings.
 */
internal fun LazyListScope.profileSettings(app: AppState, state: ProfileSettingsState) {
    item(key = "profile-title") { Section(if (app.profilesShown) "${app.activeProfile?.name ?: "This profile"}'s settings" else "Your settings") }
    item(key = "name") {
        val profile = app.activeProfile
        if (state.renaming) {
            ClosesOnBack(app) { state.renaming = false; state.nameReturn.back() }
            var name by remember { mutableStateOf(profile?.name.orEmpty()) }
            Column(Modifier.fillMaxWidth().glass(MaterialRole.ELEVATED, Shapes.large).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TextInput(name, { name = it.take(40) }, "Name", Modifier.initialFocus().takesFocus(), last = true, onDone = { state.renaming = false; state.nameReturn.back(); app.renameProfile(name.trim()) })
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button("Save", { state.renaming = false; state.nameReturn.back(); app.renameProfile(name.trim()) }, style = ButtonStyle.PRIMARY, enabled = name.isNotBlank())
                    Button("Cancel", { state.renaming = false; state.nameReturn.back() }, style = ButtonStyle.QUIET)
                }
            }
        } else {
            Option(Icon.PROFILE, "Name", profile?.name ?: "", Modifier.returnsFocus(state.nameReturn)) { state.renaming = true }
        }
    }
    if (app.pinsAvailable) {
        item(key = "pin") {
            val profile = app.activeProfile
            // Changing or removing a PIN needs that PIN (B-049): an unlocked device is not a way to take a profile's
            // protection. Once it has gone, the panel closes by itself.
            LaunchedEffect(profile?.hasPin) { if (profile?.hasPin != true && state.removingPin) state.closePin(app) }
            when {
                state.settingPin -> PinPanel(app, { state.closePin(app) }) {
                    PinSetup(
                        changing = profile?.hasPin == true,
                        refused = app.pinRefused,
                        onSave = { current, pin ->
                            if (profile?.hasPin == true) app.setPin(pin, current).invokeOnCompletion { if (app.pinRefused == null) { state.settingPin = false; state.pinReturn.back() } }
                            else { state.settingPin = false; state.pinReturn.back(); app.setPin(pin) }
                        },
                        onCancel = { state.closePin(app) },
                    )
                }
                state.removingPin -> PinPanel(app, { state.closePin(app) }) {
                    RemovePin(profile?.name ?: "This profile", app.pinRefused, onRemove = { current -> app.removePin(current) }, onKeep = { state.closePin(app) })
                }
                profile?.hasPin == true -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Option(Icon.LOCK, "Change PIN", "This profile asks for its PIN when it is opened.", Modifier.returnsFocus(state.pinReturn)) { state.settingPin = true }
                    Option(Icon.LOCK, "Remove PIN", "Open this profile without a PIN. You'll need the current PIN.") { state.removingPin = true }
                }
                else -> Option(Icon.LOCK, "Add a PIN", "Ask for a ${PinPolicy.LENGTH}-digit PIN before this profile opens. It keeps your profile private on a shared device.", Modifier.returnsFocus(state.pinReturn)) { state.settingPin = true }
            }
        }
    }
    // Which of Home's rows this profile sees, and their order (RC 1 Part 2, L).
    item(key = "home-layout") {
        val back = dev.reflux.ui.components.rememberFocusReturn("profile/home-layout")
        Option(Icon.HOME, "Home", "Choose which rows Home shows, and their order", back.modifier) {
            back.leaving()
            app.navigator.open(dev.reflux.ui.state.Destination.HomeLayout)
        }
    }
    item(key = "clear") {
        if (state.clearing) {
            Confirm(
                app,
                "Clear watch history on this device?",
                "Reflux forgets what this profile watched and where it stopped, and Continue Watching starts empty. Nothing changes on your servers, which keep their own history, and your media, downloads, favorites, and other profiles stay as they are.",
                confirm = "Clear history",
                onConfirm = { state.clearing = false; state.clearReturn.back(); app.clearWatchHistory() },
                onCancel = { state.clearing = false; state.clearReturn.back() },
            )
        } else {
            Option(Icon.REFRESH, "Clear watch history", "Forget what this profile watched on this device. Your servers keep their own history.", Modifier.returnsFocus(state.clearReturn)) { state.clearing = true }
        }
    }
}

/** A PIN panel, which Back closes. */
@Composable
private fun PinPanel(app: AppState, close: () -> Unit, content: @Composable () -> Unit) {
    ClosesOnBack(app, close)
    content()
}

/**
 * A new PIN, entered twice so a slip of the finger does not lock the viewer out. Replacing one ([changing]) asks for the
 * current PIN first (B-049); [refused] says why the last one given was not accepted.
 */
@Composable
private fun PinSetup(changing: Boolean, refused: dev.reflux.ui.state.PinRefusal?, onSave: (current: String?, next: String) -> Unit, onCancel: () -> Unit) {
    var current by remember(refused?.attempt) { mutableStateOf("") }
    var first by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    val ready = PinPolicy.valid(first) && first == second && (!changing || PinPolicy.valid(current))
    val mismatch = second.length == PinPolicy.LENGTH && first != second
    Column(Modifier.fillMaxWidth().glass(MaterialRole.ELEVATED, Shapes.large).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (changing) {
                TextInput(current, { current = it.filter(Char::isDigit).take(PinPolicy.LENGTH) }, "Current PIN", Modifier.widthIn(max = 220.dp).initialFocus().takesFocus(), kind = InputKind.PIN, error = refused != null)
            }
            TextInput(first, { first = it.filter(Char::isDigit).take(PinPolicy.LENGTH) }, "New PIN", Modifier.widthIn(max = 220.dp).then(if (changing) Modifier else Modifier.initialFocus().takesFocus()), kind = InputKind.PIN)
            TextInput(second, { second = it.filter(Char::isDigit).take(PinPolicy.LENGTH) }, "Again", Modifier.widthIn(max = 220.dp), kind = InputKind.PIN, last = true, error = mismatch, onDone = { if (ready) onSave(current.takeIf { changing }, first) })
        }
        refused?.problem?.let { Text(it, Modifier.announces(it), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary) }
        if (mismatch) Text("The two don't match.", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
        Text(
            "Forgetting it can't be undone by Reflux: another profile can delete this one, and with it what it kept on this device.",
            style = LocalTypography.current.caption,
            color = RefluxColors.contentTertiary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button("Save PIN", { onSave(current.takeIf { changing }, first) }, style = ButtonStyle.PRIMARY, enabled = ready)
            Button("Cancel", onCancel, style = ButtonStyle.QUIET)
        }
    }
}

/**
 * Removing the open profile's PIN (B-049): what it means, said plainly; the current PIN, without which nothing changes;
 * and the safe answer first. A wrong PIN counts as a try, as opening the profile does.
 */
@Composable
private fun RemovePin(name: String, refused: dev.reflux.ui.state.PinRefusal?, onRemove: (String) -> Unit, onKeep: () -> Unit) {
    var current by remember(refused?.attempt) { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().glass(MaterialRole.ELEVATED, Shapes.large).padding(16.dp).pane("Remove PIN", onKeep), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Remove $name's PIN?", Modifier.heading(), style = LocalTypography.current.bodyStrong)
        Text(
            "$name will open without a PIN. Anyone using this device can then see its watch history, favorites, and downloads, and use its server sign-ins. Its history and settings stay as they are.",
            style = LocalTypography.current.caption,
            color = RefluxColors.contentSecondary,
        )
        TextInput(
            current, { current = it.filter(Char::isDigit).take(PinPolicy.LENGTH) }, "Current PIN", Modifier.widthIn(max = 220.dp),
            kind = InputKind.PIN, last = true, error = refused != null, onDone = { if (PinPolicy.valid(current)) onRemove(current) },
        )
        refused?.problem?.let { Text(it, Modifier.announces(it), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary) }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button("Keep PIN", onKeep, Modifier.initialFocus().takesFocus(), style = ButtonStyle.QUIET)
            Button("Remove PIN", { onRemove(current) }, style = ButtonStyle.GLASS, enabled = PinPolicy.valid(current))
        }
    }
}
