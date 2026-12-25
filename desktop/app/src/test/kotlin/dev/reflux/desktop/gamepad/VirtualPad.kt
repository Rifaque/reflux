package dev.reflux.desktop.gamepad

import com.sun.jna.Library
import com.sun.jna.Native
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path

/**
 * A controller the Linux kernel itself believes in, made through `/dev/uinput`: Reflux reads it from `/dev/input/js*` as it reads
 * one in someone's hands (B-293). Needs a kernel with `uinput` and `joydev`, and the right to write to `/dev/uinput`.
 *
 * @param resting what an axis says before anyone touches it, where that is not its middle.
 */
internal class VirtualPad(
    name: String,
    vendor: Int,
    product: Int,
    private val keys: List<Int> = XBOX_KEYS,
    private val axes: Map<Int, IntRange> = XBOX_AXES,
    resting: Map<Int, Int> = emptyMap(),
) : AutoCloseable {
    private val fd = C.open("/dev/uinput", 1 or 0x800)

    init {
        check(fd >= 0) { "/dev/uinput could not be opened" }
        call(UI_SET_EVBIT, EV_KEY)
        call(UI_SET_EVBIT, EV_ABS)
        keys.forEach { call(UI_SET_KEYBIT, it) }
        axes.keys.forEach { call(UI_SET_ABSBIT, it) }
        // struct uinput_user_dev: name[80], id (bus, vendor, product, version), ff_effects_max, then absmax, absmin, absfuzz, absflat.
        val device = ByteBuffer.allocate(80 + 8 + 4 + 4 * 64 * 4).order(ByteOrder.LITTLE_ENDIAN)
        device.put(name.toByteArray().copyOf(80))
        device.putShort(3).putShort(vendor.toShort()).putShort(product.toShort()).putShort(1).putInt(0)
        val base = device.position()
        axes.forEach { (code, range) ->
            device.putInt(base + code * 4, range.last)
            device.putInt(base + (64 + code) * 4, range.first)
        }
        write(device.array())
        call(UI_DEV_CREATE, 0)
        for ((code, value) in resting) axis(code, value)
    }

    private fun call(request: Long, value: Int) = check(C.ioctl(fd, request, value.toLong()) >= 0) { "ioctl $request failed" }

    private fun write(bytes: ByteArray) = check(C.write(fd, bytes, bytes.size.toLong()) == bytes.size.toLong()) { "uinput refused what was written" }

    private fun event(type: Int, code: Int, value: Int) =
        write(ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN).putLong(0).putLong(0).putShort(type.toShort()).putShort(code.toShort()).putInt(value).array())

    fun key(code: Int, down: Boolean) {
        event(EV_KEY, code, if (down) 1 else 0)
        event(0, 0, 0)
    }

    fun axis(code: Int, value: Int) {
        event(EV_ABS, code, value)
        event(0, 0, 0)
    }

    fun tap(code: Int, heldMs: Long = 60) {
        key(code, true)
        Thread.sleep(heldMs)
        key(code, false)
    }

    /** One tap of the D-pad as a hat ([HAT_X] or [HAT_Y]), [towards] −1 or +1. */
    fun hat(code: Int, towards: Int, heldMs: Long = 60) {
        axis(code, towards)
        Thread.sleep(heldMs)
        axis(code, 0)
    }

    override fun close() {
        C.ioctl(fd, UI_DEV_DESTROY, 0)
        C.close(fd)
    }

    @Suppress("FunctionName")
    private interface LibC : Library {
        fun open(path: String, flags: Int): Int
        fun ioctl(fd: Int, request: Long, value: Long): Int
        fun write(fd: Int, bytes: ByteArray, count: Long): Long
        fun close(fd: Int): Int
    }

    companion object {
        private val C: LibC by lazy { Native.load("c", LibC::class.java) }

        /** Whether this machine can make one: only a Linux whose `/dev/uinput` may be written to. */
        val available: Boolean get() = System.getProperty("os.name").startsWith("Linux") && Files.isWritable(Path.of("/dev/uinput"))

        const val A = 0x130
        const val B = 0x131
        const val X = 0x133
        const val Y = 0x134
        const val START = 0x13B
        const val HAT_X = 0x10
        const val HAT_Y = 0x11
        val XBOX_KEYS = listOf(A, B, X, Y, 0x136, 0x137, 0x13A, START, 0x13C, 0x13D, 0x13E)
        private val STICK = -32768..32767
        val XBOX_AXES = mapOf(0 to STICK, 1 to STICK, 3 to STICK, 4 to STICK, 2 to 0..255, 5 to 0..255, HAT_X to -1..1, HAT_Y to -1..1)

        private const val EV_KEY = 1
        private const val EV_ABS = 3
        private const val UI_DEV_CREATE = 0x5501L
        private const val UI_DEV_DESTROY = 0x5502L
        private const val UI_SET_EVBIT = 0x40045564L
        private const val UI_SET_KEYBIT = 0x40045565L
        private const val UI_SET_ABSBIT = 0x40045567L
    }
}
