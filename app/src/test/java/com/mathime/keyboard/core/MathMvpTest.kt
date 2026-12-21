package com.mathime.keyboard.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MathMvpTest {

    private val controller = KeyboardController()
    private val math = controller.handle(controller.initialState(), "letters.math").state

    private fun select(tab: MathTab, state: KeyboardState = math): KeyboardState =
        controller.handle(state, "tab.${tab.key}").state

    private fun labels(tab: MathTab, state: KeyboardState = select(tab)): List<List<String>> =
        MathCatalog.symbolRows(state).map { row -> row.map { it.label } }

    private fun assertInsert(state: KeyboardState, id: String, expected: String) {
        val result = controller.handle(state, id)
        assertEquals(id, listOf<EditCommand>(EditCommand.InsertText(expected)), result.commands)
        assertEquals(id, state, result.state)
    }

    @Test
    fun `sets and logic page matches approved rows and inserts unicode`() {
        assertEquals(
            listOf(
                listOf("∈", "∉", "∋", "∅", "∖", "∩"),
                listOf("∪", "⊂", "⊃", "⊆", "⊇", "⊄"),
                listOf("⊅", "¬", "∀", "∃", "∄", "∧"),
                listOf("∨", "∴", "∵", "⇒", "⇔", "⊕")
            ),
            labels(MathTab.SETS_LOGIC)
        )
        val state = select(MathTab.SETS_LOGIC)
        assertInsert(state, "math.sets_logic.0.0", "∈")
        assertInsert(state, "math.sets_logic.1.5", "⊄")
        assertInsert(state, "math.sets_logic.3.0", "∨")
        assertInsert(state, "math.sets_logic.3.5", "⊕")
    }

    @Test
    fun `calculus page matches approved rows and inserts unicode`() {
        assertEquals(
            listOf(
                listOf("∂", "∇", "∆", "′", "∞", "ℓ"),
                listOf("∑", "∏", "∐", "∫", "∮", "∬"),
                listOf("∭", "∯", "∰", "→", "←", "↑"),
                listOf("↓", "↔", "↦", "↕", "↺", "↻")
            ),
            labels(MathTab.CALCULUS)
        )
        val state = select(MathTab.CALCULUS)
        assertInsert(state, "math.calculus.0.0", "∂")
        assertInsert(state, "math.calculus.1.3", "∫")
        assertInsert(state, "math.calculus.1.5", "∬")
        assertInsert(state, "math.calculus.2.0", "∭")
        assertInsert(state, "math.calculus.3.3", "↕")
        assertInsert(state, "math.calculus.3.5", "↻")
    }

    @Test
    fun `physics page inserts constant and unit strings including subscript fallbacks`() {
        assertEquals(
            listOf(
                listOf("ℏ", "ε₀", "μ₀", "mₑ", "mₚ", "a₀"),
                listOf("k_B", "N_A", "R", "G", "h", "e"),
                listOf("Ω", "Å", "μ", "°C", "Hz", "eV"),
                listOf("N", "Pa", "J", "W", "V", "°")
            ),
            labels(MathTab.PHYSICS)
        )
        val state = select(MathTab.PHYSICS)
        assertInsert(state, "math.physics.0.0", "ℏ")
        assertInsert(state, "math.physics.0.1", "ε₀")
        assertInsert(state, "math.physics.0.3", "mₑ")
        assertInsert(state, "math.physics.1.0", "k_B")
        assertInsert(state, "math.physics.1.1", "N_A")
        assertInsert(state, "math.physics.2.3", "°C")
        assertInsert(state, "math.physics.2.5", "eV")
        assertInsert(state, "math.physics.3.1", "Pa")
    }

    @Test
    fun `more tab lists five palettes in approved order with short labels`() {
        assertEquals(
            listOf(
                MorePalette.SUPERSCRIPTS,
                MorePalette.SUBSCRIPTS,
                MorePalette.LINEAR,
                MorePalette.FRACTIONS,
                MorePalette.NUMBER_SETS
            ),
            MathCatalog.morePalettes.map { it.palette }
        )
        assertEquals(
            listOf("xⁿ", "xₙ", "Linear", "Fractions", "Number sets"),
            MathCatalog.morePalettes.map { it.label }
        )
        assertEquals(
            listOf("palette.powers_super", "palette.powers_sub", "palette.linear", "palette.fractions", "palette.number_sets"),
            MathCatalog.paletteKeys().map { it.id }
        )
    }

    @Test
    fun `more defaults to superscripts and every superscript key inserts its glyph`() {
        val more = select(MathTab.MORE)
        assertEquals(MorePalette.SUPERSCRIPTS, more.morePalette)
        assertEquals(
            listOf(
                listOf("⁰", "¹", "²", "³", "⁴", "⁵"),
                listOf("⁶", "⁷", "⁸", "⁹", "⁺", "⁻"),
                listOf("⁼", "⁽", "⁾", "ⁿ", "ⁱ", "ᵀ")
            ),
            labels(MathTab.MORE, more)
        )
        MathCatalog.symbolRows(more).forEach { row ->
            row.forEach { key -> assertInsert(more, key.id, key.label) }
        }
    }

    @Test
    fun `selecting subscripts and other palettes emits no text and changes grid`() {
        val more = select(MathTab.MORE)
        val changed = controller.handle(more, "palette.powers_sub")
        assertEquals(MorePalette.SUBSCRIPTS, changed.state.morePalette)
        assertTrue(changed.commands.isEmpty())
        assertEquals(
            listOf(
                listOf("₀", "₁", "₂", "₃", "₄", "₅"),
                listOf("₆", "₇", "₈", "₉", "₊", "₋"),
                listOf("₌", "₍", "₎")
            ),
            labels(MathTab.MORE, changed.state)
        )
        assertInsert(changed.state, "math.more.powers_sub.0.0", "₀")
        assertInsert(changed.state, "math.more.powers_sub.2.2", "₎")

        // Switching away from Super invalidates the old palette's key ids.
        val stale = controller.handle(changed.state, "math.more.powers_super.0.0")
        assertEquals(changed.state, stale.state)
        assertTrue(stale.commands.isEmpty())

        val linear = controller.handle(changed.state, "palette.linear").state
        assertEquals(MorePalette.LINEAR, linear.morePalette)
        assertEquals(listOf(listOf("‖", "⟨", "⟩", "†", "⊗", "⊕")), labels(MathTab.MORE, linear))
        assertInsert(linear, "math.more.linear.0.3", "†")
        assertInsert(linear, "math.more.linear.0.5", "⊕")

        val fractions = controller.handle(linear, "palette.fractions").state
        assertEquals(listOf(listOf("¼", "½", "¾", "⅓", "⅔", "⁄")), labels(MathTab.MORE, fractions))
        assertInsert(fractions, "math.more.fractions.0.0", "¼")
        assertInsert(fractions, "math.more.fractions.0.5", "⁄")

        val sets = controller.handle(fractions, "palette.number_sets").state
        assertEquals(listOf(listOf("ℂ", "ℕ", "ℚ", "ℝ", "ℤ"), listOf("⊊", "⊋")), labels(MathTab.MORE, sets))
        assertInsert(sets, "math.more.number_sets.0.3", "ℝ")
        assertInsert(sets, "math.more.number_sets.1.1", "⊋")
    }

    @Test
    fun `palette selection is ignored outside More and stale tabs stay isolated`() {
        val basics = select(MathTab.BASICS)
        val ignored = controller.handle(basics, "palette.powers_sub")
        assertEquals(basics, ignored.state)
        assertTrue(ignored.commands.isEmpty())
        val staleMore = controller.handle(basics, "math.more.powers_super.0.0")
        assertEquals(basics, staleMore.state)
        assertTrue(staleMore.commands.isEmpty())
    }

    @Test
    fun `more palette memory persists on returning while other tabs keep working`() {
        val more = select(MathTab.MORE)
        val fractions = controller.handle(more, "palette.fractions").state
        val physics = controller.handle(fractions, "tab.physics").state
        assertEquals(MathTab.PHYSICS, physics.mathTab)
        val back = controller.handle(physics, "tab.more").state
        assertEquals(MathTab.MORE, back.mathTab)
        assertEquals(MorePalette.FRACTIONS, back.morePalette)
        assertTrue(MathCatalog.morePalettes.isNotEmpty())
    }

    @Test
    fun `every tab arrow and palette key is reachable through controller find`() {
        for (tab in MathTab.entries) {
            val state = select(tab)
            MathCatalog.tabKeys().forEach { key ->
                assertEquals(key.id, key, MathCatalog.find(state, key.id))
            }
            if (tab == MathTab.MORE) {
                MathCatalog.paletteKeys().forEach { key ->
                    assertEquals(key.id, key, MathCatalog.find(state, key.id))
                }
            }
            MathCatalog.bottomKeys(state).forEach { key ->
                assertEquals(key.id, key, MathCatalog.find(state, key.id))
            }
            MathCatalog.symbolRows(state).flatten().forEach { key ->
                assertEquals(key.id, key, MathCatalog.find(state, key.id))
            }
        }
        assertFalse(MathCatalog.find(math.copy(mode = KeyboardMode.LETTERS), "math.basics.0.0") != null)
    }
}
