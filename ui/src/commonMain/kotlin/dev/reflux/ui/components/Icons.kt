package dev.reflux.ui.components

import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.ui.theme.RefluxColors

/** The icon set, drawn on a 24-unit grid with one stroke weight so every glyph has the same optical weight. */
enum class Icon {
    PLAY, PAUSE, NEXT, PREVIOUS, REWIND, FORWARD,
    BACK, CHEVRON_LEFT, CHEVRON_RIGHT, CHEVRON_UP, CHEVRON_DOWN, CLOSE, CHECK, PLUS, SEARCH,
    HEART, HEART_FILLED, FOLDER, REFRESH, INFO, OFFLINE, DOWNLOAD, DOWNLOADING, DOWNLOADED, RESUME, EXPORT, SHARE, SERVER, NETWORK, DRIVE, CLOUD,
    VOLUME, VOLUME_LOW, VOLUME_MEDIUM, VOLUME_HIGH, VOLUME_MUTED, SUBTITLES, AUDIO, CHAPTERS, FULLSCREEN, FULLSCREEN_EXIT, MORE,
    HOME, MOVIES, SHOWS, SOURCES, SETTINGS, PROFILE, LOCK, MINI_PLAYER, KEYBOARD, EPISODES,
    SORT, FILTER, GRIP, PIN, PIN_FILLED, LIBRARY, UNWATCHED, WATCHED, EYE, EYE_OFF,
    // The marks a pinned place can be given (D-83), drawn in PinMarks.kt.
    MARK_FILM, MARK_TV, MARK_STAR, MARK_FAMILY, MARK_KIDS, MARK_MUSIC, MARK_ANIME, MARK_DOCUMENTARY, MARK_SPORT, MARK_ARCHIVE, MARK_TRAVEL,
}

@Composable
fun Icon(icon: Icon, modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = RefluxColors.contentPrimary, within: Dp = size) {
    Canvas(modifier.size(within)) { centred(size, within) { draw(icon, tint) } }
}

/**
 * Draws a 24 by 24 icon at [size] in the very middle of a canvas of [within]. Laid out one in the other, each rounded to whole pixels, the two
 * can be half a pixel apart or more, which shows where the icon is in a small round mark (B-380).
 */
internal fun DrawScope.centred(size: Dp, within: Dp, draw: DrawScope.() -> Unit) {
    val drawn = if (within == size) this.size.minDimension else size.toPx()
    translate((this.size.width - drawn) / 2, (this.size.height - drawn) / 2) { scale(drawn / 24f, pivot = Offset.Zero) { draw() } }
}

private val line = Stroke(width = 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val softEdge = Stroke(width = 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun path(build: Path.() -> Unit): Path = Path().apply(build)

private fun DrawScope.stroke(color: Color, build: Path.() -> Unit) = drawPath(path(build), color, style = line)

/** Filled shapes get a thin round stroke of the same color, which softens their corners. */
private fun DrawScope.solid(color: Color, build: Path.() -> Unit) {
    val shape = path(build)
    drawPath(shape, color, style = Fill)
    drawPath(shape, color, style = softEdge)
}

private fun Path.bar(x: Float, y: Float, width: Float, height: Float) =
    addRoundRect(RoundRect(Rect(Offset(x, y), Size(width, height)), CornerRadius(1f)))

private fun Path.speaker() {
    moveTo(4f, 9.5f); lineTo(7.5f, 9.5f); lineTo(12f, 5.5f); lineTo(12f, 18.5f); lineTo(7.5f, 14.5f); lineTo(4f, 14.5f); close()
}

private fun Path.heart() {
    moveTo(12f, 20f)
    cubicTo(12f, 20f, 3.5f, 14.6f, 3.5f, 8.8f)
    cubicTo(3.5f, 6f, 5.7f, 4f, 8.2f, 4f)
    cubicTo(9.8f, 4f, 11.2f, 4.8f, 12f, 6.2f)
    cubicTo(12.8f, 4.8f, 14.2f, 4f, 15.8f, 4f)
    cubicTo(18.3f, 4f, 20.5f, 6f, 20.5f, 8.8f)
    cubicTo(20.5f, 14.6f, 12f, 20f, 12f, 20f)
    close()
}

private fun Path.pin() {
    moveTo(8.5f, 4f); lineTo(15.5f, 4f); lineTo(14.8f, 9.5f); lineTo(17.5f, 14.5f); lineTo(6.5f, 14.5f); lineTo(9.2f, 9.5f); close()
    moveTo(12f, 14.5f); lineTo(12f, 20.5f)
}

private val digits = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)

/** A filled disc with a check cut out of it, so whatever is behind shows through the check. */
private val watched: Path by lazy {
    val disc = path { addOval(Rect(Offset(12f, 12f), 9.5f)) }
    val check = path {
        moveTo(7f, 12.3f); lineTo(8.4f, 10.9f); lineTo(10.8f, 13.3f); lineTo(15.5f, 8.2f); lineTo(16.9f, 9.5f); lineTo(10.9f, 16.1f); close()
    }
    Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, disc, check)
}

/** The ring of a download's progress, full: a filled disc with the arrow cut out of it. The copy is here. */
private val downloaded: Path by lazy {
    val disc = path { addOval(Rect(Offset(12f, 12f), 9.5f)) }
    val shaft = path { addRect(Rect(11.05f, 6.6f, 12.95f, 15.2f)) }
    val head = path {
        moveTo(7.3f, 12.5f); lineTo(8.65f, 11.15f); lineTo(12f, 14.5f); lineTo(15.35f, 11.15f); lineTo(16.7f, 12.5f); lineTo(12f, 17.2f); close()
    }
    val arrow = Path.combine(androidx.compose.ui.graphics.PathOperation.Union, shaft, head)
    Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, disc, arrow)
}

private fun DrawScope.eye(color: Color) {
    stroke(color) {
        moveTo(3f, 12f); cubicTo(6f, 6.8f, 9f, 5.6f, 12f, 5.6f); cubicTo(15f, 5.6f, 18f, 6.8f, 21f, 12f)
        cubicTo(18f, 17.2f, 15f, 18.4f, 12f, 18.4f); cubicTo(9f, 18.4f, 6f, 17.2f, 3f, 12f); close()
    }
    drawCircle(color, radius = 2.7f, center = Offset(12f, 12f), style = line)
}

/**
 * A ten-second seek: a circle turning back (or, mirrored, ahead) with "10" inside it, so it reads as a jump
 * of that length rather than as reload. The digits are drawn after the mirroring, so they never read "01".
 */
private fun DrawScope.seek(color: Color, ahead: Boolean) {
    scale(if (ahead) -1f else 1f, 1f, pivot = Offset(12f, 12f)) {
        // From the top round to ten o'clock; the arrowhead on the top end points the way it turns.
        drawArc(color, startAngle = -90f, sweepAngle = 300f, useCenter = false, topLeft = Offset(2.8f, 3.6f), size = Size(18.4f, 18.4f), style = line)
        stroke(color) { moveTo(14.4f, 1.2f); lineTo(11.8f, 3.6f); lineTo(14.4f, 6.0f) }
    }
    drawPath(path { moveTo(8.3f, 10.6f); lineTo(9.6f, 9.6f); lineTo(9.6f, 16.4f) }, color, style = digits)
    drawOval(color, Offset(11.9f, 9.6f), Size(3.9f, 6.8f), style = digits)
}

internal fun DrawScope.draw(icon: Icon, color: Color) {
    when (icon) {
        Icon.MARK_FILM, Icon.MARK_TV, Icon.MARK_STAR, Icon.MARK_FAMILY, Icon.MARK_KIDS, Icon.MARK_MUSIC, Icon.MARK_ANIME,
        Icon.MARK_DOCUMENTARY, Icon.MARK_SPORT, Icon.MARK_ARCHIVE, Icon.MARK_TRAVEL -> drawPinMark(icon, color)
        Icon.PLAY -> solid(color) { moveTo(8f, 5.2f); lineTo(18.6f, 12f); lineTo(8f, 18.8f); close() }
        Icon.PAUSE -> solid(color) { bar(6.6f, 5.2f, 3.6f, 13.6f); bar(13.8f, 5.2f, 3.6f, 13.6f) }
        Icon.NEXT -> solid(color) { moveTo(5.5f, 5.5f); lineTo(14.5f, 12f); lineTo(5.5f, 18.5f); close(); bar(16.4f, 5.5f, 2.2f, 13f) }
        Icon.PREVIOUS -> scale(-1f, 1f, pivot = Offset(12f, 12f)) { draw(Icon.NEXT, color) }
        Icon.REWIND -> seek(color, ahead = false)
        Icon.FORWARD -> seek(color, ahead = true)
        Icon.MORE -> listOf(5.5f, 12f, 18.5f).forEach { drawCircle(color, radius = 1.7f, center = Offset(it, 12f)) }
        Icon.BACK -> stroke(color) { moveTo(14.5f, 5.5f); lineTo(8f, 12f); lineTo(14.5f, 18.5f) }
        Icon.CHEVRON_RIGHT -> stroke(color) { moveTo(9.5f, 5.5f); lineTo(16f, 12f); lineTo(9.5f, 18.5f) }
        Icon.CHEVRON_LEFT -> stroke(color) { moveTo(14.5f, 5.5f); lineTo(8f, 12f); lineTo(14.5f, 18.5f) }
        Icon.DOWNLOAD -> stroke(color) {
            moveTo(12f, 4.5f); lineTo(12f, 14.5f)
            moveTo(7.5f, 10.5f); lineTo(12f, 15f); lineTo(16.5f, 10.5f)
            moveTo(5.5f, 19f); lineTo(18.5f, 19f)
        }
        // The arrow alone: the ring of its progress goes round it.
        Icon.DOWNLOADING -> stroke(color) {
            moveTo(12f, 4f); lineTo(12f, 19.5f)
            moveTo(5.5f, 13.2f); lineTo(12f, 19.7f); lineTo(18.5f, 13.2f)
        }
        Icon.DOWNLOADED -> drawPath(downloaded, color)
        Icon.RESUME -> solid(color) { bar(5f, 5.2f, 2.8f, 13.6f); moveTo(10.4f, 5.2f); lineTo(20f, 12f); lineTo(10.4f, 18.8f); close() }
        Icon.EXPORT -> stroke(color) {
            moveTo(12f, 4.5f); lineTo(12f, 15f)
            moveTo(7.5f, 9f); lineTo(12f, 4.5f); lineTo(16.5f, 9f)
            moveTo(5.5f, 13.5f); lineTo(5.5f, 19f); lineTo(18.5f, 19f); lineTo(18.5f, 13.5f)
        }
        Icon.SHARE -> {
            stroke(color) { moveTo(8.7f, 10.8f); lineTo(15f, 7.2f); moveTo(8.7f, 13.2f); lineTo(15f, 16.8f) }
            listOf(Offset(6.5f, 12f), Offset(17.2f, 6f), Offset(17.2f, 18f)).forEach { drawCircle(color, radius = 2.4f, center = it, style = line) }
        }
        Icon.SERVER -> {
            drawRoundRect(color, Offset(4f, 4.5f), Size(16f, 6.5f), CornerRadius(2f), style = line)
            drawRoundRect(color, Offset(4f, 13f), Size(16f, 6.5f), CornerRadius(2f), style = line)
            drawCircle(color, radius = 1.1f, center = Offset(7.6f, 7.75f))
            drawCircle(color, radius = 1.1f, center = Offset(7.6f, 16.25f))
        }
        Icon.NETWORK -> {
            drawRoundRect(color, Offset(8.5f, 3.5f), Size(7f, 5.5f), CornerRadius(1.5f), style = line)
            drawRoundRect(color, Offset(3f, 15f), Size(7f, 5.5f), CornerRadius(1.5f), style = line)
            drawRoundRect(color, Offset(14f, 15f), Size(7f, 5.5f), CornerRadius(1.5f), style = line)
            stroke(color) { moveTo(12f, 9f); lineTo(12f, 12f); moveTo(6.5f, 15f); lineTo(6.5f, 12f); lineTo(17.5f, 12f); lineTo(17.5f, 15f) }
        }
        Icon.CHEVRON_UP -> stroke(color) { moveTo(5.5f, 15f); lineTo(12f, 8.5f); lineTo(18.5f, 15f) }
        Icon.CHEVRON_DOWN -> stroke(color) { moveTo(5.5f, 9f); lineTo(12f, 15.5f); lineTo(18.5f, 9f) }
        Icon.CLOSE -> stroke(color) { moveTo(6.5f, 6.5f); lineTo(17.5f, 17.5f); moveTo(17.5f, 6.5f); lineTo(6.5f, 17.5f) }
        Icon.CHECK -> stroke(color) { moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 7f) }
        Icon.PLUS -> stroke(color) { moveTo(12f, 5f); lineTo(12f, 19f); moveTo(5f, 12f); lineTo(19f, 12f) }
        Icon.SORT -> stroke(color) {
            moveTo(7.5f, 5f); lineTo(7.5f, 18.5f); moveTo(4f, 15f); lineTo(7.5f, 18.5f); lineTo(11f, 15f)
            moveTo(13.5f, 6.5f); lineTo(20.5f, 6.5f); moveTo(13.5f, 12f); lineTo(18.5f, 12f); moveTo(13.5f, 17.5f); lineTo(16.5f, 17.5f)
        }
        Icon.FILTER -> stroke(color) {
            moveTo(4f, 7f); lineTo(20f, 7f); moveTo(7f, 12f); lineTo(17f, 12f); moveTo(10f, 17f); lineTo(14f, 17f)
        }
        // Three even lines: what is taken hold of to move a row.
        Icon.GRIP -> stroke(color) {
            moveTo(5f, 7.5f); lineTo(19f, 7.5f); moveTo(5f, 12f); lineTo(19f, 12f); moveTo(5f, 16.5f); lineTo(19f, 16.5f)
        }
        Icon.PIN -> stroke(color) { pin() }
        Icon.PIN_FILLED -> {
            solid(color) { pin() }
            stroke(color) { moveTo(12f, 14.5f); lineTo(12f, 20.5f) }
        }
        // Books on a shelf: what a server calls a library, apart from a folder and from the server itself (SRC-12).
        Icon.LIBRARY -> stroke(color) {
            moveTo(5f, 4.5f); lineTo(5f, 19.5f); moveTo(9.5f, 4.5f); lineTo(9.5f, 19.5f)
            moveTo(13.5f, 5.2f); lineTo(18.8f, 19f)
        }
        Icon.SEARCH -> {
            drawCircle(color, radius = 6f, center = Offset(11f, 11f), style = line)
            stroke(color) { moveTo(15.6f, 15.6f); lineTo(20f, 20f) }
        }
        // A check in a ring, and the same filled with the check left open: watched, apart from "done" and "on this device".
        Icon.UNWATCHED -> {
            drawCircle(color, radius = 8.6f, center = Offset(12f, 12f), style = line)
            drawPath(path { moveTo(8.2f, 12.4f); lineTo(10.9f, 15f); lineTo(15.8f, 9.4f) }, color, style = digits)
        }
        Icon.WATCHED -> drawPath(watched, color)
        Icon.EYE -> eye(color)
        Icon.EYE_OFF -> {
            eye(color)
            stroke(color) { moveTo(5f, 4.5f); lineTo(19f, 19.5f) }
        }
        Icon.HEART -> stroke(color) { heart() }
        Icon.HEART_FILLED -> solid(color) { heart() }
        Icon.FOLDER -> stroke(color) {
            moveTo(3.5f, 7f); lineTo(9f, 7f); lineTo(11f, 9.5f); lineTo(20.5f, 9.5f); lineTo(20.5f, 18.5f); lineTo(3.5f, 18.5f); close()
        }
        Icon.REFRESH -> {
            drawArc(color, startAngle = -40f, sweepAngle = 300f, useCenter = false, topLeft = Offset(4.5f, 4.5f), size = Size(15f, 15f), style = line)
            stroke(color) { moveTo(18.9f, 3.6f); lineTo(18.4f, 8f); lineTo(14.2f, 7.2f) }
        }
        Icon.INFO -> {
            drawCircle(color, radius = 8f, center = Offset(12f, 12f), style = line)
            stroke(color) { moveTo(12f, 11f); lineTo(12f, 16f) }
            drawCircle(color, radius = 1.2f, center = Offset(12f, 7.9f))
        }
        Icon.OFFLINE -> {
            drawCircle(color, radius = 8f, center = Offset(12f, 12f), style = line)
            stroke(color) { moveTo(6.4f, 6.4f); lineTo(17.6f, 17.6f) }
        }
        Icon.VOLUME -> {
            solid(color) { speaker() }
            drawArc(color, -42f, 84f, false, Offset(9.5f, 7.5f), Size(9f, 9f), style = line)
            drawArc(color, -42f, 84f, false, Offset(6f, 4f), Size(16f, 16f), style = line)
        }
        // One wave, two and three: four levels with the muted one, told apart by their shape alone.
        Icon.VOLUME_LOW, Icon.VOLUME_MEDIUM, Icon.VOLUME_HIGH -> {
            solid(color) { speaker() }
            for (wave in 0..icon.ordinal - Icon.VOLUME_LOW.ordinal) {
                val radius = 2.6f + wave * 3f
                drawArc(color, -42f, 84f, false, Offset(13.6f - radius, 12f - radius), Size(radius * 2, radius * 2), style = line)
            }
        }
        Icon.VOLUME_MUTED -> {
            solid(color) { speaker() }
            stroke(color) { moveTo(16f, 9.5f); lineTo(21f, 14.5f); moveTo(21f, 9.5f); lineTo(16f, 14.5f) }
        }
        Icon.SUBTITLES -> {
            drawRoundRect(color, Offset(3f, 5.5f), Size(18f, 13f), CornerRadius(3f), style = line)
            stroke(color) {
                moveTo(6.8f, 11f); lineTo(9.8f, 11f); moveTo(12.6f, 11f); lineTo(17.2f, 11f)
                moveTo(6.8f, 14.6f); lineTo(12.4f, 14.6f); moveTo(15.2f, 14.6f); lineTo(17.2f, 14.6f)
            }
        }
        Icon.AUDIO -> stroke(color) {
            moveTo(5.5f, 10f); lineTo(5.5f, 14f); moveTo(9.8f, 6f); lineTo(9.8f, 18f)
            moveTo(14.2f, 9f); lineTo(14.2f, 15f); moveTo(18.5f, 7.5f); lineTo(18.5f, 16.5f)
        }
        Icon.CHAPTERS -> stroke(color) {
            moveTo(4.5f, 7f); lineTo(5f, 7f); moveTo(9f, 7f); lineTo(19.5f, 7f)
            moveTo(4.5f, 12f); lineTo(5f, 12f); moveTo(9f, 12f); lineTo(19.5f, 12f)
            moveTo(4.5f, 17f); lineTo(5f, 17f); moveTo(9f, 17f); lineTo(19.5f, 17f)
        }
        Icon.FULLSCREEN -> stroke(color) {
            moveTo(4.5f, 9f); lineTo(4.5f, 4.5f); lineTo(9f, 4.5f); moveTo(15f, 4.5f); lineTo(19.5f, 4.5f); lineTo(19.5f, 9f)
            moveTo(19.5f, 15f); lineTo(19.5f, 19.5f); lineTo(15f, 19.5f); moveTo(9f, 19.5f); lineTo(4.5f, 19.5f); lineTo(4.5f, 15f)
        }
        Icon.HOME -> stroke(color) {
            moveTo(4f, 11f); lineTo(12f, 4.5f); lineTo(20f, 11f)
            moveTo(6.2f, 9.4f); lineTo(6.2f, 19.5f); lineTo(17.8f, 19.5f); lineTo(17.8f, 9.4f)
            moveTo(10.2f, 19.5f); lineTo(10.2f, 14.5f); lineTo(13.8f, 14.5f); lineTo(13.8f, 19.5f)
        }
        // A strip of film: a frame with its sprocket holes down both edges.
        Icon.MOVIES -> {
            drawRoundRect(color, Offset(4.5f, 3.5f), Size(15f, 17f), CornerRadius(2f), style = line)
            stroke(color) { moveTo(8.5f, 3.5f); lineTo(8.5f, 20.5f); moveTo(15.5f, 3.5f); lineTo(15.5f, 20.5f) }
            listOf(7.2f, 12f, 16.8f).forEach { y ->
                stroke(color) { moveTo(5.9f, y); lineTo(7.1f, y); moveTo(16.9f, y); lineTo(18.1f, y) }
            }
        }
        // A television on its stand.
        // A screen with the edges of the ones after it behind: a season's episodes, one after another.
        Icon.EPISODES -> {
            drawRoundRect(color, Offset(3f, 8f), Size(14f, 11f), CornerRadius(2f), style = line)
            stroke(color) { moveTo(7f, 5f); lineTo(19f, 5f); quadraticTo(21f, 5f, 21f, 7f); lineTo(21f, 15f) }
        }
        Icon.SHOWS -> {
            drawRoundRect(color, Offset(3f, 5f), Size(18f, 12f), CornerRadius(2.2f), style = line)
            stroke(color) { moveTo(8.5f, 20f); lineTo(15.5f, 20f) }
        }
        // A drive lying flat, with its light: a folder on this device, or on what is plugged into it.
        Icon.DRIVE -> {
            stroke(color) {
                moveTo(3.5f, 13f); lineTo(6.2f, 6.5f); lineTo(17.8f, 6.5f); lineTo(20.5f, 13f)
                lineTo(20.5f, 18f); lineTo(3.5f, 18f); lineTo(3.5f, 13f); lineTo(20.5f, 13f)
            }
            drawCircle(color, radius = 1.1f, center = Offset(16.9f, 15.5f))
        }
        // Storage reached over the web.
        Icon.CLOUD -> stroke(color) {
            moveTo(7.2f, 18f); cubicTo(2.2f, 18f, 2f, 11.4f, 6.6f, 11.1f)
            cubicTo(7.4f, 5.4f, 15.4f, 4.9f, 16.7f, 10.2f)
            cubicTo(21.6f, 10.2f, 21.8f, 18f, 16.8f, 18f); close()
        }
        // Stacked layers: everything the library is made of.
        Icon.SOURCES -> stroke(color) {
            moveTo(12f, 4f); lineTo(20f, 8.2f); lineTo(12f, 12.4f); lineTo(4f, 8.2f); close()
            moveTo(4f, 12.2f); lineTo(12f, 16.4f); lineTo(20f, 12.2f)
            moveTo(4f, 16f); lineTo(12f, 20.2f); lineTo(20f, 16f)
        }
        // Two sliders: settings as things to adjust, not a machine's cog.
        Icon.SETTINGS -> {
            stroke(color) { moveTo(4f, 8f); lineTo(20f, 8f); moveTo(4f, 16f); lineTo(20f, 16f) }
            drawCircle(color, radius = 2.4f, center = Offset(9f, 8f))
            drawCircle(color, radius = 2.4f, center = Offset(15f, 16f))
        }
        // A head and shoulders.
        Icon.PROFILE -> {
            drawCircle(color, radius = 3.6f, center = Offset(12f, 8.5f), style = line)
            stroke(color) { moveTo(5f, 19.5f); cubicTo(5.6f, 15.6f, 8.4f, 13.8f, 12f, 13.8f); cubicTo(15.6f, 13.8f, 18.4f, 15.6f, 19f, 19.5f) }
        }
        Icon.LOCK -> {
            drawRoundRect(color, Offset(5.5f, 10.5f), Size(13f, 9.5f), CornerRadius(2f), style = line)
            stroke(color) { moveTo(8.5f, 10.5f); lineTo(8.5f, 8f); cubicTo(8.5f, 3.6f, 15.5f, 3.6f, 15.5f, 8f); lineTo(15.5f, 10.5f) }
        }
        // A keyboard: its outline, two rows of keys, and a space bar.
        Icon.KEYBOARD -> {
            drawRoundRect(color, Offset(2.5f, 6f), Size(19f, 12f), CornerRadius(2.5f), style = line)
            for (x in listOf(6f, 9.4f, 12.8f, 16.2f)) {
                drawCircle(color, radius = 0.95f, center = Offset(x + 0.8f, 9.6f))
                drawCircle(color, radius = 0.95f, center = Offset(x + 0.8f, 12.4f))
            }
            stroke(color) { moveTo(8.5f, 15.3f); lineTo(15.5f, 15.3f) }
        }
        // A screen with a smaller picture in its corner.
        Icon.MINI_PLAYER -> {
            drawRoundRect(color, Offset(3.5f, 5.5f), Size(17f, 13f), CornerRadius(2.5f), style = line)
            solid(color) { addRoundRect(RoundRect(Rect(Offset(11.5f, 11.5f), Size(6f, 4f)), CornerRadius(0.8f))) }
        }
        Icon.FULLSCREEN_EXIT -> stroke(color) {
            moveTo(9f, 4.5f); lineTo(9f, 9f); lineTo(4.5f, 9f); moveTo(19.5f, 9f); lineTo(15f, 9f); lineTo(15f, 4.5f)
            moveTo(15f, 19.5f); lineTo(15f, 15f); lineTo(19.5f, 15f); moveTo(4.5f, 15f); lineTo(9f, 15f); lineTo(9f, 19.5f)
        }
    }
}
