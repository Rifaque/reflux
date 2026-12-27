package dev.reflux.desktop

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.sun.jna.Function
import com.sun.jna.Memory
import com.sun.jna.Pointer
import com.sun.jna.ptr.PointerByReference
import java.awt.Component
import java.util.concurrent.atomic.AtomicInteger
import javax.swing.SwingUtilities
import kotlin.system.exitProcess

/**
 * A window whose graphics device is taken away while its size changes (B-061): what a driver reset does, limited to this process
 * by D3D12's own `RemoveDevice`. It runs in a process of its own, because the fault it looks for ends the process. The window is
 * out of sight and takes no focus. Prints `SURVIVED` and ends with 0 when it still draws afterwards.
 */
fun main(arguments: Array<String>) {
    val protect = "protect" in arguments
    val frames = AtomicInteger()
    lateinit var window: ComposeWindow
    SwingUtilities.invokeAndWait {
        window = ComposeWindow()
        window.apply {
            isUndecorated = true
            focusableWindowState = false
            setBounds(-6_000, -6_000, 640, 400)
            setContent {
                DisposableEffect(Unit) { // as Main does it
                    if (protect) GraphicsLoss.watch(window) { println("log: $it") }
                    onDispose { }
                }
                val x = rememberInfiniteTransition().animateFloat(0f, 1f, infiniteRepeatable(tween(900, easing = LinearEasing)))
                Canvas(Modifier.fillMaxSize()) {
                    frames.incrementAndGet()
                    drawCircle(Color.Red, 40f, Offset(x.value * size.width, size.height / 2))
                }
            }
            isVisible = true
        }
    }
    Thread.sleep(2_000)
    val layer = SkikoGl.layer(window)!!
    println("before: ${SkikoGl.renderApi(layer)}, ${frames.get()} frames")
    repeat(if (protect) 3 else 1) { round ->
        SwingUtilities.invokeAndWait {
            if (SkikoGl.renderApi(layer) == "DIRECT3D") println("removed: ${removeDevice(window)}")
            // The change of size comes first, as in the crash that was seen: the layout draws at once.
            if (round != 1) window.setSize(700 + 10 * round, 430)
        }
        repeat(10) { step ->
            Thread.sleep(60)
            SwingUtilities.invokeAndWait { window.setSize(640 + 10 * step, 400 + 5 * step) }
        }
        Thread.sleep(500)
        val then = frames.get()
        Thread.sleep(1_000)
        println("round $round: ${SkikoGl.renderApi(layer)}, ${frames.get() - then} frames in a second")
        if (frames.get() - then < 10) exitProcess(3)
    }
    // Lost while nothing is drawn, and then closed.
    if ("close" in arguments) SwingUtilities.invokeAndWait { println("removed: ${removeDevice(window)}"); window.dispose() }
    println("SURVIVED")
    exitProcess(0)
}

/** Takes the Direct3D device of [window]'s Skiko away from this process; other programs keep theirs. */
private fun removeDevice(window: Component): String {
    val layer = SkikoGl.layer(window)!!
    fun field(target: Any, name: String): Any? = generateSequence<Class<*>>(target.javaClass) { it.superclass }
        .firstNotNullOf { type -> type.declaredFields.firstOrNull { it.name == name } }.apply { isAccessible = true }.get(target)
    val manager = field(layer, "redrawerManager")!!
    val redrawer = manager.javaClass.getMethod("getRedrawer").invoke(manager)
    val native = Pointer(field(redrawer, "device") as Long)
    val device = native.getPointer(16) // DirectXDevice: the window, then Skia's back-end context with the adapter and the device
    fun call(target: Pointer, index: Int, vararg arguments: Any?): Int =
        Function.getFunction(target.getPointer(0).getPointer(index * 8L), Function.ALT_CONVENTION).invokeInt(arrayOf(target, *arguments))
    val id = Memory(16).apply { // ID3D12Device5, 8b4f173b-2fea-4b80-8f58-4307191ab95d
        setInt(0, 0x8b4f173b.toInt()); setShort(4, 0x2fea); setShort(6, 0x4b80)
        write(8, byteArrayOf(0x8f.toByte(), 0x58, 0x43, 0x07, 0x19, 0x1a, 0xb9.toByte(), 0x5d), 0, 8)
    }
    val fifth = PointerByReference()
    val found = call(device, 0, id, fifth)
    if (found != 0) return "no ID3D12Device5: ${found.toUInt().toString(16)}"
    Function.getFunction(fifth.value.getPointer(0).getPointer(58 * 8L), Function.ALT_CONVENTION).invokeVoid(arrayOf(fifth.value))
    call(fifth.value, 2)
    return call(device, 37).toUInt().toString(16)
}
