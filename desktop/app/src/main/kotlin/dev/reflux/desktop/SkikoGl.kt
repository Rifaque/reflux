package dev.reflux.desktop

import com.sun.jna.Function
import com.sun.jna.Pointer
import org.jetbrains.skia.DirectContext
import org.jetbrains.skiko.GraphicsApi
import org.jetbrains.skiko.SkiaLayer
import java.awt.Component
import java.awt.Container

/**
 * The one place Reflux reaches into Skiko's internals (B-084, LinuxGlVideo): the window's `SkiaLayer`, the graphics API it draws
 * with, and the Skia `DirectContext` of its OpenGL context. Skiko has no public way to these. The path is the one Skiko
 * [TESTED_VERSION] has (SkiaLayer → redrawerManager → getRedrawer() → contextHandler → context); every step is checked, and where
 * one is missing the answer is null, so the player keeps its native video window and the log says why. Nothing here is cached:
 * Skiko can replace its redrawer or context, and the caller asks again each time it draws.
 */
internal object SkikoGl {
    /** The Skiko this was written against and verified with. */
    const val TESTED_VERSION = "0.150.1"

    /** The Skiko this build runs with. */
    val version: String get() = runCatching { org.jetbrains.skiko.Version.skiko }.getOrDefault("unknown")

    /** The window's Skiko layer: Compose's `hierarchyRoot`, a `SkiaLayer` somewhere among the window's components. */
    fun layer(root: Component): Component? {
        if (isSkiaLayer(root.javaClass)) return root
        if (root is Container) for (child in root.components) layer(child)?.let { return it }
        return null
    }

    /** The graphics API the layer draws with (`OPENGL`, `SOFTWARE_FAST`, ...), by Skiko's own public getter; null if none. */
    fun renderApi(layer: Component): String? = runCatching { layer.javaClass.getMethod("getRenderApi").invoke(layer)?.toString() }.getOrNull()

    /** Skia's context for the window's OpenGL context, at this moment; null where Skiko is not drawing with OpenGL or has none yet. */
    fun directContext(root: Component): DirectContext? = runCatching {
        val layer = layer(root) ?: return null
        if (renderApi(layer) != "OPENGL") return null
        val manager = field(layer, "redrawerManager") ?: return null
        val redrawer = manager.javaClass.getMethod("getRedrawer").invoke(manager) ?: return null
        if (!redrawer.javaClass.name.endsWith("LinuxOpenGLRedrawer")) return null
        val handler = field(redrawer, "contextHandler") ?: return null
        field(handler, "context") as? DirectContext
    }.getOrNull()

    /** Skiko's own description of how it draws (its public `Redrawer.getRenderInfo`: the OpenGL vendor, renderer, version). */
    fun renderInfo(root: Component): String? = redrawer(root)?.let { r -> runCatching { r.javaClass.getMethod("getRenderInfo").invoke(r) as? String }.getOrNull() }

    /**
     * Draws the window now, on this (the event) thread, with Skiko's context current: Skiko's public `Redrawer.renderImmediately`,
     * for work that must happen in a draw when none is coming (a hidden or minimised window). False where it could not be asked.
     */
    fun renderImmediately(root: Component): Boolean = redrawer(root)?.let { r -> runCatching { r.javaClass.getMethod("renderImmediately").invoke(r); true }.getOrDefault(false) } ?: false

    /**
     * The Direct3D device the layer draws with, or null. It is read from Skiko's own record, whose first word is the window it
     * draws in and whose third is the device ([TESTED_VERSION]); where the first is not this layer's window, nothing is believed.
     */
    private fun direct3DDevice(layer: SkiaLayer): Pointer? {
        if (version != TESTED_VERSION || layer.renderApi != GraphicsApi.DIRECT3D) return null
        val record = redrawer(layer)?.let { field(it, "device") as? Long }?.takeIf { it != 0L }?.let(::Pointer) ?: return null
        return record.takeIf { it.getLong(0) == layer.contentHandle }?.getPointer(16)
    }

    /** Why Windows took the layer's graphics device away (an HRESULT); null while it is there, or where that is not known. */
    fun lostDevice(layer: SkiaLayer): Int? = runCatching {
        val device = direct3DDevice(layer) ?: return null
        Function.getFunction(device.getPointer(0).getPointer(DEVICE_REMOVED_REASON * 8L), Function.ALT_CONVENTION).invokeInt(arrayOf(device)).takeIf { it != 0 }
    }.getOrNull()

    /**
     * Lets go of a lost device and has Skiko make the layer's drawing anew, on the event thread. The lock is the one Skiko holds
     * while it draws. An abandoned context frees what it has without asking the device, which is what ended the process.
     */
    fun renew(layer: SkiaLayer) {
        val redrawer = checkNotNull(redrawer(layer))
        val manager = checkNotNull(field(layer, "redrawerManager"))
        synchronized(checkNotNull(field(redrawer, "drawLock"))) {
            (field(checkNotNull(field(redrawer, "contextHandler")), "context") as? DirectContext)?.abandon()
            manager.javaClass.getMethod("findNextWorkingRenderApi", Boolean::class.java).invoke(manager, true)
        }
    }

    /** `ID3D12Device::GetDeviceRemovedReason`, by its place among the device's functions. */
    private const val DEVICE_REMOVED_REASON = 37

    private fun redrawer(root: Component): Any? = runCatching {
        val layer = layer(root) ?: return null
        val manager = field(layer, "redrawerManager") ?: return null
        manager.javaClass.getMethod("getRedrawer").invoke(manager)
    }.getOrNull()

    private fun isSkiaLayer(type: Class<*>?): Boolean = type != null && (type.name == "org.jetbrains.skiko.SkiaLayer" || isSkiaLayer(type.superclass))

    private fun field(target: Any, name: String): Any? {
        var type: Class<*>? = target.javaClass
        while (type != null) {
            type.declaredFields.firstOrNull { it.name == name }?.let { f -> f.isAccessible = true; return f.get(target) }
            type = type.superclass
        }
        return null
    }
}
