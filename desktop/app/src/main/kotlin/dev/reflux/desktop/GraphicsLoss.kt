package dev.reflux.desktop

import com.sun.jna.Function
import com.sun.jna.Pointer
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.DirectContext
import org.jetbrains.skiko.SkiaLayer
import org.jetbrains.skiko.SkikoRenderDelegate
import java.awt.Component
import javax.swing.SwingUtilities

/**
 * Keeps the window alive when Windows takes the graphics device away (B-061): a driver that restarts, a graphics card that is
 * switched or taken out, some returns from sleep. Skiko does not look for that and goes on with the lost device, which ends the
 * process in native code as soon as the window changes its size. So the device is asked before each picture. When it is gone,
 * Skia's context is abandoned, as Skia wants it for a lost device, and Skiko makes the window's drawing anew: with Direct3D
 * again where the graphics card is back, else with the next way it has.
 */
internal class GraphicsLoss private constructor(private val layer: SkiaLayer, private val drawn: SkikoRenderDelegate, private val report: (String) -> Unit) : SkikoRenderDelegate {
    override fun onRender(canvas: Canvas, width: Int, height: Int, nanoTime: Long) {
        drawn.onRender(canvas, width, height, nanoTime)
        // Asked last, right before the picture goes to the device.
        val reason = SkikoGl.lostDevice(layer) ?: return
        report("Windows took the graphics device away (0x${reason.toUInt().toString(16)}); the window's drawing is made anew")
        runCatching { SkikoGl.renew(layer) }
            .onSuccess { report("The window draws with ${layer.renderApi}") }
            .onFailure { report("The window's drawing could not be made anew: $it") }
        SwingUtilities.invokeLater { layer.needRender(throttledToVsync = true) }
    }

    companion object {
        /** Watches over the window [root] belongs to, on Windows. Where Skiko does not draw with Direct3D as this knows it, nothing is ever found. */
        fun watch(root: Component, report: (String) -> Unit) {
            if (!System.getProperty("os.name").startsWith("Windows")) return
            val layer = SkikoGl.layer(root) as? SkiaLayer ?: return
            val drawn = layer.renderDelegate ?: return
            if (drawn !is GraphicsLoss) layer.renderDelegate = GraphicsLoss(layer, drawn, report)
        }
    }
}
