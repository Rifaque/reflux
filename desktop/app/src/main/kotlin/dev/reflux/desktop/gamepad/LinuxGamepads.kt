package dev.reflux.desktop.gamepad

import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.TriggerPull
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread
import kotlin.io.path.name

/**
 * Controllers on Linux, through the kernel's joystick interface (`/dev/input/js*`); their motors through their event
 * devices ([LinuxRumble]).
 *
 * Each device is a stream of small events and needs nothing but read access, which desktop sessions grant
 * for game controllers. What each button number means comes from the device's capabilities in sysfs: the
 * kernel numbers joystick buttons in the order of their event codes, and those codes say what a button is
 * (`BTN_SOUTH`, `BTN_START`, ...) whichever driver the controller uses.
 *
 * @param devices where joystick device nodes live.
 * @param sysfs where their descriptions live (`<sysfs>/js0/device/...`).
 */
internal class LinuxGamepads(
    private val devices: Path = Path.of("/dev/input"),
    private val sysfs: Path = Path.of("/sys/class/input"),
    /** The controllers' motors, through their event devices (F-002; LinuxRumble). */
    private val motors: LinuxRumble = LinuxRumble(devices, sysfs),
    environment: Map<String, String> = System.getenv(),
) : GamepadReader {
    private val open = ConcurrentHashMap<String, Device>()
    private var scanAt = 0L

    @Volatile private var closed = false

    /**
     * Controllers Steam asks a program it starts not to read, since it shows them again through a pad of its own (B-293). The list is
     * SDL's, `0x054c/0x0ce6,…`: Steam sets it for every program, whichever library that uses.
     */
    private val leftToSteam: Set<Pair<Int, Int>> = STEAMS_LIST.findAll(environment["SDL_GAMECONTROLLER_IGNORE_DEVICES"].orEmpty())
        .mapTo(HashSet()) { it.groupValues[1].toInt(16) to it.groupValues[2].toInt(16) }

    override fun poll(): List<GamepadState> {
        val now = System.nanoTime() / 1_000_000
        if (now >= scanAt) {
            scanAt = now + RESCAN_MS
            scan()
        }
        return open.values.sortedBy { it.name }.map { it.state.snapshot() }
    }

    override fun canRumble(id: String): Boolean = motors.canRumble(id)

    override fun rumble(id: String, strength: Float): Boolean = motors.rumble(id, strength)

    override fun close() {
        closed = true
        motors.close()
        open.values.forEach { it.reader.interrupt() }
        open.clear()
    }

    private fun scan() {
        val nodes = try {
            Files.newDirectoryStream(devices, "js[0-9]*").use { stream -> stream.associateBy { it.name } }
        } catch (_: IOException) {
            emptyMap() // no input devices here at all
        }
        open.keys.retainAll(nodes.keys)
        motors.retain(nodes.keys)
        for ((name, node) in nodes) {
            if (open.containsKey(name) || !Files.isReadable(node)) continue
            if (leftToSteam.isNotEmpty() && identity(sysfs.resolve(name).resolve("device")) in leftToSteam) continue
            val layout = JoystickLayout.read(sysfs.resolve(name).resolve("device")) ?: continue
            open[name] = Device(name, node, layout).also { it.reader.start() }
        }
    }

    /** One joystick node and the thread that blocks on its events. */
    private inner class Device(val name: String, node: Path, layout: JoystickLayout) {
        val state = JoystickState("js:$name", layout)

        val reader = thread(start = false, name = "reflux-gamepad-$name", isDaemon = true) {
            try {
                FileChannel.open(node, StandardOpenOption.READ).use { channel ->
                    val event = ByteBuffer.allocate(JoystickLayout.EVENT_SIZE).order(ByteOrder.LITTLE_ENDIAN)
                    while (!closed) {
                        event.clear()
                        while (event.hasRemaining()) if (channel.read(event) < 0) return@use
                        state.apply(event.getShort(4), event.get(6).toInt() and 0xFF, event.get(7).toInt() and 0xFF)
                    }
                }
            } catch (_: IOException) {
                open.remove(name, this) // unplugged, or closed while reading
                motors.forget(name) // and its motors with it
            }
        }
    }

    private fun identity(device: Path): Pair<Int, Int>? = runCatching {
        fun id(what: String) = Files.readString(device.resolve("id/$what")).trim().toInt(16)
        id("vendor") to id("product")
    }.getOrNull()

    private companion object {
        const val RESCAN_MS = 2_000L
        val STEAMS_LIST = Regex("""0x([0-9a-fA-F]{4})/0x([0-9a-fA-F]{4})""")
    }
}

/** The state of one joystick device, accumulated from its events (`struct js_event`). */
internal class JoystickState(private val id: String, private val layout: JoystickLayout) {
    private val down = HashSet<GamepadButton>()
    private val tapped = HashSet<GamepadButton>()
    private val axes = FloatArray(JoystickLayout.ABS_COUNT)

    /** What its axes had down at the last snapshot, for its triggers ([dev.reflux.core.input.TriggerPull]). */
    private var axisDown = emptySet<GamepadButton>()

    /** Where each stick stood when the device was opened, until it is moved. */
    private val found = HashMap<Int, Float>()

    /**
     * A stick's value as somebody's doing. The kernel says 0 for an axis its device has not reported yet, and on a stick of 0 to 255
     * that is hard left or up: focus then ran to the edge and stayed there, until the stick was touched (B-293). A stick is at rest
     * where it was found.
     */
    private fun stick(axis: Int, value: Float, initial: Boolean): Float {
        if (axis !in layout.sticks) return value
        if (initial) {
            found[axis] = value
            return 0f
        }
        val rest = found[axis] ?: return value
        if (kotlin.math.abs(value - rest) < MOVED) return 0f
        found.remove(axis)
        return value
    }

    @Synchronized
    fun apply(value: Short, type: Int, number: Int) {
        // Events flagged as initial state describe what was already held when the device was opened.
        when (type and JoystickLayout.EVENT_INIT.inv()) {
            JoystickLayout.EVENT_BUTTON -> layout.button(number)?.let { button ->
                if (value.toInt() != 0) {
                    down += button
                    tapped += button
                } else {
                    down -= button
                }
            }
            JoystickLayout.EVENT_AXIS -> layout.axis(number)?.let { axes[it] = stick(it, value / 32767f, initial = type and JoystickLayout.EVENT_INIT != 0) }
        }
    }

    /** What is held now, plus anything pressed and released again since the last snapshot. */
    @Synchronized
    fun snapshot(): GamepadState {
        val fromAxes = layout.axisButtons(axes, axisDown)
        axisDown = fromAxes
        val buttons = down + tapped + fromAxes
        tapped.clear()
        return GamepadState(id, layout.family, buttons, axes[JoystickLayout.ABS_X], axes[JoystickLayout.ABS_Y], layout.rightStickX(axes))
    }

    private companion object {
        /** How far a stick goes from where it was found before it has been moved: past a worn stick's trembling. */
        const val MOVED = 0.2f
    }
}

/**
 * What the button and axis numbers of one joystick device mean.
 *
 * @param keys event codes by button number.
 * @param absolutes axis codes by axis number.
 */
internal class JoystickLayout(
    val family: ControllerFamily,
    private val keys: List<Int>,
    private val absolutes: List<Int>,
    /**
     * How the device numbers buttons it reports only by number (`BTN_TRIGGER` onward, a HID joystick collection): the same
     * vendor layout Windows reads them with ([NumberedButtons.layoutOf]), so a pad acts alike on both (RC 1 Part 2, I3).
     */
    private val numbered: NumberedButtons.Layout = if (family == ControllerFamily.NINTENDO) NumberedButtons.Layout.NINTENDO else NumberedButtons.Layout.STANDARD,
) {
    /** Whether this device's driver names its face buttons by position (hid-playstation, hid-sony, hid-nintendo). */
    private val positional = family == ControllerFamily.PLAYSTATION || family == ControllerFamily.NINTENDO

    fun button(number: Int): GamepadButton? {
        val code = keys.getOrNull(number) ?: return null
        return when (code) {
            BTN_SOUTH -> GamepadButton.FACE_SOUTH
            BTN_EAST -> GamepadButton.FACE_EAST
            // Only the PlayStation and Nintendo drivers report BTN_NORTH and BTN_WEST by position. The Xbox driver (xpad, used by
            // every XInput pad, 8BitDo's included) and the generic HID driver report the X and Y buttons as BTN_X and BTN_Y,
            // the same codes, on the west and north buttons; SDL reads them so too. Read positionally, X and Y swapped (B-127).
            BTN_NORTH -> if (positional) GamepadButton.FACE_NORTH else GamepadButton.FACE_WEST
            BTN_WEST -> if (positional) GamepadButton.FACE_WEST else GamepadButton.FACE_NORTH
            BTN_TL -> GamepadButton.SHOULDER_LEFT
            BTN_TR -> GamepadButton.SHOULDER_RIGHT
            BTN_TL2 -> GamepadButton.TRIGGER_LEFT
            BTN_TR2 -> GamepadButton.TRIGGER_RIGHT
            BTN_SELECT -> GamepadButton.SELECT
            BTN_START -> GamepadButton.START
            BTN_MODE -> GamepadButton.HOME
            BTN_THUMBL -> GamepadButton.STICK_LEFT
            BTN_THUMBR -> GamepadButton.STICK_RIGHT
            BTN_DPAD_UP -> GamepadButton.DPAD_UP
            BTN_DPAD_DOWN -> GamepadButton.DPAD_DOWN
            BTN_DPAD_LEFT -> GamepadButton.DPAD_LEFT
            BTN_DPAD_RIGHT -> GamepadButton.DPAD_RIGHT
            // Controllers without a dedicated driver only number their buttons.
            in BTN_JOYSTICK until BTN_GAMEPAD -> NumberedButtons.position(code - BTN_JOYSTICK, numbered)
            else -> null
        }
    }

    /**
     * Whether this device has buttons to navigate with. A controller also shows up as devices that only have
     * axes (its motion sensors); read as sticks, tilting the controller would move the focus.
     */
    val isController: Boolean get() = keys.indices.count { button(it) != null } >= 4

    /** The axis code of axis [number], when it is one Reflux reads. */
    fun axis(number: Int): Int? = absolutes.getOrNull(number)?.takeIf { it < ABS_COUNT }

    /** Buttons that this controller reports as axes: the D-pad as a hat, and analog triggers. */
    fun axisButtons(axes: FloatArray, before: Set<GamepadButton> = emptySet()): Set<GamepadButton> = buildSet {
        // A trigger rests at one end of its axis, -1, and is pulled toward the other. Before it reports it stands at 0 here, the
        // middle, which is no pull: only what is past it is. One the device does not have stands there for good.
        fun trigger(axis: Int, trigger: GamepadButton) {
            if (axis in absolutes && TriggerPull.pulled((axes[axis] + 1f) / 2f, trigger in before) && (trigger in before || axes[axis] > 0f)) add(trigger)
        }
        if (axes[ABS_HAT0X] < -0.5f) add(GamepadButton.DPAD_LEFT)
        if (axes[ABS_HAT0X] > 0.5f) add(GamepadButton.DPAD_RIGHT)
        if (axes[ABS_HAT0Y] < -0.5f) add(GamepadButton.DPAD_UP)
        if (axes[ABS_HAT0Y] > 0.5f) add(GamepadButton.DPAD_DOWN)
        if (analogTriggers) {
            trigger(ABS_Z, GamepadButton.TRIGGER_LEFT)
            trigger(ABS_RZ, GamepadButton.TRIGGER_RIGHT)
        }
        // An Xbox controller over Bluetooth calls its triggers the brake and the gas, and its right stick Z and RZ.
        trigger(ABS_BRAKE, GamepadButton.TRIGGER_LEFT)
        trigger(ABS_GAS, GamepadButton.TRIGGER_RIGHT)
    }

    /** Whether Z and RZ are triggers. On pads without stick-click and trigger buttons they are the right stick. */
    /**
     * The right stick's horizontal axis (B-029): `ABS_RX` where the triggers are `ABS_Z` and `ABS_RZ` (xpad, and
     * hid-playstation), `ABS_Z` on older layouts that have no analogue triggers there (hid-sony's DualShock 4).
     */
    fun rightStickX(axes: FloatArray): Float = if (analogTriggers) axes[ABS_RX] else if (ABS_Z in absolutes) axes[ABS_Z] else 0f

    /** The axes Reflux reads as sticks: the left one's two, and the right one's across. What is a trigger rests at an end, and is read by where it is. */
    val sticks: Set<Int> get() = setOf(ABS_X, ABS_Y, if (analogTriggers) ABS_RX else ABS_Z)

    private val analogTriggers = BTN_SOUTH in keys && ABS_RX in absolutes && ABS_Z in absolutes && ABS_RZ in absolutes

    companion object {
        const val EVENT_SIZE = 8 // struct js_event: u32 time, s16 value, u8 type, u8 number
        const val EVENT_BUTTON = 0x01
        const val EVENT_AXIS = 0x02
        const val EVENT_INIT = 0x80

        const val ABS_X = 0x00
        const val ABS_Y = 0x01
        const val ABS_Z = 0x02
        const val ABS_RX = 0x03
        const val ABS_RZ = 0x05
        const val ABS_GAS = 0x09
        const val ABS_BRAKE = 0x0A
        const val ABS_HAT0X = 0x10
        const val ABS_HAT0Y = 0x11
        const val ABS_COUNT = 0x40

        private const val BTN_MISC = 0x100
        private const val BTN_JOYSTICK = 0x120
        private const val BTN_GAMEPAD = 0x130
        private const val BTN_SOUTH = 0x130
        private const val BTN_EAST = 0x131
        private const val BTN_NORTH = 0x133
        private const val BTN_WEST = 0x134
        private const val BTN_TL = 0x136
        private const val BTN_TR = 0x137
        private const val BTN_TL2 = 0x138
        private const val BTN_TR2 = 0x139
        private const val BTN_SELECT = 0x13A
        private const val BTN_START = 0x13B
        private const val BTN_MODE = 0x13C
        private const val BTN_THUMBL = 0x13D
        private const val BTN_THUMBR = 0x13E
        private const val BTN_DPAD_UP = 0x220
        private const val BTN_DPAD_DOWN = 0x221
        private const val BTN_DPAD_LEFT = 0x222
        private const val BTN_DPAD_RIGHT = 0x223
        private const val KEY_MAX = 0x2FF

        /** Reads a device's description from its sysfs directory, or returns null when it is not a readable joystick. */
        fun read(device: Path): JoystickLayout? = try {
            val name = Files.readString(device.resolve("name")).trim()
            val vendor = Files.readString(device.resolve("id/vendor")).trim().toInt(16)
            of(
                ControllerFamilies.of(vendor, name),
                bits(Files.readString(device.resolve("capabilities/key"))),
                bits(Files.readString(device.resolve("capabilities/abs"))),
                vendor,
            ).takeIf { it.isController }
        } catch (_: IOException) {
            null
        } catch (_: NumberFormatException) {
            null
        }

        /**
         * The layout of a device with the given key and axis capabilities, numbered the way the kernel's
         * joystick interface numbers them: buttons from `BTN_JOYSTICK` upward first, then the ones below
         * it, and axes in code order.
         */
        fun of(family: ControllerFamily, keyBits: Set<Int>, absBits: Set<Int>, vendorId: Int = 0): JoystickLayout {
            val keys = (BTN_JOYSTICK..KEY_MAX).filter { it in keyBits } + (BTN_MISC until BTN_JOYSTICK).filter { it in keyBits }
            return JoystickLayout(family, keys, absBits.filter { it < ABS_COUNT }.sorted(), NumberedButtons.layoutOf(vendorId, family))
        }

        /** The set bits of a sysfs capability bitmap: hexadecimal words, most significant first. */
        fun bits(bitmap: String, wordBits: Int = if (System.getProperty("os.arch").contains("64")) 64 else 32): Set<Int> {
            val words = bitmap.trim().split(Regex("""\s+""")).filter { it.isNotEmpty() }.reversed()
            return buildSet {
                words.forEachIndexed { index, word ->
                    val value = word.toULong(16)
                    for (bit in 0 until wordBits) if ((value shr bit) and 1uL == 1uL) add(index * wordBits + bit)
                }
            }
        }
    }
}
