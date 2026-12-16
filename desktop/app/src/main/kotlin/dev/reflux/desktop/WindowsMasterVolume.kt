package dev.reflux.desktop

import com.sun.jna.Callback
import com.sun.jna.CallbackReference
import com.sun.jna.Function
import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.PointerByReference
import dev.reflux.core.playback.MasterVolume
import dev.reflux.core.playback.SystemVolume
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

/**
 * The master volume on Windows (PLAY-17, D-58): the default render endpoint's `IAudioEndpointVolume`, through Core Audio
 * and JNA's raw calls on COM vtables (no jna-platform).
 *
 * One thread of Reflux's own owns every COM object: it joins the multithreaded apartment, binds the default endpoint,
 * writes, rebinds and releases. The system calls back on threads of its own: those callbacks only read what they are
 * given and hand work to the owner thread, and never call COM. A write carries an event context that is this process's
 * GUID with the write's number in it, so the system's report of it is known as ours, and a late report of an older write
 * never replaces a newer one. A change of the default output device (`IMMNotificationClient`), or a device appearing while
 * there was none, rebinds and is published as an outside change. Every failure is recorded once and leaves [volume] null.
 */
internal class WindowsMasterVolume(private val record: (String) -> Unit) : SystemVolume {
    private val flows = MasterVolumeFlows()
    private val sequence = WriteSequence()
    private val tasks = LinkedBlockingQueue<() -> Unit>()
    private val context = UUID.randomUUID()
    private var said = false

    @Volatile private var closed = false

    // Owner thread only.
    private var enumerator: Pointer? = null
    private var endpoint: Pointer? = null
    private var registered = false

    // The objects the system calls into, kept so that they are never collected while registered.
    private val volumeCallback = ComCallback(IID_AUDIO_ENDPOINT_VOLUME_CALLBACK, 4, arrayOf(::onNotify))
    private val deviceCallback = ComCallback(IID_NOTIFICATION_CLIENT, 8, arrayOf(::onDeviceStateChanged, ::onDeviceAdded, ::onDeviceRemoved, ::onDefaultChanged, ::onPropertyChanged))

    override val volume: StateFlow<MasterVolume?> get() = flows.volume
    override val outsideChanges: Flow<MasterVolume> get() = flows.outsideChanges

    private val owner = Thread(::own, "reflux-master-volume").apply { isDaemon = true; start() }

    override fun setLevel(level: Int) {
        if (closed) return
        val known = volume.value ?: return
        val number = sequence.next()
        flows.own(known.copy(level = level.coerceIn(0, 100)))
        tasks.add { write(number) { endpoint, tag -> call(endpoint, SET_SCALAR, MasterVolumeScale.toScalar(level), tag) } }
    }

    override fun setMuted(muted: Boolean) {
        if (closed) return
        val known = volume.value ?: return
        val number = sequence.next()
        flows.own(known.copy(muted = muted))
        tasks.add { write(number) { endpoint, tag -> call(endpoint, SET_MUTE, if (muted) 1 else 0, tag) } }
    }

    override fun close() {
        if (closed) return
        closed = true
        tasks.add { }
        owner.join(3000)
    }

    // ---- the owner thread

    private fun own() {
        val ole = try {
            Native.load("ole32", Ole32::class.java)
        } catch (e: Throwable) {
            fail("Core Audio could not be loaded", e)
            return
        }
        val initialised = ole.CoInitializeEx(null, COINIT_MULTITHREADED) >= 0
        try {
            tasks.add { bind(published = false) }
            while (!closed) {
                val task = tasks.poll(1, TimeUnit.SECONDS) ?: continue
                try {
                    task()
                } catch (e: Throwable) {
                    fail("The system volume could not be reached", e)
                    release(endpointOnly = true)
                    flows.unreachable()
                }
            }
        } finally {
            release(endpointOnly = false)
            if (initialised) ole.CoUninitialize()
        }
    }

    /** Finds the default render endpoint, follows it and reads it; [published] says to tell of the reading as an outside change. */
    private fun bind(published: Boolean) {
        release(endpointOnly = true)
        val devices = enumerator ?: create().also { enumerator = it }
        val device = PointerByReference()
        val found = call(devices, GET_DEFAULT_ENDPOINT, E_RENDER, E_MULTIMEDIA, device)
        if (found < 0) {
            flows.unreachable() // no output device: the next device event tries again
            return
        }
        val deviceObject = device.value
        try {
            val out = PointerByReference()
            check(call(deviceObject, ACTIVATE, guid(IID_AUDIO_ENDPOINT_VOLUME), CLSCTX_ALL, null, out) >= 0) { "no endpoint volume" }
            endpoint = out.value
        } finally {
            call(deviceObject, RELEASE)
        }
        val reading = read(endpoint!!)
        check(call(endpoint!!, REGISTER_CONTROL_CHANGE_NOTIFY, volumeCallback.pointer) >= 0) { "not notified" }
        registered = true
        if (published) flows.outside(reading) else flows.own(reading)
    }

    private fun create(): Pointer {
        val out = PointerByReference()
        val ole = Native.load("ole32", Ole32::class.java)
        check(ole.CoCreateInstance(guid(CLSID_MM_DEVICE_ENUMERATOR), null, CLSCTX_ALL, guid(IID_MM_DEVICE_ENUMERATOR), out) >= 0) { "no device enumerator" }
        val created = out.value
        check(call(created, REGISTER_ENDPOINT_NOTIFICATION, deviceCallback.pointer) >= 0) { "devices not followed" }
        return created
    }

    private fun read(endpoint: Pointer): MasterVolume {
        val scalar = Memory(4)
        val mute = Memory(4)
        check(call(endpoint, GET_SCALAR, scalar) >= 0 && call(endpoint, GET_MUTE, mute) >= 0) { "volume not readable" }
        return MasterVolume(MasterVolumeScale.fromScalar(scalar.getFloat(0)), mute.getInt(0) != 0)
    }

    private fun write(number: Long, action: (Pointer, Pointer) -> Int) {
        val target = endpoint ?: return
        val tag = guid(context, number)
        check(action(target, tag) >= 0) { "volume not writable" }
    }

    private fun release(endpointOnly: Boolean) {
        endpoint?.let { target ->
            if (registered) runCatching { call(target, UNREGISTER_CONTROL_CHANGE_NOTIFY, volumeCallback.pointer) }
            runCatching { call(target, RELEASE) }
        }
        endpoint = null
        registered = false
        if (!endpointOnly) {
            enumerator?.let { devices ->
                runCatching { call(devices, UNREGISTER_ENDPOINT_NOTIFICATION, deviceCallback.pointer) }
                runCatching { call(devices, RELEASE) }
            }
            enumerator = null
        }
    }

    private fun fail(what: String, cause: Throwable) {
        if (said) return
        said = true
        record("$what (${cause::class.simpleName}: ${cause.message})")
    }

    // ---- the system's callbacks (its own threads: no COM here)

    /** AUDIO_VOLUME_NOTIFICATION_DATA: the event context (16 bytes), the mute flag, the master scalar. */
    private fun onNotify(data: Long, unused1: Long, unused2: Long): Int {
        try {
            val notification = Pointer(data)
            val mine = ownedNumber(notification.getByteArray(0, 16))
            val reading = MasterVolume(MasterVolumeScale.fromScalar(notification.getFloat(20)), notification.getInt(16) != 0)
            when {
                mine == null -> flows.outside(reading)
                sequence.isStale(mine) -> Unit
                else -> flows.own(reading)
            }
        } catch (_: Throwable) {
            // A report that cannot be read is skipped.
        }
        return S_OK
    }

    private fun onDeviceStateChanged(id: Long, state: Long, unused: Long): Int = retryWhenNone()

    private fun onDeviceAdded(id: Long, unused1: Long, unused2: Long): Int = retryWhenNone()

    private fun onDeviceRemoved(id: Long, unused1: Long, unused2: Long): Int = retryWhenNone()

    private fun onPropertyChanged(id: Long, key: Long, unused: Long): Int = S_OK

    private fun onDefaultChanged(flow: Long, role: Long, id: Long): Int {
        if (flow.toInt() == E_RENDER && role.toInt() == E_MULTIMEDIA) tasks.add { bind(published = true) }
        return S_OK
    }

    private fun retryWhenNone(): Int {
        if (volume.value == null) tasks.add { bind(published = true) }
        return S_OK
    }

    private fun ownedNumber(tag: ByteArray): Long? {
        val own = guid(context, 0).getByteArray(0, 16)
        if (tag.size != 16 || !tag.copyOfRange(4, 16).contentEquals(own.copyOfRange(4, 16))) return null
        return java.nio.ByteBuffer.wrap(tag, 0, 4).order(java.nio.ByteOrder.LITTLE_ENDIAN).int.toLong() and 0xFFFFFFFFL
    }

    private interface Ole32 : Library {
        fun CoInitializeEx(reserved: Pointer?, flags: Int): Int
        fun CoUninitialize()
        fun CoCreateInstance(clsid: Pointer, outer: Pointer?, context: Int, iid: Pointer, out: PointerByReference): Int
    }

    /**
     * A COM object of Reflux's own with the methods of IUnknown and then [methods], each given the call's first three
     * arguments after `this` as raw 64-bit register values (an int argument has to be narrowed by the method). Its memory and function
     * pointers stay referenced here; AddRef and Release count nothing, as the object lives as long as this does.
     */
    private class ComCallback(private val iid: String, count: Int, methods: Array<(Long, Long, Long) -> Int>) {
        private val query = object : QueryInterface {
            override fun invoke(self: Pointer, riid: Pointer, out: Pointer?): Int {
                val wanted = riid.getByteArray(0, 16)
                if (!wanted.contentEquals(guidBytes(iid)) && !wanted.contentEquals(guidBytes(IID_UNKNOWN))) {
                    out?.setPointer(0, null)
                    return E_NOINTERFACE
                }
                out?.setPointer(0, self)
                return S_OK
            }
        }
        private val counted = object : Counted {
            override fun invoke(self: Pointer): Int = 1
        }
        private val adapters: List<Method> = methods.map { method ->
            object : Method {
                override fun invoke(self: Pointer, a1: Long, a2: Long, a3: Long): Int = method(a1, a2, a3)
            }
        }
        private val table = Memory(8L * count).also { table ->
            table.setPointer(0, CallbackReference.getFunctionPointer(query))
            table.setPointer(8, CallbackReference.getFunctionPointer(counted))
            table.setPointer(16, CallbackReference.getFunctionPointer(counted))
            adapters.forEachIndexed { index, cb -> table.setPointer(8L * (3 + index), CallbackReference.getFunctionPointer(cb)) }
        }
        val pointer: Pointer = Memory(8).also { it.setPointer(0, table) }
    }

    // JNA needs a distinct interface type per signature.
    private interface Counted : Callback { fun invoke(self: Pointer): Int }
    private interface QueryInterface : Callback { fun invoke(self: Pointer, riid: Pointer, out: Pointer?): Int }
    private interface Method : Callback { fun invoke(self: Pointer, a1: Long, a2: Long, a3: Long): Int }

    companion object {
        private const val IID_UNKNOWN = "00000000-0000-0000-C000-000000000046"
        private const val CLSID_MM_DEVICE_ENUMERATOR = "BCDE0395-E52F-467C-8E3D-C4579291692E"
        private const val IID_MM_DEVICE_ENUMERATOR = "A95664D2-9614-4F35-A746-DE8DB63617E6"
        private const val IID_AUDIO_ENDPOINT_VOLUME = "5CDF2C82-841E-4546-9722-0CF74078229A"
        private const val IID_AUDIO_ENDPOINT_VOLUME_CALLBACK = "657804FA-D6AD-4496-8A60-352752AF4F89"
        private const val IID_NOTIFICATION_CLIENT = "7991EEC9-7E89-4D85-8390-6C703CEC60C0"

        private const val COINIT_MULTITHREADED = 0
        private const val CLSCTX_ALL = 23
        private const val E_RENDER = 0
        private const val E_MULTIMEDIA = 1
        private const val S_OK = 0
        private const val E_NOINTERFACE = 0x80004002.toInt()

        // Vtable slots.
        private const val RELEASE = 2
        private const val GET_DEFAULT_ENDPOINT = 4
        private const val REGISTER_ENDPOINT_NOTIFICATION = 6
        private const val UNREGISTER_ENDPOINT_NOTIFICATION = 7
        private const val ACTIVATE = 3
        private const val REGISTER_CONTROL_CHANGE_NOTIFY = 3
        private const val UNREGISTER_CONTROL_CHANGE_NOTIFY = 4
        private const val SET_SCALAR = 7
        private const val GET_SCALAR = 9
        private const val SET_MUTE = 14
        private const val GET_MUTE = 15

        /** A call of the COM method in [slot] of [obj]'s vtable. */
        private fun call(obj: Pointer, slot: Int, vararg args: Any?): Int {
            val method = Function.getFunction(obj.getPointer(0).getPointer(8L * slot), Function.C_CONVENTION)
            return method.invokeInt(arrayOf<Any?>(obj, *args))
        }

        private fun guidBytes(text: String): ByteArray {
            val hex = text.replace("-", "")
            val raw = ByteArray(16) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
            // Data1 to Data3 are little-endian in memory.
            return byteArrayOf(raw[3], raw[2], raw[1], raw[0], raw[5], raw[4], raw[7], raw[6]) + raw.copyOfRange(8, 16)
        }

        private fun guid(text: String): Pointer = Memory(16).also { it.write(0, guidBytes(text), 0, 16) }

        /** This process's [context] with [number] in Data1. */
        private fun guid(context: UUID, number: Long): Pointer {
            val bytes = guidBytes(context.toString())
            val data1 = java.nio.ByteBuffer.allocate(4).order(java.nio.ByteOrder.LITTLE_ENDIAN).putInt(number.toInt()).array()
            return Memory(16).also { it.write(0, data1 + bytes.copyOfRange(4, 16), 0, 16) }
        }
    }
}
