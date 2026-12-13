package dev.reflux.ui.components

import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Shapes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import dev.reflux.design.Motion
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.stateDescription
import dev.reflux.ui.theme.MotionPolicy
import kotlinx.coroutines.delay

/** What a field holds (`dev.reflux.ui.state.InputKind`), named here where fields are built. */
typealias InputKind = dev.reflux.ui.state.InputKind

/**
 * A labelled, single-line field. It is quiet until it has focus, when its edge lights up in white; a field
 * the last problem was about has a red edge until it changes. Its height follows the layout's target size,
 * so it is as easy to reach with a remote as a button is.
 *
 * Every field reports its own focus ([textEntry]), so keys are never taken for shortcuts while it has it, and a
 * controller or a remote types into it on the Reflux keyboard.
 *
 * What is wrong is said under the field, in words, and heard with its name (UX-06, UX-07). [problem] is what the form found;
 * [check] is asked as the field is left, once something was typed into it, and never at the first letter. Typing takes either
 * away. Each time [refusals] grows with a [problem] the field shakes, at most three swings, and takes focus again.
 *
 * @param onFocus reports when the field gains and loses focus, for a screen that needs to know.
 * @param onDone what the keyboard's action key does: go on to the next field, or submit.
 */
@Composable
fun TextInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    /** For the field itself rather than the label and field together: where focus goes from it, for one. */
    fieldModifier: Modifier = Modifier,
    kind: InputKind = InputKind.NAME,
    placeholder: String? = null,
    last: Boolean = false,
    problem: String? = null,
    refusals: Int = 0,
    check: ((String) -> String?)? = null,
    /** Said beside the label: the form cannot be sent without it. */
    required: Boolean = false,
    enabled: Boolean = true,
    onFocus: (Boolean) -> Unit = {},
    onDone: () -> Unit = {},
) {
    val layout = LocalLayout.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val lit by animateFloatAsState(if (focused) 1f else 0f, Motion.focusChange.tween())
    val shape = Shapes.medium
    // The label is part of the field: touching or clicking it is touching the field.
    val field = remember { FocusRequester() }
    // Answered by typing: what was wrong was about what was there before.
    var answered by remember(problem, refusals) { mutableStateOf(false) }
    var found by remember { mutableStateOf<String?>(null) }
    var typed by remember { mutableStateOf(false) }
    val wrong = problem.takeUnless { answered } ?: found
    val error = wrong != null
    val written = { next: String ->
        if (next != value) {
            answered = true
            found = null
            typed = true
        }
        onValueChange(next)
    }
    val shake = remember { Animatable(1f) }
    val seen = remember { intArrayOf(refusals) }
    LaunchedEffect(refusals) {
        val again = refusals > seen[0] && problem != null
        seen[0] = refusals
        if (!again) return@LaunchedEffect
        runCatching { field.requestFocus() }
        if (!MotionPolicy.reduced) {
            shake.snapTo(0f)
            shake.animateTo(1f, Motion.shake(layout.formFactor).spec.tween())
        }
    }
    val secret = kind == InputKind.SECRET
    var revealed by remember { mutableStateOf(false) }
    // A password that was shown hides again by itself (UX-16), and with it a sign-in that has been sent.
    LaunchedEffect(revealed, value, enabled) {
        if (!revealed) return@LaunchedEffect
        if (enabled) delay(REVEALED_MS)
        revealed = false
    }
    Column(modifier.fillMaxWidth().graphicsLayer { translationX = Motion.shake(layout.formFactor).at(shake.value) * density }) {
        Row(
            // The field below is named after it: said once, there.
            Modifier.padding(bottom = 6.dp).clearAndSetSemantics { }.pointerInput(enabled) { detectTapGestures { if (enabled) runCatching { field.requestFocus() } } },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(label, Modifier.weight(1f, fill = false), style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary, maxLines = 1)
            if (required) Text("Required", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
        }
        val self = remember { Any() }
        val (shown, change) = rememberFieldValue(self, value, written)
        Box {
        BasicTextField(
            value = shown,
            onValueChange = change,
            modifier = fieldModifier.focusRequester(field).textEntry(value, written, label, kind, onDone, self)
                .fillMaxWidth().semantics {
                    contentDescription = label
                    if (wrong != null) error(wrong)
                    if (required && wrong == null) stateDescription = "Required"
                }.onFocusChanged {
                    if (!it.isFocused && typed) {
                        typed = false
                        if (problem == null || answered) found = check?.invoke(value)
                    }
                    onFocus(it.isFocused)
                },
            enabled = enabled,
            singleLine = true,
            interactionSource = interaction,
            textStyle = LocalTypography.current.body.copy(color = if (enabled) RefluxColors.contentPrimary else RefluxColors.contentTertiary),
            cursorBrush = SolidColor(RefluxColors.contentPrimary),
            visualTransformation = if ((secret && !revealed) || kind == InputKind.PIN) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = when (kind) {
                    InputKind.ADDRESS -> KeyboardType.Uri
                    InputKind.NAME, InputKind.SEARCH -> KeyboardType.Text
                    InputKind.SECRET -> KeyboardType.Password
                    InputKind.PIN -> KeyboardType.NumberPassword
                },
                imeAction = if (last) ImeAction.Done else ImeAction.Next,
                showKeyboardOnFocus = showsKeyboardOnFocus(),
            ),
            keyboardActions = KeyboardActions(onNext = { onDone() }, onDone = { onDone() }),
            decorationBox = { inner ->
                val edge = when {
                    error -> RefluxColors.error
                    // What cannot be typed into is flatter than what can, by its plate and its words, not by color alone (UX-16).
                    !enabled -> States.layer(0.05f)
                    else -> States.layer(0.12f + 0.58f * lit)
                }
                Box(
                    Modifier.fillMaxWidth().heightIn(min = maxOf(48f, layout.minTargetDp).dp).clip(shape)
                        .background(States.layer(if (enabled) 0.06f + 0.05f * lit else 0.025f))
                        .border(if (focused || error) 1.5.dp else 1.dp, edge, shape)
                        .padding(start = 16.dp, end = if (secret) maxOf(48f, layout.minTargetDp).dp else 16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(placeholder, style = LocalTypography.current.body, color = RefluxColors.contentTertiary, maxLines = 1)
                    }
                    inner()
                }
            },
        )
            // Never for a PIN: four digits shown are four digits read over a shoulder.
            if (secret) {
                IconButton(
                    if (revealed) Icon.EYE_OFF else Icon.EYE, if (revealed) "Hide password" else "Show password", { revealed = !revealed },
                    Modifier.align(Alignment.CenterEnd), tint = RefluxColors.contentSecondary, drawn = 36.dp, enabled = enabled && (value.isNotEmpty() || revealed),
                )
            }
        }
        // Always there, so that it is heard as it changes. A field checked as it is left keeps a line for what it may say: the press
        // that left it is often on the button below, which must not move from under it.
        Box(Modifier.fillMaxWidth().announces(wrong)) {
            if (wrong == null && check != null) Text(" ", Modifier.padding(top = 6.dp), style = LocalTypography.current.caption)
            if (wrong != null) Text(wrong, Modifier.padding(top = 6.dp), style = LocalTypography.current.caption, color = RefluxColors.error)
        }
    }
}

/** How long a password stays readable after it was shown or last changed. */
internal const val REVEALED_MS = 8_000L
