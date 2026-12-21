package com.mathime.keyboard.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MathWorkspaceTest {

    private val controller = KeyboardController()
    private val initial = controller.initialState()

    private fun openMath(): KeyboardState =
        controller.handle(initial, "letters.math").state

    @Test
    fun `six tabs are present in approved order with generated glyphs`() {
        assertEquals(
            listOf("±", "α", "∈", "∫", "φ", "⋯"),
            MathCatalog.tabs.map { it.glyph }
        )
        assertEquals(MathTab.entries.toList(), MathCatalog.tabs.map { it.tab })
        assertEquals(
            listOf("tab.basics", "tab.greek", "tab.sets_logic", "tab.calculus", "tab.physics", "tab.more"),
            MathCatalog.tabKeys().map { it.id }
        )
    }

    @Test
    fun `sigma from letters opens math basics without emitting text`() {
        val result = controller.handle(initial, "letters.math")
        assertEquals(KeyboardMode.MATH, result.state.mode)
        assertEquals(MathTab.BASICS, result.state.mathTab)
        assertEquals(ShiftState.OFF, result.state.shift)
        assertFalse(result.state.greekUpper)
        assertTrue(result.commands.isEmpty())
    }

    @Test
    fun `basics page exactly matches approved first release rows and inserts unicode`() {
        val basics = MathCatalog.symbolRows(openMath())
        assertEquals(
            listOf(
                listOf("+", "−", "×", "÷", "±", "·"),
                listOf("=", "≠", "≈", "≤", "≥", "∝"),
                listOf("≪", "≫", "≡", "≅", "∼", "∞"),
                listOf("√", "△", "°", "∠", "⊥", "∥")
            ),
            basics.map { row -> row.map { it.label } }
        )
        val math = openMath()
        val expected = listOf(
            "math.basics.0.1" to "−",
            "math.basics.0.4" to "±",
            "math.basics.0.5" to "·",
            "math.basics.1.3" to "≤",
            "math.basics.2.2" to "≡",
            "math.basics.2.3" to "≅",
            "math.basics.2.5" to "∞",
            "math.basics.3.0" to "√",
            "math.basics.3.4" to "⊥",
            "math.basics.3.5" to "∥"
        )
        expected.forEach { (id, symbol) ->
            val result = controller.handle(math, id)
            assertEquals(id, listOf<EditCommand>(EditCommand.InsertText(symbol)), result.commands)
            assertEquals(math, result.state)
        }
    }

    @Test
    fun `greek starts lowercase and covers all 24 letters in order`() {
        val greek = controller.handle(openMath(), "tab.greek").state
        assertEquals(KeyboardMode.MATH, greek.mode)
        assertEquals(MathTab.GREEK, greek.mathTab)
        assertFalse(greek.greekUpper)
        val rows = MathCatalog.symbolRows(greek)
        assertEquals(
            "αβγδεζηθικλμνξοπρστυφχψω",
            rows.flatten().joinToString("") { it.label }
        )
        val omega = rows[3][5]
        assertEquals("math.greek.3.5", omega.id)
        assertEquals(
            listOf<EditCommand>(EditCommand.InsertText("ω")),
            controller.handle(greek, omega.id).commands
        )
    }

    @Test
    fun `greek case key toggles all positions to 24 capitals and back`() {
        val greek = controller.handle(openMath(), "tab.greek").state
        val upper = controller.handle(greek, "math.case")
        assertTrue(upper.state.greekUpper)
        assertTrue(upper.commands.isEmpty())
        val rows = MathCatalog.symbolRows(upper.state)
        assertEquals(
            "ΑΒΓΔΕΖΗΘΙΚΛΜΝΞΟΠΡΣΤΥΦΧΨΩ",
            rows.flatten().joinToString("") { it.label }
        )
        assertEquals(
            listOf<EditCommand>(EditCommand.InsertText("Α")),
            controller.handle(upper.state, "math.greek.0.0").commands
        )
        assertEquals(
            listOf<EditCommand>(EditCommand.InsertText("Ω")),
            controller.handle(upper.state, "math.greek.3.5").commands
        )
        // Case toggle emits no text.
        val lower = controller.handle(upper.state, "math.case")
        assertFalse(lower.state.greekUpper)
        assertTrue(lower.commands.isEmpty())
        assertEquals(
            listOf<EditCommand>(EditCommand.InsertText("α")),
            controller.handle(lower.state, "math.greek.0.0").commands
        )
    }

    @Test
    fun `greek bottom row swaps comma for case key while comma stays available in numbers`() {
        val basics = MathCatalog.bottomKeys(openMath())
        assertTrue(basics.any { it.id == "math.comma" })
        assertFalse(basics.any { it.id == "math.case" })

        val greek = controller.handle(openMath(), "tab.greek").state
        val bottom = MathCatalog.bottomKeys(greek)
        assertTrue(bottom.any { it.id == "math.case" && it.label == "Αα" })
        assertFalse(bottom.any { it.id == "math.comma" })
        val upper = controller.handle(greek, "math.case").state
        assertTrue(MathCatalog.bottomKeys(upper).any { it.id == "math.case" && it.label == "αΑ" })
    }

    @Test
    fun `math bottom controls insert comma space backspace and editor-aware return`() {
        val math = openMath()
        assertEquals(listOf<EditCommand>(EditCommand.InsertText(",")), controller.handle(math, "math.comma").commands)
        assertEquals(listOf<EditCommand>(EditCommand.InsertText(" ")), controller.handle(math, "math.space").commands)
        assertEquals(listOf<EditCommand>(EditCommand.Backspace), controller.handle(math, "math.backspace").commands)
        assertEquals(listOf<EditCommand>(EditCommand.InsertText("\n")), controller.handle(math, "math.return").commands)
        assertEquals(
            listOf<EditCommand>(EditCommand.PerformEditorAction(EditorAction.SEARCH)),
            controller.handle(math, "math.return", EditorContext(EditorAction.SEARCH)).commands
        )
    }

    @Test
    fun `ABC and numbers modes keep persistent layout state safely`() {
        val greekUpper = controller.handle(
            controller.handle(openMath(), "tab.greek").state,
            "math.case"
        ).state
        val abc = controller.handle(greekUpper, "math.abc")
        assertEquals(KeyboardMode.LETTERS, abc.state.mode)
        assertEquals(ShiftState.OFF, abc.state.shift)
        assertTrue(abc.commands.isEmpty())
        assertEquals(KeyboardMode.LETTERS, MathCatalog.bottomKeys(greekUpper).first().action.let { (it as KeyAction.SwitchMode).target })

        // Re-entering via sigma returns to the last math tab but starts Greek
        // lowercase again, so a stale case state can never surprise the user.
        val enteredAgain = controller.handle(abc.state, "letters.math").state
        assertEquals(MathTab.GREEK, enteredAgain.mathTab)
        assertFalse(enteredAgain.greekUpper)

        val numbers = controller.handle(greekUpper, "math.numbers").state
        assertEquals(KeyboardMode.NUMBERS, numbers.mode)
        assertEquals(ShiftState.OFF, numbers.shift)
        assertEquals(listOf<EditCommand>(EditCommand.InsertText("8")), controller.handle(numbers, "numbers.8").commands)
    }

    @Test
    fun `all remaining primary tabs are live in v0_2_0 and bottom controls stay available`() {
        val math = openMath()
        for (tab in listOf(MathTab.SETS_LOGIC, MathTab.CALCULUS, MathTab.PHYSICS, MathTab.MORE)) {
            val selected = controller.handle(math, "tab.${tab.key}").state
            assertEquals(KeyboardMode.MATH, selected.mode)
            assertEquals(tab, selected.mathTab)
            val rows = MathCatalog.symbolRows(selected)
            assertTrue("$tab should expose keys", rows.isNotEmpty())
            assertTrue(rows.all { it.size in 1..6 })
            assertTrue(rows.size <= 4)
            assertEquals(listOf<EditCommand>(EditCommand.InsertText(" ")), controller.handle(selected, "math.space").commands)
        }
        val backToBasics = controller.handle(math.copy(mathTab = MathTab.CALCULUS), "tab.basics").state
        assertEquals(MathTab.BASICS, backToBasics.mathTab)
    }

    @Test
    fun `stale keys from other math tabs are ignored`() {
        val greek = controller.handle(openMath(), "tab.greek").state
        val stale = controller.handle(greek, "math.basics.0.0")
        assertEquals(greek, stale.state)
        assertTrue(stale.commands.isEmpty())
        val commaOnGreek = controller.handle(greek, "math.comma")
        assertEquals(greek, commaOnGreek.state)
        assertTrue(commaOnGreek.commands.isEmpty())
    }

    @Test
    fun `generated catalog checksum is present and deterministic source rows have six columns`() {
        val candidates = listOf(java.io.File("data/keymap.json"), java.io.File("../data/keymap.json"))
        val keymapFile = candidates.firstOrNull { it.isFile }
            ?: error("Could not locate data/keymap.json from unit test working directory")
        val raw = keymapFile.readBytes()
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(raw)
            .joinToString("") { "%02x".format(it) }
        assertEquals(com.mathime.keyboard.catalog.GeneratedMathCatalog.SOURCE_SHA256, digest)
        MathCatalog.symbolRows(openMath()).forEach { assertEquals(6, it.size) }
        MathCatalog.symbolRows(openMath().copy(mathTab = MathTab.GREEK)).forEach { assertEquals(6, it.size) }
        MathCatalog.symbolRows(openMath().copy(mathTab = MathTab.GREEK, greekUpper = true)).forEach { assertEquals(6, it.size) }
    }
}
