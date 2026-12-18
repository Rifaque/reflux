package dev.reflux.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import dev.reflux.library.PinIcon

/**
 * The marks a viewer can give a pinned place (D-83), on the icon set's 24-unit grid and in its stroke, so a pin with its own
 * mark sits in the navigation as any destination does.
 */
internal val PinIcon.icon: Icon get() = when (this) {
    PinIcon.FILM -> Icon.MARK_FILM
    PinIcon.TV -> Icon.MARK_TV
    PinIcon.STAR -> Icon.MARK_STAR
    PinIcon.HEART -> Icon.HEART
    PinIcon.FAMILY -> Icon.MARK_FAMILY
    PinIcon.KIDS -> Icon.MARK_KIDS
    PinIcon.MUSIC -> Icon.MARK_MUSIC
    PinIcon.ANIME -> Icon.MARK_ANIME
    PinIcon.DOCUMENTARY -> Icon.MARK_DOCUMENTARY
    PinIcon.SPORT -> Icon.MARK_SPORT
    PinIcon.ARCHIVE -> Icon.MARK_ARCHIVE
    PinIcon.TRAVEL -> Icon.MARK_TRAVEL
}

private val markLine = Stroke(width = 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun DrawScope.mark(color: Color, build: Path.() -> Unit) = drawPath(Path().apply(build), color, style = markLine)

/** Draws one of the pin marks; called by [Icon] for the `MARK_` entries. */
internal fun DrawScope.drawPinMark(icon: Icon, color: Color) {
    when (icon) {
        Icon.MARK_FILM -> mark(color) {
            addRoundRect(androidx.compose.ui.geometry.RoundRect(Rect(Offset(4f, 9f), Size(16f, 11f)), androidx.compose.ui.geometry.CornerRadius(1.5f)))
            moveTo(4f, 9f); lineTo(19f, 4.5f)
            moveTo(8.5f, 7.7f); lineTo(10.5f, 10.5f); moveTo(13.5f, 6.2f); lineTo(15.5f, 9f)
        }
        Icon.MARK_TV -> mark(color) {
            addRoundRect(androidx.compose.ui.geometry.RoundRect(Rect(Offset(3.5f, 6f), Size(17f, 11f)), androidx.compose.ui.geometry.CornerRadius(2f)))
            moveTo(9f, 20f); lineTo(15f, 20f); moveTo(9f, 3f); lineTo(12f, 6f); lineTo(15f, 3f)
        }
        Icon.MARK_STAR -> mark(color) {
            val points = (0 until 10).map { index ->
                val angle = Math.toRadians(-90.0 + index * 36.0)
                val radius = if (index % 2 == 0) 8.5f else 3.8f
                Offset(12f + radius * kotlin.math.cos(angle).toFloat(), 12.6f + radius * kotlin.math.sin(angle).toFloat())
            }
            moveTo(points[0].x, points[0].y); points.drop(1).forEach { lineTo(it.x, it.y) }; close()
        }
        Icon.MARK_FAMILY -> mark(color) {
            addOval(Rect(Offset(5f, 4.5f), Size(5f, 5f))); addOval(Rect(Offset(14f, 6.5f), Size(4f, 4f)))
            moveTo(3.5f, 19.5f); cubicTo(3.5f, 14.5f, 11.5f, 14.5f, 11.5f, 19.5f)
            moveTo(12.5f, 19.5f); cubicTo(12.5f, 15.5f, 19.5f, 15.5f, 19.5f, 19.5f)
        }
        Icon.MARK_KIDS -> mark(color) {
            addOval(Rect(Offset(7f, 3.5f), Size(10f, 11.5f)))
            moveTo(12f, 15f); lineTo(11f, 16.5f); lineTo(13f, 16.5f); close()
            moveTo(12f, 16.5f); cubicTo(10f, 18f, 14f, 19f, 12f, 21f)
        }
        Icon.MARK_MUSIC -> mark(color) {
            addOval(Rect(Offset(4.5f, 14.5f), Size(5f, 4.5f))); addOval(Rect(Offset(14.5f, 12.5f), Size(5f, 4.5f)))
            moveTo(9.5f, 16.7f); lineTo(9.5f, 6f); lineTo(19.5f, 4f); lineTo(19.5f, 14.7f); moveTo(9.5f, 9f); lineTo(19.5f, 7f)
        }
        Icon.MARK_ANIME -> mark(color) {
            moveTo(12f, 3.5f); cubicTo(12.6f, 9.4f, 14.6f, 11.4f, 20.5f, 12f); cubicTo(14.6f, 12.6f, 12.6f, 14.6f, 12f, 20.5f)
            cubicTo(11.4f, 14.6f, 9.4f, 12.6f, 3.5f, 12f); cubicTo(9.4f, 11.4f, 11.4f, 9.4f, 12f, 3.5f); close()
        }
        Icon.MARK_DOCUMENTARY -> mark(color) {
            addOval(Rect(Offset(4f, 4f), Size(16f, 16f)))
            moveTo(4f, 12f); lineTo(20f, 12f)
            moveTo(12f, 4f); cubicTo(7.5f, 8.5f, 7.5f, 15.5f, 12f, 20f); moveTo(12f, 4f); cubicTo(16.5f, 8.5f, 16.5f, 15.5f, 12f, 20f)
        }
        Icon.MARK_SPORT -> mark(color) {
            addOval(Rect(Offset(4f, 4f), Size(16f, 16f)))
            moveTo(12f, 8.5f); lineTo(15.3f, 10.9f); lineTo(14f, 14.8f); lineTo(10f, 14.8f); lineTo(8.7f, 10.9f); close()
            moveTo(12f, 8.5f); lineTo(12f, 4f); moveTo(15.3f, 10.9f); lineTo(19.7f, 9.6f); moveTo(14f, 14.8f); lineTo(16.6f, 18.6f)
            moveTo(10f, 14.8f); lineTo(7.4f, 18.6f); moveTo(8.7f, 10.9f); lineTo(4.3f, 9.6f)
        }
        Icon.MARK_ARCHIVE -> mark(color) {
            addRoundRect(androidx.compose.ui.geometry.RoundRect(Rect(Offset(3.5f, 4.5f), Size(17f, 4.5f)), androidx.compose.ui.geometry.CornerRadius(1f)))
            moveTo(5f, 9f); lineTo(5f, 19.5f); lineTo(19f, 19.5f); lineTo(19f, 9f); moveTo(10f, 12.5f); lineTo(14f, 12.5f)
        }
        Icon.MARK_TRAVEL -> mark(color) {
            moveTo(3.5f, 13.5f); lineTo(10f, 12f); lineTo(14.5f, 4.5f); cubicTo(15.5f, 3.5f, 17f, 4f, 16.5f, 5.5f); lineTo(14f, 11f)
            lineTo(20f, 11f); cubicTo(21f, 11.5f, 21f, 12.5f, 20f, 13f); lineTo(14f, 13f); lineTo(16.5f, 18.5f)
            cubicTo(17f, 20f, 15.5f, 20.5f, 14.5f, 19.5f); lineTo(10f, 14f); lineTo(3.5f, 13.5f); close()
        }
        else -> Unit
    }
}

/** The mark of a [PinIcon], for code outside the components. */
internal object PinMarksAccess {
    val PinIcon.mark: Icon get() = icon
}
