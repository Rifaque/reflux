package dev.reflux.desktop.steam

import dev.reflux.desktop.steam.BinaryVdf.Value
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDateTime
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.readBytes
import kotlin.io.path.writeBytes
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** P3: Reflux added to Steam's library as a non-Steam game with its artwork, safely, and taken out again. */
class SteamShortcutsTest {
    private val root: Path = Files.createTempDirectory("reflux-steam")
    private val steam = root.resolve("Steam")
    private val exe = root.resolve("Reflux").resolve("Reflux.exe")
    private var running = false
    private val art = mapOf("p" to byteArrayOf(1), "" to byteArrayOf(2), "_hero" to byteArrayOf(3), "_logo" to byteArrayOf(4), "icon" to byteArrayOf(5))

    private fun shortcuts(time: Int = 0) = SteamShortcuts(steam, exe, exe.parent, { art[it] }, { running }, { LocalDateTime.of(2026, 12, 5, 12, 0, time) })

    private fun account(id: String): Path = steam.resolve("userdata").resolve(id).resolve("config").createDirectories()

    /** Someone's own shortcut, with fields Reflux does not write (a float, a 64-bit value, tags), as Steam keeps them. */
    private val theirs = Value.Map(
        listOf(
            "appid" to Value.Int32(-1_234_567),
            "AppName" to Value.Text("Emulator"),
            "Exe" to Value.Text("\"C:\\Games\\emu.exe\""),
            "StartDir" to Value.Text("\"C:\\Games\\\""),
            "LastPlayTime" to Value.Int32(1_700_000_000),
            "weight" to Value.Raw(0x03, byteArrayOf(0, 0, -128, 63)),
            "big" to Value.Raw(0x07, byteArrayOf(1, 2, 3, 4, 5, 6, 7, 8)),
            "tags" to Value.Map(listOf("0" to Value.Text("Favorite"))),
        ),
    )

    private fun fileWith(vararg entries: Value.Map) = BinaryVdf.write(Value.Map(listOf("shortcuts" to Value.Map(entries.mapIndexed { i, e -> i.toString() to e }))))

    private fun read(account: Path) = BinaryVdf.read(account.resolve("shortcuts.vdf").readBytes())["shortcuts"] as Value.Map

    @Test
    fun theFormatIsReadAndWrittenBackByteForByte() {
        val bytes = fileWith(theirs)
        assertContentEquals(bytes, BinaryVdf.write(BinaryVdf.read(bytes)))
        // As Steam writes an empty library.
        val empty = byteArrayOf(0) + "shortcuts".toByteArray() + byteArrayOf(0, 8, 8)
        assertEquals(Value.Map(listOf("shortcuts" to Value.Map(emptyList()))), BinaryVdf.read(empty))
        assertContentEquals(empty, BinaryVdf.write(BinaryVdf.read(empty)))
    }

    @Test
    fun theIdIsSteamsForANonSteamGame() {
        val id = SteamShortcuts.appId("\"C:\\Program Files\\Reflux\\Reflux.exe\"", "Reflux")
        assertTrue(id and 0x80000000L != 0L, "the top bit is set")
        val crc = java.util.zip.CRC32().apply { update("\"C:\\Program Files\\Reflux\\Reflux.exe\"Reflux".toByteArray()) }.value
        assertEquals(crc or 0x80000000L, id)
    }

    @Test
    fun addingKeepsEveryOtherShortcutAndPlacesTheArtwork() {
        val config = account("12345")
        config.resolve("shortcuts.vdf").writeBytes(fileWith(theirs))
        val tool = shortcuts()
        val outcome = tool.add()
        assertIs<SteamShortcuts.Outcome.Done>(outcome)
        val library = read(config)
        assertEquals(2, library.entries.size)
        assertEquals(theirs, library["0"], "their shortcut, exactly as it was")
        val ours = library["1"] as Value.Map
        assertEquals(Value.Text("Reflux"), ours["AppName"])
        assertEquals(Value.Text("\"$exe\""), ours["Exe"])
        assertEquals(tool.appId, (ours["appid"] as Value.Int32).value.toLong() and 0xFFFFFFFFL)
        val grid = config.resolve("grid")
        for ((slot, bytes) in listOf("p" to 1, "" to 2, "_hero" to 3, "_logo" to 4, "_icon" to 5)) {
            assertContentEquals(byteArrayOf(bytes.toByte()), grid.resolve("${tool.appId}$slot.png").readBytes(), "the $slot image")
        }
        assertEquals(Value.Text(grid.resolve("${tool.appId}_icon.png").toString()), ours["icon"])
        // The file as it was is kept beside it.
        val backups = config.listDirectoryEntries("shortcuts.vdf.reflux-backup-*")
        assertEquals(1, backups.size)
        assertContentEquals(fileWith(theirs), backups.single().readBytes())
        assertFalse(config.listDirectoryEntries().any { it.name.endsWith(".reflux-partial") }, "nothing half-written left")
        assertTrue(tool.present())
    }

    /** Another copy of Reflux in Steam (the installed one, with this copy unpacked elsewhere): same name, another target and ID. */
    @Test
    fun anotherCopysShortcutIsKeptWhenThisOneIsAddedAndRemoved() {
        val config = account("12345")
        val installed = Value.Map(
            listOf(
                "appid" to Value.Int32(SteamShortcuts.appId("\"C:\\Users\\someone\\AppData\\Local\\Programs\\Reflux\\Reflux.exe\"", "Reflux").toInt()),
                "AppName" to Value.Text("Reflux"),
                "Exe" to Value.Text("\"C:\\Users\\someone\\AppData\\Local\\Programs\\Reflux\\Reflux.exe\""),
                "StartDir" to Value.Text("\"C:\\Users\\someone\\AppData\\Local\\Programs\\Reflux\\\""),
                "LastPlayTime" to Value.Int32(1_700_000_000),
            ),
        )
        val before = fileWith(installed)
        config.resolve("shortcuts.vdf").writeBytes(before)
        assertIs<SteamShortcuts.Outcome.Done>(shortcuts().add())
        val library = read(config)
        assertEquals(2, library.entries.size, "the installed copy's shortcut and this one")
        assertEquals(installed, library["0"], "the installed copy's shortcut, exactly as it was")
        assertEquals(Value.Text("\"$exe\""), (library["1"] as Value.Map)["Exe"])
        assertIs<SteamShortcuts.Outcome.Done>(shortcuts(time = 1).remove())
        assertContentEquals(before, config.resolve("shortcuts.vdf").readBytes(), "back to the installed copy's alone, byte for byte")
    }

    @Test
    fun addingTwiceUpdatesTheOneShortcutAndKeepsItsPlayTime() {
        val config = account("12345")
        shortcuts().add()
        val first = read(config)
        // Steam records the play time in its own field; Reflux leaves it.
        val played = Value.Map(first.entries.map { (k, v) -> k to Value.Map((v as Value.Map).entries.map { (key, value) -> if (key == "LastPlayTime") key to Value.Int32(1_800_000_000) else key to value }) })
        config.resolve("shortcuts.vdf").writeBytes(BinaryVdf.write(Value.Map(listOf("shortcuts" to played))))
        shortcuts(time = 1).add()
        val library = read(config)
        assertEquals(1, library.entries.size, "one Reflux, not two")
        assertEquals(Value.Int32(1_800_000_000), (library["0"] as Value.Map)["LastPlayTime"])
    }

    @Test
    fun removingTakesOutOnlyRefluxAndItsImages() {
        val config = account("12345")
        config.resolve("shortcuts.vdf").writeBytes(fileWith(theirs))
        val tool = shortcuts()
        tool.add()
        val someoneElses = config.resolve("grid").resolve("999p.png").also { it.writeBytes(byteArrayOf(9)) }
        val outcome = shortcuts(time = 1).remove()
        assertIs<SteamShortcuts.Outcome.Done>(outcome)
        val library = read(config)
        assertEquals(listOf("0" to theirs), library.entries, "theirs, renumbered from 0, and nothing else")
        assertTrue(config.resolve("grid").listDirectoryEntries().none { it.name.startsWith(tool.appId.toString()) })
        assertTrue(someoneElses.exists(), "an image that is not Reflux's stays")
        assertFalse(tool.present())
        assertIs<SteamShortcuts.Outcome.Refused>(tool.remove(), "nothing to remove the second time")
    }

    @Test
    fun nothingIsChangedWhileSteamRuns() {
        val config = account("12345")
        val before = fileWith(theirs)
        config.resolve("shortcuts.vdf").writeBytes(before)
        running = true
        val outcome = shortcuts().add()
        assertIs<SteamShortcuts.Outcome.Refused>(outcome)
        assertTrue("Close Steam" in outcome.message)
        assertContentEquals(before, config.resolve("shortcuts.vdf").readBytes())
        assertFalse(config.resolve("grid").exists())
        assertEquals(1, config.listDirectoryEntries().size, "no backup either: nothing was done")
    }

    @Test
    fun everyAccountGetsItAndAnAccountWithoutAFileGetsOne() {
        val one = account("111")
        val two = account("222")
        one.resolve("shortcuts.vdf").writeBytes(fileWith(theirs))
        steam.resolve("userdata").resolve("0").resolve("config").createDirectories()
        val outcome = shortcuts().add()
        assertEquals(2, (outcome as SteamShortcuts.Outcome.Done).accounts, "the placeholder account 0 is not one")
        assertEquals(2, read(one).entries.size)
        assertEquals(1, read(two).entries.size)
    }

    @Test
    fun withoutSteamNothingIsTouched() {
        val outcome = SteamShortcuts(null, exe, exe.parent, { art[it] }, { false }).add()
        assertIs<SteamShortcuts.Outcome.Refused>(outcome)
        assertFalse(SteamShortcuts(null, exe, exe.parent, { art[it] }, { false }).present())
        assertNull(SteamShortcuts.locate(env = { null }, home = root, windowsRegistry = { null }).takeIf { !System.getProperty("os.name").startsWith("Windows") })
    }

    @Test
    fun aFileThatIsNotSteamsFormatIsRefusedNotRewritten() {
        val config = account("12345")
        val garbage = "not a vdf".toByteArray()
        config.resolve("shortcuts.vdf").writeBytes(garbage)
        val failure = runCatching { shortcuts().add() }.exceptionOrNull()
        assertIs<IllegalArgumentException>(failure)
        assertContentEquals(garbage, config.resolve("shortcuts.vdf").readBytes())
    }
}
