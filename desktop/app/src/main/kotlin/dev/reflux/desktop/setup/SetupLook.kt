package dev.reflux.desktop.setup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * What the Windows setup looks like (`packaging/windows/look.iss` and `pages.iss`), drawn by Compose for Linux. Its units are
 * dp here, one for one: the page is 745 x 540. Colours and lengths are those files' own; change one, and change the other.
 */
internal object SetupLook {
    val page = Color(0xFF0A0A0B)
    val surface = Color(0xFF1D1D20)
    val primary = Color(0xFFF5F5F6)
    val secondary = Color(0xFFB2B2B8)
    val tertiary = Color(0xFF85858C)
    val error = Color(0xFFF08080)

    /** The light behind the mark, as `tools/brand/make-installer-assets.py` paints it. */
    val light = Color(0xFF2C2C33)

    /** Selawik: Microsoft's open face with Segoe UI's own widths, which itself may not be redistributed (SIL OFL 1.1, beside it). */
    private val face = FontFamily(
        Font("dev/reflux/desktop/setup/selawk.ttf", FontWeight.Normal),
        Font("dev/reflux/desktop/setup/selawksb.ttf", FontWeight.SemiBold),
    )

    /** [points] as Windows counts them, at Segoe UI's line height. */
    fun type(points: Int, color: Color, strong: Boolean = false) = TextStyle(
        color = color, fontFamily = face, fontWeight = if (strong) FontWeight.SemiBold else FontWeight.Normal,
        fontSize = (points * 4 / 3f).sp, lineHeight = 1.33.em,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
}

/** Whether the keyboard was used last: the ring round what has the focus is for it, as on Windows. */
internal val LocalKeyboardUsed = staticCompositionLocalOf { false }

@Composable
internal fun Words(text: String, points: Int, color: Color, modifier: Modifier = Modifier, strong: Boolean = false) =
    BasicText(text, modifier, SetupLook.type(points, color, strong))

/** A rounded rectangle [inset] into the control, its corners [radius], or fully round. */
private fun Modifier.plate(color: Color, inset: Dp, radius: Dp? = null) = drawBehind {
    val edge = inset.toPx()
    val inner = Size(size.width - edge * 2, size.height - edge * 2)
    drawRoundRect(color, Offset(edge, edge), inner, CornerRadius(radius?.toPx() ?: (inner.height / 2)))
}

/** A button: [main] is the filled one, what the page is for. Its outer three units are room for the ring. */
@Composable
internal fun SetupButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, main: Boolean = false) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val over by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val ring = focused && LocalKeyboardUsed.current
    val fill = when {
        main && pressed -> SetupLook.primary.copy(alpha = 0xCC / 255f)
        main && (over || ring) -> SetupLook.primary
        main -> SetupLook.primary.copy(alpha = 0xE6 / 255f)
        pressed -> Color(0x38FFFFFF)
        over || ring -> Color(0x24FFFFFF)
        else -> Color(0x14FFFFFF)
    }
    Box(
        modifier.height(46.dp).widthIn(min = 96.dp)
            .then(if (ring) Modifier.plate(Color.White, 0.dp).plate(SetupLook.page, 2.dp) else Modifier)
            .plate(fill, if (ring) 4.dp else 3.dp)
            .clickable(source, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 26.dp),
        Alignment.Center,
    ) { BasicText(label, style = SetupLook.type(10, if (main) SetupLook.page else SetupLook.primary, strong = true), maxLines = 1) }
}

@Composable
internal fun SetupSwitch(label: String, on: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    val over by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val ring = focused && LocalKeyboardUsed.current
    Row(
        modifier.offset(x = (-4).dp).heightIn(min = 34.dp).toggleable(on, source, indication = null, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(46.dp, 30.dp).then(if (ring) Modifier.plate(Color.White, 0.dp).plate(SetupLook.page, 2.dp) else Modifier).drawBehind {
            val unit = 1.dp.toPx()
            val track = Size(38 * unit, 22 * unit)
            val knob = 8 * unit
            drawRoundRect(if (on) SetupLook.primary else if (over) Color(0x38FFFFFF) else Color(0x24FFFFFF), Offset(4 * unit, 4 * unit), track, CornerRadius(track.height / 2))
            drawCircle(if (on) SetupLook.page else SetupLook.secondary, knob, Offset(if (on) 31 * unit else 15 * unit, 15 * unit))
        })
        Words(label, 10, SetupLook.primary, Modifier.padding(start = 10.dp))
    }
}

/** The folder's field. [name] is what it is called where names are read out. */
@Composable
internal fun SetupField(value: String, onChange: (String) -> Unit, name: String, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    BasicTextField(
        value, onChange,
        modifier.height(44.dp).semantics { contentDescription = name },
        textStyle = SetupLook.type(10, SetupLook.primary), singleLine = true, cursorBrush = SolidColor(SetupLook.primary), interactionSource = source,
    ) { inner ->
        Box(
            Modifier.plate(if (focused) SetupLook.primary else Color(0x24FFFFFF), 0.dp, 12.dp)
                .then(if (focused) Modifier else Modifier.plate(SetupLook.page, 0.5.dp, 11.5.dp))
                .plate(SetupLook.surface, 1.5.dp, 10.5.dp).padding(horizontal = 16.dp),
            Alignment.CenterStart,
        ) { inner() }
    }
}

/** A command to read and to copy: whole, on as many lines as it needs. */
@Composable
internal fun SetupCommandLine(text: String, modifier: Modifier = Modifier) = Box(
    modifier.heightIn(min = 44.dp).plate(SetupLook.surface, 0.dp, 12.dp).padding(horizontal = 16.dp, vertical = 11.dp), Alignment.CenterStart,
) { BasicText(text, style = SetupLook.type(10, SetupLook.primary).copy(fontFamily = FontFamily.Monospace)) }

@Composable
internal fun SetupProgress(done: Float, modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxWidth().height(8.dp).semantics { progressBarRangeInfo = ProgressBarRangeInfo(done, 0f..1f) }.drawBehind {
            val round = CornerRadius(size.height / 2)
            drawRoundRect(Color(0x24FFFFFF), cornerRadius = round)
            if (done > 0f) drawRoundRect(SetupLook.primary, size = Size((size.width * done.coerceAtMost(1f)).coerceAtLeast(size.height), size.height), cornerRadius = round)
        },
    )
}
