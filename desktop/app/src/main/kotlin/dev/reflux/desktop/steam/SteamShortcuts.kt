package dev.reflux.desktop.steam

import dev.reflux.desktop.engine.monitor.appImageFile
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.zip.CRC32
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.readBytes

/**
 * Steam's binary key-value format, as `userdata/<account>/config/shortcuts.vdf` keeps the non-Steam games of a library
 * (RC 1 Part 2, P3). Every entry is read and written back as it was, whatever its type, so a file Reflux touches loses nothing
 * of anyone else's shortcuts: a map (0x00), a string (0x01), a 32-bit integer (0x02), a float (0x03), a pointer (0x04), a wide
 * string (0x05), a colour (0x06) or a 64-bit integer (0x07); 0x08 ends a map.
 */
internal object BinaryVdf {
    sealed interface Value {
        data class Map(val entries: List<Pair<String, Value>>) : Value {
            operator fun get(key: String): Value? = entries.firstOrNull { it.first.equals(key, ignoreCase = true) }?.second
        }

        data class Text(val text: String) : Value

        data class Int32(val value: Int) : Value

        /** Any other type, kept as its bytes. */
        data class Raw(val type: Int, val bytes: ByteArray) : Value {
            override fun equals(other: Any?) = other is Raw && other.type == type && other.bytes.contentEquals(bytes)

            override fun hashCode() = 31 * type + bytes.contentHashCode()
        }
    }

    private const val MAP = 0x00
    private const val TEXT = 0x01
    private const val INT32 = 0x02
    private const val END = 0x08

    /** The file's top map. Throws [IllegalArgumentException] for bytes that are not this format; nothing is guessed. */
    fun read(bytes: ByteArray): Value.Map {
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val top = try {
            map(buffer)
        } catch (e: java.nio.BufferUnderflowException) {
            throw IllegalArgumentException("Not Steam's format: it ends in the middle of an entry", e)
        }
        // A file ends with its top map's end; some writers add one more.
        while (buffer.hasRemaining()) require(buffer.get().toInt() == END) { "Unexpected bytes after the end at ${buffer.position()}" }
        return top
    }

    private fun map(buffer: ByteBuffer): Value.Map {
        val entries = mutableListOf<Pair<String, Value>>()
        while (true) {
            require(buffer.hasRemaining()) { "A map without its end" }
            val type = buffer.get().toInt() and 0xFF
            if (type == END) return Value.Map(entries)
            val key = text(buffer)
            entries += key to when (type) {
                MAP -> map(buffer)
                TEXT -> Value.Text(text(buffer))
                INT32 -> Value.Int32(buffer.int)
                0x03, 0x04, 0x06 -> Value.Raw(type, ByteArray(4).also { buffer.get(it) })
                0x07 -> Value.Raw(type, ByteArray(8).also { buffer.get(it) })
                0x05 -> Value.Raw(type, wide(buffer))
                else -> throw IllegalArgumentException("Unknown type $type at ${buffer.position() - 1}")
            }
        }
    }

    private fun text(buffer: ByteBuffer): String {
        val start = buffer.position()
        while (buffer.get().toInt() != 0) Unit
        return String(buffer.array(), start, buffer.position() - start - 1, Charsets.UTF_8)
    }

    private fun wide(buffer: ByteBuffer): ByteArray {
        val start = buffer.position()
        while (buffer.short.toInt() != 0) Unit
        return buffer.array().copyOfRange(start, buffer.position())
    }

    fun write(top: Value.Map): ByteArray {
        val out = ByteArrayOutputStream()
        fun text(s: String) {
            out.write(s.toByteArray(Charsets.UTF_8))
            out.write(0)
        }
        fun body(map: Value.Map) {
            for ((key, value) in map.entries) {
                when (value) {
                    is Value.Map -> { out.write(MAP); text(key); body(value) }
                    is Value.Text -> { out.write(TEXT); text(key); text(value.text) }
                    is Value.Int32 -> { out.write(INT32); text(key); out.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value.value).array()) }
                    is Value.Raw -> { out.write(value.type); text(key); out.write(value.bytes) }
                }
            }
            out.write(END)
        }
        body(top)
        return out.toByteArray()
    }
}

/**
 * Reflux in Steam's library as a non-Steam game, with its artwork (P3). What Steam's own "Add a Non-Steam Game" writes, and the
 * artwork its "Set custom artwork" would place, done for every Steam account on this computer:
 * - a shortcut in `userdata/<account>/config/shortcuts.vdf`, beside the others, which are kept exactly as they were;
 * - the five images in `userdata/<account>/config/grid/`, named by the shortcut's ID: `<id>p.png` the cover, `<id>.png` the
 *   wide capsule, `<id>_hero.png` the banner, `<id>_logo.png` the name over it; the icon is the shortcut's own `icon` field.
 *
 * Steam reads these files when it starts and writes them while it runs, so nothing is changed while it is running. Before a
 * change the file is copied beside itself (`shortcuts.vdf.reflux-backup-<time>`), and the new file is written whole and then
 * moved over the old. [remove] takes out only Reflux's shortcut and the images Reflux put there. Steam has no field for a
 * description of a non-Steam game: its page shows the name, the artwork and the play time, and that is what is set.
 */
internal class SteamShortcuts(
    /** Steam's folder (the one with `userdata`), or null where Steam is not installed. */
    private val steam: Path?,
    /** What Steam is told to start, and where. */
    private val exe: Path,
    private val startDir: Path,
    /** The artwork by slot: "p", "", "_hero", "_logo", "icon"; each a PNG. */
    private val artwork: (String) -> ByteArray?,
    /** Whether Steam is running now. */
    private val running: () -> Boolean,
    private val now: () -> LocalDateTime = LocalDateTime::now,
) {
    sealed interface Outcome {
        val message: String

        data class Done(override val message: String, val accounts: Int) : Outcome

        data class Refused(override val message: String) : Outcome
    }

    /** The shortcut's ID in Steam, as Steam derives one for a non-Steam game: the CRC-32 of its target and its name, top bit set. */
    val appId: Long get() = appId(quoted(exe), NAME)

    /** The Steam accounts on this computer whose library can hold a shortcut. */
    fun accounts(): List<Path> {
        val userdata = steam?.resolve("userdata")?.takeIf { it.isDirectory() } ?: return emptyList()
        return userdata.listDirectoryEntries().filter { it.isDirectory() && it.name.all(Char::isDigit) && it.name != "0" && it.resolve("config").isDirectory() }.sortedBy { it.name }
    }

    /** Whether Reflux's shortcut is in at least one account's library. */
    fun present(): Boolean = accounts().any { account -> shortcutsOf(account)?.let { find(it) != null } == true }

    fun add(): Outcome {
        val accounts = accounts()
        if (accounts.isEmpty()) return Outcome.Refused("Steam isn't set up on this computer, or no one has signed in to it yet.")
        if (running()) return Outcome.Refused("Close Steam first, then try again. Steam keeps its library open while it runs.")
        for (account in accounts) {
            val config = account.resolve("config")
            val file = config.resolve(FILE)
            val top = if (file.exists()) BinaryVdf.read(file.readBytes()) else BinaryVdf.Value.Map(listOf("shortcuts" to BinaryVdf.Value.Map(emptyList())))
            val shortcuts = top["shortcuts"] as? BinaryVdf.Value.Map ?: BinaryVdf.Value.Map(emptyList())
            val grid = config.resolve("grid").also { Files.createDirectories(it) }
            val icon = artwork("icon")?.let { bytes -> grid.resolve("${appId}_icon.png").also { write(it, bytes) } }
            val ours = entry(icon)
            val index = find(shortcuts)
            val entries = shortcuts.entries.toMutableList()
            if (index != null) {
                entries[index] = entries[index].first to merge(entries[index].second as BinaryVdf.Value.Map, ours)
            } else {
                val next = (entries.mapNotNull { it.first.toIntOrNull() }.maxOrNull() ?: -1) + 1
                entries += next.toString() to ours
            }
            replace(file, BinaryVdf.write(BinaryVdf.Value.Map(top.entries.filter { it.first != "shortcuts" } + ("shortcuts" to BinaryVdf.Value.Map(renumber(entries))))))
            for (slot in listOf("p", "", "_hero", "_logo")) artwork(slot)?.let { write(grid.resolve("$appId$slot.png"), it) }
        }
        val count = accounts.size
        return Outcome.Done(
            "Reflux is in Steam's library${if (count > 1) " for the $count Steam accounts on this computer" else ""}, with its artwork. Start Steam to see it.",
            count,
        )
    }

    fun remove(): Outcome {
        val accounts = accounts()
        if (accounts.isEmpty()) return Outcome.Refused("Steam isn't set up on this computer.")
        if (running()) return Outcome.Refused("Close Steam first, then try again. Steam keeps its library open while it runs.")
        var removed = 0
        for (account in accounts) {
            val config = account.resolve("config")
            val file = config.resolve(FILE)
            if (!file.exists()) continue
            val top = BinaryVdf.read(file.readBytes())
            val shortcuts = top["shortcuts"] as? BinaryVdf.Value.Map ?: continue
            val index = find(shortcuts) ?: continue
            val entries = shortcuts.entries.toMutableList().also { it.removeAt(index) }
            replace(file, BinaryVdf.write(BinaryVdf.Value.Map(top.entries.map { if (it.first == "shortcuts") it.first to BinaryVdf.Value.Map(renumber(entries)) else it })))
            for (slot in listOf("p", "", "_hero", "_logo", "_icon")) Files.deleteIfExists(config.resolve("grid").resolve("$appId$slot.png"))
            removed++
        }
        return if (removed == 0) Outcome.Refused("Reflux isn't in Steam's library.") else Outcome.Done("Reflux is no longer in Steam's library. Its backup is kept beside Steam's file.", removed)
    }

    private fun shortcutsOf(account: Path): BinaryVdf.Value.Map? {
        val file = account.resolve("config").resolve(FILE)
        if (!file.exists()) return null
        return runCatching { BinaryVdf.read(file.readBytes())["shortcuts"] as? BinaryVdf.Value.Map }.getOrNull()
    }

    /** Reflux's shortcut among [shortcuts]: by its ID, or (where Steam gave it another) by its name and Reflux's own target. */
    private fun find(shortcuts: BinaryVdf.Value.Map): Int? = shortcuts.entries.indexOfFirst { (_, value) ->
        val map = value as? BinaryVdf.Value.Map ?: return@indexOfFirst false
        val id = (map["appid"] as? BinaryVdf.Value.Int32)?.value?.toLong()?.and(0xFFFFFFFFL)
        val name = (map["AppName"] as? BinaryVdf.Value.Text)?.text
        val target = (map["Exe"] as? BinaryVdf.Value.Text)?.text
        id == appId || (name == NAME && target == quoted(exe))
    }.takeIf { it >= 0 }

    private fun entry(icon: Path?) = BinaryVdf.Value.Map(
        listOf(
            "appid" to BinaryVdf.Value.Int32(appId.toInt()),
            "AppName" to BinaryVdf.Value.Text(NAME),
            "Exe" to BinaryVdf.Value.Text(quoted(exe)),
            "StartDir" to BinaryVdf.Value.Text(quoted(startDir)),
            "icon" to BinaryVdf.Value.Text(icon?.toString().orEmpty()),
            "ShortcutPath" to BinaryVdf.Value.Text(""),
            "LaunchOptions" to BinaryVdf.Value.Text(""),
            "IsHidden" to BinaryVdf.Value.Int32(0),
            "AllowDesktopConfig" to BinaryVdf.Value.Int32(1),
            "AllowOverlay" to BinaryVdf.Value.Int32(1),
            "OpenVR" to BinaryVdf.Value.Int32(0),
            "Devkit" to BinaryVdf.Value.Int32(0),
            "DevkitGameID" to BinaryVdf.Value.Text(""),
            "DevkitOverrideAppID" to BinaryVdf.Value.Int32(0),
            "LastPlayTime" to BinaryVdf.Value.Int32(0),
            "FlatpakAppID" to BinaryVdf.Value.Text(""),
            "tags" to BinaryVdf.Value.Map(emptyList()),
        ),
    )

    /** An existing shortcut brought up to date: Reflux's fields replaced, everything else Steam or the viewer set kept (play time, tags). */
    private fun merge(old: BinaryVdf.Value.Map, ours: BinaryVdf.Value.Map): BinaryVdf.Value.Map {
        val replaced = setOf("appid", "AppName", "Exe", "StartDir", "icon")
        val kept = old.entries.map { (key, value) -> if (replaced.any { it.equals(key, ignoreCase = true) }) key to ours[key]!! else key to value }
        val missing = ours.entries.filter { (key, _) -> kept.none { it.first.equals(key, ignoreCase = true) } }
        return BinaryVdf.Value.Map(kept + missing)
    }

    private fun renumber(entries: List<Pair<String, BinaryVdf.Value>>) = entries.mapIndexed { index, (_, value) -> index.toString() to value }

    /** [file] replaced by [bytes]: the old one copied aside first, the new one written beside it and moved over it. */
    private fun replace(file: Path, bytes: ByteArray) {
        if (file.exists()) Files.copy(file, file.resolveSibling("$FILE.reflux-backup-${now().format(STAMP)}"), StandardCopyOption.REPLACE_EXISTING)
        write(file, bytes)
    }

    private fun write(file: Path, bytes: ByteArray) {
        val partial = file.resolveSibling(file.name + ".reflux-partial")
        Files.write(partial, bytes)
        Files.move(partial, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }

    companion object {
        const val NAME = "Reflux"
        const val FILE = "shortcuts.vdf"
        private val STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")

        fun quoted(path: Path) = "\"$path\""

        /** Steam's ID for a non-Steam game whose target is [exe] (quoted, as Steam keeps it) and whose name is [name]. */
        fun appId(exe: String, name: String): Long = CRC32().apply { update((exe + name).toByteArray(Charsets.UTF_8)) }.value or 0x80000000L

        /** Where Steam is on this computer: the folder with `userdata`, or null. */
        fun locate(env: (String) -> String? = System::getenv, home: Path = Path.of(System.getProperty("user.home")), windowsRegistry: () -> String? = ::registrySteamPath): Path? {
            val windows = System.getProperty("os.name").orEmpty().startsWith("Windows")
            val candidates = if (windows) {
                listOfNotNull(windowsRegistry()?.let(Path::of), env("ProgramFiles(x86)")?.let { Path.of(it, "Steam") }, Path.of("C:\\Program Files (x86)\\Steam"))
            } else {
                listOf(home.resolve(".steam/steam"), home.resolve(".local/share/Steam"), home.resolve(".var/app/com.valvesoftware.Steam/.local/share/Steam"))
            }
            return candidates.firstOrNull { it.resolve("userdata").isDirectory() }
        }

        /** Whether a Steam client is running for this user. */
        fun steamRunning(): Boolean = ProcessHandle.allProcesses().anyMatch { process ->
            val command = process.info().command().orElse("").substringAfterLast('/').substringAfterLast('\\')
            command.equals("steam.exe", ignoreCase = true) || command == "steam" || command == "steamwebhelper" || command.equals("steamwebhelper.exe", ignoreCase = true)
        }

        private fun registrySteamPath(): String? = runCatching {
            val process = ProcessBuilder("reg", "query", "HKCU\\Software\\Valve\\Steam", "/v", "SteamPath").redirectErrorStream(true).start()
            val out = process.inputStream.bufferedReader().readText()
            process.waitFor()
            Regex("SteamPath\\s+REG_SZ\\s+(.+)").find(out)?.groupValues?.get(1)?.trim()?.replace('/', '\\')
        }.getOrNull()
    }
}

/** [SteamShortcuts] for the Reflux that is running, with the artwork it carries (P3). */
internal class DesktopSteamLibrary(private val shortcuts: SteamShortcuts) : dev.reflux.ui.state.SteamLibrary {
    override fun present(): Boolean = runCatching { shortcuts.present() }.getOrDefault(false)

    override fun add(): dev.reflux.ui.state.SteamChange = change { shortcuts.add() }

    override fun remove(): dev.reflux.ui.state.SteamChange = change { shortcuts.remove() }

    private fun change(action: () -> SteamShortcuts.Outcome) = runCatching(action).fold(
        { dev.reflux.ui.state.SteamChange(it is SteamShortcuts.Outcome.Done, it.message) },
        // Steam's file in a form Reflux does not read, or a folder it may not write: nothing was changed, and that is said.
        { dev.reflux.ui.state.SteamChange(false, "Steam's library couldn't be changed, so it was left as it was.") },
    )

    companion object {
        private val SLOTS = mapOf("p" to "steam-grid-600x900.png", "" to "steam-wide-920x430.png", "_hero" to "steam-hero-3840x1240.png", "_logo" to "steam-logo-1280x264.png", "icon" to "steam-icon-256.png")

        /**
         * Offered where Reflux runs from its own launcher (an installed or unpacked Reflux, not a development run through Java)
         * and Steam is installed; null otherwise.
         */
        fun forThisReflux(): DesktopSteamLibrary? {
            val command = ProcessHandle.current().info().command().orElse(null) ?: return null
            if (!Path.of(command).fileName.toString().startsWith("Reflux", ignoreCase = true)) return null
            // From an AppImage, Steam is given the file, not the mounted folder that goes when Reflux exits.
            val launcher = Path.of(appImageFile(command) ?: command)
            val steam = SteamShortcuts.locate() ?: return null
            val artwork: (String) -> ByteArray? = { slot -> SLOTS[slot]?.let { DesktopSteamLibrary::class.java.getResourceAsStream("/steam/$it")?.use { stream -> stream.readBytes() } } }
            return DesktopSteamLibrary(SteamShortcuts(steam, launcher, launcher.parent, artwork, SteamShortcuts::steamRunning))
        }
    }
}
