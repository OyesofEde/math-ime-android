package com.mathime.keyboard.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextKeymapsTest {

    private val controller = KeyboardController()

    @Test
    fun `ordinary layers have expected shapes and unique ids per mode`() {
        val ordinaryModes = listOf(KeyboardMode.LETTERS, KeyboardMode.NUMBERS, KeyboardMode.ASCII_EXTRA)
        val letters = TextKeymaps.rows(KeyboardState(KeyboardMode.LETTERS))
        assertEquals(listOf(10, 9, 9, 6), letters.map { it.size })
        assertEquals("∑", letters.last().first().label)
        val numbers = TextKeymaps.rows(KeyboardState(KeyboardMode.NUMBERS))
        assertEquals(listOf(10, 10, 10, 6), numbers.map { it.size })
        val extra = TextKeymaps.rows(KeyboardState(KeyboardMode.ASCII_EXTRA))
        assertEquals(listOf(10, 10, 10, 6), extra.map { it.size })

        ordinaryModes.forEach { mode ->
            val ids = TextKeymaps.rows(KeyboardState(mode)).flatten().map { it.id }
            assertEquals("duplicate id in $mode", ids.size, ids.distinct().size)
        }
    }

    @Test
    fun `every key has a positive weight label or icon and description`() {
        val ordinaryModes = listOf(KeyboardMode.LETTERS, KeyboardMode.NUMBERS, KeyboardMode.ASCII_EXTRA)
        ordinaryModes.forEach { mode ->
            TextKeymaps.rows(KeyboardState(mode)).flatten().forEach { key ->
                assertTrue(key.id.isNotBlank())
                assertTrue(key.weight > 0f)
                assertTrue(key.label.isNotBlank())
                assertTrue(key.contentDescription.isNotBlank())
            }
        }
    }

    @Test
    fun `ordinary keyboard covers every printable ASCII character`() {
        val emitted = mutableSetOf<String>()
        val letters = controller.initialState()
        val locked = letters.copy(shift = ShiftState.LOCKED)

        // Lowercase and uppercase letters.
        for (ch in 'a'..'z') {
            emitted += controller.handle(letters, "letters.$ch").commands.singleInsertText()
            emitted += controller.handle(locked, "letters.$ch").commands.singleInsertText()
        }
        // Digits and punctuation from their ordinary pages.
        for (mode in listOf(KeyboardMode.LETTERS, KeyboardMode.NUMBERS, KeyboardMode.ASCII_EXTRA)) {
            val state = KeyboardState(mode)
            TextKeymaps.rows(state).flatten().forEach { key ->
                when (key.action) {
                    is KeyAction.Insert -> emitted += key.action.text
                    KeyAction.Space -> emitted += " "
                    else -> Unit
                }
            }
        }

        val printable = (32..126).map { it.toChar().toString() }.toSet()
        assertEquals(printable, emitted.intersect(printable))
    }

    private fun List<EditCommand>.singleInsertText(): String =
        (single() as EditCommand.InsertText).text
}
