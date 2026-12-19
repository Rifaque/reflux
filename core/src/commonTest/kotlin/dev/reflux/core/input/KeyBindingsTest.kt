package dev.reflux.core.input

import dev.reflux.core.input.KeyBindings.Command
import dev.reflux.core.input.KeyBindings.Result
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** PERS-03: conflicts, reserved keys, reset and what is kept (AC-PERS-03-1, AC-PERS-03-2). */
class KeyBindingsTest {
    private val none = KeyBindings.none

    private fun KeyBindings.assigned(command: Command, key: Key, replace: Boolean = false) = assertIs<Result.Assigned>(assign(command, key, replace)).bindings

    @Test
    fun withNothingChangedEveryKeyDoesWhatItAlwaysDid() {
        for (context in InputContext.entries) for (key in Key.entries) assertEquals(InputMapping.map(key, context), none.action(key, context), "$key in $context")
        assertEquals("", none.encode())
    }

    @Test
    fun aChangedKeyWorksAtOnceAndTheOldOneStopsAndTheHintFollows() {
        val bindings = none.clear(Command.MUTE, Key.M).assigned(Command.MUTE, Key.COMMA, replace = true)
        assertEquals(SemanticAction.MUTE, bindings.action(Key.COMMA, InputContext.BROWSE))
        assertEquals(SemanticAction.MUTE, bindings.action(Key.COMMA, InputContext.PLAYBACK))
        assertNull(bindings.action(Key.M, InputContext.BROWSE), "the old key does nothing")
        assertNull(bindings.action(Key.M, InputContext.PLAYBACK))
        assertEquals(", or Mute", bindings.hint(Command.MUTE), "the hint says what works now")
        assertNull(bindings.hint(Command.SPEED_DOWN), "and the command that lost the key says it has none")
    }

    @Test
    fun aKeyInUseSaysByWhatAndIsTakenOnlyWhenAsked() {
        val clash = assertIs<Result.InUse>(none.assign(Command.FULLSCREEN, Key.M))
        assertEquals(Command.MUTE, clash.by)
        val taken = none.assigned(Command.FULLSCREEN, Key.M, replace = true)
        assertEquals(SemanticAction.FULLSCREEN, taken.action(Key.M, InputContext.PLAYBACK))
        assertTrue(Key.M !in taken.keysOf(Command.MUTE))
        assertTrue(Key.F in taken.keysOf(Command.FULLSCREEN) && Key.M in taken.keysOf(Command.FULLSCREEN))
    }

    @Test
    fun theSameKeyMayDoDifferentThingsInTheBrowserAndThePlayer() {
        // J seeks back while playing and nothing while browsing: it may be given a page command without taking the seek away.
        val bindings = none.assigned(Command.GO_HOME, Key.J)
        assertEquals(SemanticAction.GO_HOME, bindings.action(Key.J, InputContext.BROWSE))
        assertEquals(SemanticAction.SEEK_BACKWARD, bindings.action(Key.J, InputContext.PLAYBACK))
    }

    @Test
    fun theWayToMoveChooseAndGoBackCannotBeTakenOrGiven() {
        for (key in KeyBindings.reserved) {
            for (command in Command.entries) assertEquals(Result.Reserved, none.assign(command, key), "$key to $command")
            val cleared = Command.entries.fold(none) { bindings, command -> bindings.clear(command, key) }
            for (context in listOf(InputContext.BROWSE, InputContext.PLAYBACK)) assertEquals(InputMapping.map(key, context), cleared.action(key, context), "$key still does what it did")
        }
        assertEquals(Result.NotBindable, none.assign(Command.MUTE, Key.TAB))
        assertEquals(Result.NotBindable, none.assign(Command.MUTE, Key.OTHER))
    }

    /** AC-PERS-03-2: whatever is done, the application can still be moved, chosen in and gone back from. */
    @Test
    fun noSequenceOfChangesLeavesTheApplicationWithoutAWayToMoveChooseAndGoBack() {
        val random = Random(303)
        repeat(300) {
            var bindings = none
            repeat(random.nextInt(1, 40)) {
                val command = Command.entries.random(random)
                val key = Key.entries.random(random)
                bindings = when (random.nextInt(4)) {
                    0 -> (bindings.assign(command, key, replace = random.nextBoolean()) as? Result.Assigned)?.bindings ?: bindings
                    1 -> bindings.clear(command, key)
                    2 -> bindings.reset(command)
                    else -> if (random.nextInt(10) == 0) bindings.resetAll() else bindings
                }
                // And what is kept is what is read back.
                assertEquals(bindings, KeyBindings.decode(bindings.encode()))
            }
            for (context in listOf(InputContext.BROWSE, InputContext.PLAYBACK)) {
                assertEquals(SemanticAction.NAVIGATE_UP, bindings.action(Key.ARROW_UP, context))
                assertEquals(SemanticAction.NAVIGATE_DOWN, bindings.action(Key.ARROW_DOWN, context))
                assertEquals(SemanticAction.BACK, bindings.action(Key.ESCAPE, context))
                assertEquals(SemanticAction.BACK, bindings.action(Key.BACK, context))
                assertEquals(if (context == InputContext.PLAYBACK) SemanticAction.PLAY_PAUSE else SemanticAction.SELECT, bindings.action(Key.ENTER, context))
            }
            // No key does two things in one context: every command's keys are its own.
            for (a in Command.entries) for (b in Command.entries) if (a < b && a.contexts.any { it in b.contexts }) {
                assertTrue(bindings.keysOf(a).intersect(bindings.keysOf(b).toSet()).isEmpty(), "$a and $b share a key")
            }
        }
    }

    @Test
    fun resetGivesBackWhatRefluxShipsOneOrAll() {
        val changed = none.clear(Command.MUTE, Key.M).clear(Command.FULLSCREEN, Key.F).assigned(Command.FULLSCREEN, Key.J, replace = true)
        assertTrue(changed.isChanged(Command.MUTE) && changed.isChanged(Command.FULLSCREEN))
        val oneReset = changed.reset(Command.MUTE)
        assertFalse(oneReset.isChanged(Command.MUTE))
        assertTrue(oneReset.isChanged(Command.FULLSCREEN))
        assertEquals(none, changed.resetAll())
        assertEquals("", changed.resetAll().encode())
    }

    @Test
    fun aCommandMayBeLeftWithNoKeyAndSaysSo() {
        val bindings = none.clear(Command.SPEED_UP, Key.PERIOD)
        assertNull(bindings.hint(Command.SPEED_UP))
        assertNull(bindings.action(Key.PERIOD, InputContext.PLAYBACK))
        assertEquals("SPEED_UP=", bindings.encode())
        assertEquals(bindings, KeyBindings.decode(bindings.encode()))
    }

    @Test
    fun theKeyboardThatTypesIsNeverRemapped() {
        val bindings = none.clear(Command.MUTE, Key.M).assigned(Command.GO_HOME, Key.M)
        for (key in Key.entries) assertEquals(InputMapping.map(key, InputContext.TEXT_ENTRY), bindings.action(key, InputContext.TEXT_ENTRY))
    }

    @Test
    fun aKeptTextIsReadBackAndHostileTextChangesNothing() {
        val bindings = none.clear(Command.MUTE, Key.M).assigned(Command.MUTE, Key.PAGE_UP, replace = true)
        assertEquals(bindings, KeyBindings.decode(bindings.encode()))
        for (text in listOf(null, "", "  ", "x".repeat(10_000), "MUTE=ARROW_UP", "MUTE=TAB", "MUTE=NOPE", "NOPE=M", "=M", "MUTE", "MUTE=M,,,", "\u0000\n\u0000=\u0000", "GO_HOME=J\nGO_MOVIES=J", "MUTE=F,SPACE\nMUTE=J")) {
            val decoded = KeyBindings.decode(text)
            for (key in KeyBindings.reserved) assertEquals(InputMapping.map(key, InputContext.BROWSE), decoded.action(key, InputContext.BROWSE), text?.take(20).orEmpty())
        }
        // A line that gives a key twice keeps the first, and the second is dropped whole.
        val clash = KeyBindings.decode("GO_HOME=J\nGO_MOVIES=J")
        assertEquals(setOf(Key.J), clash.keysOf(Command.GO_HOME).toSet())
        assertEquals(KeyBindings.defaultKeys(Command.GO_MOVIES), clash.keysOf(Command.GO_MOVIES).toSet())
        // A key the player already gives away cannot be written over it by a stored line either.
        assertEquals(KeyBindings.defaultKeys(Command.MUTE), KeyBindings.decode("MUTE=SPACE").keysOf(Command.MUTE).toSet())
    }

    @Test
    fun anyTextAtAllIsReadWithoutAFailure() {
        val random = Random(33)
        val pieces = listOf("MUTE", "FULLSCREEN", "GO_HOME", "=", ",", "\n", "M", "F", "SPACE", "ARROW_UP", "TAB", "\u0000", " ", "X")
        repeat(5_000) {
            val text = buildString { repeat(random.nextInt(0, 14)) { append(pieces.random(random)) } }
            val decoded = KeyBindings.decode(text)
            assertEquals(decoded, KeyBindings.decode(decoded.encode()), text)
        }
    }
}
