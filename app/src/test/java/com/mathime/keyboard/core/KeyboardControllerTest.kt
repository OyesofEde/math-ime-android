package com.mathime.keyboard.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardControllerTest {

    private val controller = KeyboardController()
    private val initial = controller.initialState()

    private fun press(state: KeyboardState, id: String, editor: EditorContext = EditorContext()): Transition =
        controller.handle(state, id, editor)

    @Test
    fun `initial state is lowercase letters and q inserts plain lowercase text`() {
        assertEquals(KeyboardMode.LETTERS, initial.mode)
        assertEquals(ShiftState.OFF, initial.shift)
        val result = press(initial, "letters.q")
        assertEquals(listOf<EditCommand>(EditCommand.InsertText("q")), result.commands)
        assertEquals(initial.copy(currentWord = "q"), result.state)
    }

    @Test
    fun `single shift produces one capital and then releases`() {
        val armed = press(initial, "letters.shift")
        assertEquals(ShiftState.ONCE, armed.state.shift)
        assertTrue(armed.commands.isEmpty())
        assertTrue(armed.state.lettersUppercase)

        val first = press(armed.state, "letters.a")
        assertEquals(listOf<EditCommand>(EditCommand.InsertText("A")), first.commands)
        assertEquals(ShiftState.OFF, first.state.shift)

        val second = press(first.state, "letters.b")
        assertEquals(listOf<EditCommand>(EditCommand.InsertText("b")), second.commands)
    }

    @Test
    fun `double tap latches caps until a third shift tap`() {
        val once = press(initial, "letters.shift")
        val locked = press(once.state, "letters.shift")
        assertEquals(ShiftState.LOCKED, locked.state.shift)
        assertTrue(locked.commands.isEmpty())

        val first = press(locked.state, "letters.z")
        val second = press(first.state, "letters.x")
        assertEquals(listOf<EditCommand>(EditCommand.InsertText("Z")), first.commands)
        assertEquals(listOf<EditCommand>(EditCommand.InsertText("X")), second.commands)
        assertEquals(ShiftState.LOCKED, second.state.shift)

        val unlocked = press(second.state, "letters.shift")
        assertEquals(ShiftState.OFF, unlocked.state.shift)
        val lower = press(unlocked.state, "letters.q")
        assertEquals(listOf<EditCommand>(EditCommand.InsertText("q")), lower.commands)
    }

    @Test
    fun `numbers page types digits and punctuation and resets shift`() {
        val armed = press(initial, "letters.shift")
        val numbers = press(armed.state, "letters.numbers")
        assertEquals(KeyboardMode.NUMBERS, numbers.state.mode)
        assertEquals(ShiftState.OFF, numbers.state.shift)
        assertTrue(numbers.commands.isEmpty())

        val seven = press(numbers.state, "numbers.7")
        val at = press(seven.state, "numbers.@")
        val question = press(at.state, "numbers.?")
        assertEquals(listOf<EditCommand>(EditCommand.InsertText("7")), seven.commands)
        assertEquals(listOf<EditCommand>(EditCommand.InsertText("@")), at.commands)
        assertEquals(listOf<EditCommand>(EditCommand.InsertText("?")), question.commands)
    }

    @Test
    fun `extra ASCII page emits backslash brackets and backtick then returns to letters`() {
        val numbers = press(initial, "letters.numbers")
        val extra = press(numbers.state, "numbers.extra")
        assertEquals(KeyboardMode.ASCII_EXTRA, extra.state.mode)
        assertEquals(
            listOf<EditCommand>(EditCommand.InsertText("\\")),
            press(extra.state, "extra.\\").commands
        )
        assertEquals(
            listOf<EditCommand>(EditCommand.InsertText("{")),
            press(extra.state, "extra.{").commands
        )
        assertEquals(
            listOf<EditCommand>(EditCommand.InsertText("`")),
            press(extra.state, "extra.`").commands
        )
        val letters = press(extra.state, "extra.letters")
        assertEquals(KeyboardMode.LETTERS, letters.state.mode)
        assertEquals(ShiftState.OFF, letters.state.shift)
        assertTrue(letters.commands.isEmpty())
    }

    @Test
    fun `stale or unknown key ids are ignored without changing state or emitting commands`() {
        val numbers = press(initial, "letters.numbers").state
        val staleLetter = press(numbers, "letters.q")
        assertEquals(numbers, staleLetter.state)
        assertTrue(staleLetter.commands.isEmpty())

        val bogus = press(numbers, "not.a.key")
        assertEquals(numbers, bogus.state)
        assertTrue(bogus.commands.isEmpty())
    }

    @Test
    fun `space and backspace produce the expected commands without text state`() {
        val space = press(initial, "letters.space")
        assertEquals(listOf<EditCommand>(EditCommand.InsertText(" ")), space.commands)
        assertEquals(initial, space.state)

        val backspace = press(initial, "letters.backspace")
        assertEquals(listOf<EditCommand>(EditCommand.Backspace), backspace.commands)
        assertEquals(initial, backspace.state)
    }

    @Test
    fun `return inserts newline when editor supplies no action`() {
        val none = press(initial, "letters.return", EditorContext(null))
        assertEquals(listOf<EditCommand>(EditCommand.InsertText("\n")), none.commands)
    }

    @Test
    fun `return performs search and done editor actions instead of newline`() {
        val search = press(
            initial,
            "letters.return",
            EditorContext(EditorAction.SEARCH)
        )
        assertEquals(
            listOf<EditCommand>(EditCommand.PerformEditorAction(EditorAction.SEARCH)),
            search.commands
        )
        val done = press(
            initial,
            "letters.return",
            EditorContext(EditorAction.DONE)
        )
        assertEquals(
            listOf<EditCommand>(EditCommand.PerformEditorAction(EditorAction.DONE)),
            done.commands
        )
    }

    @Test
    fun `custom editor action carries its id only for custom actions`() {
        val custom = press(
            initial,
            "letters.return",
            EditorContext(EditorAction.CUSTOM, customActionId = 4242)
        )
        assertEquals(
            listOf<EditCommand>(EditCommand.PerformEditorAction(EditorAction.CUSTOM, 4242)),
            custom.commands
        )
        val standard = press(
            initial,
            "letters.return",
            EditorContext(EditorAction.NEXT, customActionId = 4242)
        )
        assertEquals(
            listOf<EditCommand>(EditCommand.PerformEditorAction(EditorAction.NEXT, null)),
            standard.commands
        )
    }

    @Test
    fun `keyboard state holds only current word for suggestions`() {
        var state = initial
        "hello".forEach { ch ->
            val result = press(state, "letters.$ch")
            state = result.state
        }
        assertEquals(KeyboardState(currentWord = "hello"), state)
    }
}
