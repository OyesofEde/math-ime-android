package com.mathime.keyboard.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** V3 invariants: fixed height, one-level categories, search, recents, variants. */
class MathV3Test {

    private val controller = KeyboardController()

    private fun mathState(category: MathCategory = MathCategory.BASICS) =
        KeyboardState(mode = KeyboardMode.MATH, category = category)

    @Test
    fun `height is one fixed total per device in every mode`() {
        // S21 portrait: 914dp tall screen -> normal-keyboard height.
        assertEquals(279, KeyboardHeight.totalDp(914, landscape = false))
        // Clamps hold on small and huge screens.
        assertEquals(252, KeyboardHeight.totalDp(600, landscape = false))
        assertEquals(292, KeyboardHeight.totalDp(1200, landscape = false))
        assertEquals(213, KeyboardHeight.totalDp(411, landscape = true))
        assertEquals(196, KeyboardHeight.totalDp(320, landscape = true))
        assertEquals(236, KeyboardHeight.totalDp(600, landscape = true))
        // Structure is mode-independent: strip + 4 rows everywhere.
        assertEquals(40, KeyboardHeight.STRIP_DP)
        assertEquals(32, KeyboardHeight.stripDp(landscape = true))
        assertEquals(4, KeyboardHeight.ROW_COUNT)
        for (mode in KeyboardMode.entries) {
            val state = KeyboardState(mode = mode)
            val rows = if (mode == KeyboardMode.MATH) {
                MathCatalog.symbolRows(state).size + 1
            } else {
                TextKeymaps.rows(state).size
            }
            assertEquals("rows in $mode", 4, rows)
        }
    }

    @Test
    fun `categories are one level in strip order with no More nesting`() {
        val labels = MathCatalog.categoryKeys().map { it.label }
        assertEquals(
            listOf(
                "Recent", "★ Favorites", "± Basics", "π Greek", "∈ Sets/Logic",
                "∫ Calculus", "ℏ Physics", "∠ Geometry", "→ Arrows", "⟨⟩ Brackets",
                "⇌ Chem/Units", "xⁿ", "xₙ", "Fractions", "ℝ Number sets", "⊗ Linear"
            ),
            labels
        )
    }

    @Test
    fun `every category page is 8 columns by 3 rows or fewer`() {
        for (category in MathCategory.entries) {
            val rows = MathCatalog.symbolRows(mathState(category))
            assertEquals("$category row count", 3, rows.size)
            rows.forEach { row -> assertTrue("$category width", row.size <= 8) }
        }
    }

    @Test
    fun `every sign key inserts exactly its label and joins recents`() {
        for (category in MathCategory.entries) {
            if (category == MathCategory.RECENT || category == MathCategory.FAVORITES) continue
            val state = mathState(category)
            for (row in MathCatalog.symbolRows(state)) {
                for (key in row) {
                    val t = controller.handle(state, key.id)
                    assertEquals(key.label, (t.commands.single() as EditCommand.InsertText).text)
                    assertEquals(key.label, t.state.recents.first())
                }
            }
        }
    }

    @Test
    fun `no v0_2_0 sign was lost`() {
        val v020 = listOf(
            "+","−","×","÷","±","·","=","≠","≈","≤","≥","∝","≪","≫","≡","≅","∼","∞",
            "√","△","°","∠","⊥","∥",
            "α","β","γ","δ","ε","ζ","η","θ","ι","κ","λ","μ","ν","ξ","ο","π","ρ","σ","τ","υ","φ","χ","ψ","ω",
            "Α","Β","Γ","Δ","Ε","Ζ","Η","Θ","Ι","Κ","Λ","Μ","Ν","Ξ","Ο","Π","Ρ","Σ","Τ","Υ","Φ","Χ","Ψ","Ω",
            "∈","∉","∋","∅","∖","∩","∪","⊂","⊃","⊆","⊇","⊄","⊅","¬","∀","∃","∄","∧","∨","∴","∵","⇒","⇔","⊕",
            "∂","∇","∆","′","ℓ","∑","∏","∐","∫","∮","∬","∭","∯","∰","→","←","↑","↓","↔","↦","↕","↺","↻",
            "ℏ","ε₀","μ₀","mₑ","mₚ","a₀","k_B","N_A","Ω","Å","μ","°C","Hz","eV",
            "⁰","¹","²","³","⁴","⁵","⁶","⁷","⁸","⁹","⁺","⁻","⁼","⁽","⁾","ⁿ","ⁱ","ᵀ",
            "₀","₁","₂","₃","₄","₅","₆","₇","₈","₉","₊","₋","₌","₍","₎",
            "‖","⟨","⟩","†","⊗","¼","½","¾","⅓","⅔","⁄","ℂ","ℕ","ℚ","ℝ","ℤ","⊊","⊋"
        )
        val catalog = MathCatalog.allSigns.map { it.text }.toSet()
        val missing = v020.filter { it !in catalog }
        assertTrue("missing v0.2.0 signs: $missing", missing.isEmpty())
    }

    @Test
    fun `new student signs are present`() {
        val catalog = MathCatalog.allSigns.map { it.text }.toSet()
        val added = listOf("⌊","⌋","⌈","⌉","⟦","⟧","∟","∦","⌀","∛","⇌","₦","∓","∌","⋃","⋂","⊙","≔","⟶","⟺","ℵ","℘","℃","℉")
        val missing = added.filter { it !in catalog }
        assertTrue("missing added signs: $missing", missing.isEmpty())
        assertTrue("catalog grew", MathCatalog.allSigns.size > 220)
    }

    @Test
    fun `search finds signs by name alias and glyph`() {
        assertEquals("∫", MathCatalog.search("integral").first().text)
        assertEquals("α", MathCatalog.search("alpha").first().text)
        assertEquals("⊂", MathCatalog.search("subset").first().text)
        assertEquals("ε₀", MathCatalog.search("epsilon zero").first().text)
        assertEquals("₦", MathCatalog.search("naira").first().text)
        assertEquals("²", MathCatalog.search("squared").first().text)
        assertTrue(MathCatalog.search("").isEmpty())
        assertTrue(MathCatalog.search("zzzzqq").isEmpty())
    }

    @Test
    fun `search typing feeds query not editor and result inserts`() {
        var state = controller.handle(mathState(), "strip.search").state
        assertEquals(KeyboardMode.SEARCH, state.mode)
        for (ch in "integral") {
            val t = controller.handle(state, "letters.$ch")
            assertTrue(t.commands.isEmpty())
            state = t.state
        }
        assertEquals("integral", state.searchQuery)
        val t = controller.handle(state, "search.0")
        assertEquals("∫", (t.commands.single() as EditCommand.InsertText).text)
        assertEquals(KeyboardMode.MATH, t.state.mode)
        assertEquals("", t.state.searchQuery)
        assertEquals("∫", t.state.recents.first())
    }

    @Test
    fun `search backspace edits query and return inserts first result`() {
        var state = KeyboardState(mode = KeyboardMode.SEARCH, searchQuery = "alphax")
        state = controller.handle(state, "search.backspace").state
        assertEquals("alpha", state.searchQuery)
        val t = controller.handle(state, "search.return")
        assertEquals("α", (t.commands.single() as EditCommand.InsertText).text)
    }

    @Test
    fun `recents are MRU deduped capped and glyphs only`() {
        var recents = emptyList<String>()
        repeat(20) { recents = KeyboardState.withRecent(recents, "s$it") }
        assertEquals(12, recents.size)
        assertEquals("s19", recents.first())
        recents = KeyboardState.withRecent(recents, "s15")
        assertEquals("s15", recents.first())
        assertEquals(1, recents.count { it == "s15" })
    }

    @Test
    fun `recent strip key inserts by index and stale index is ignored`() {
        val state = KeyboardState(recents = listOf("∫", "α"))
        val t = controller.handle(state, "recent.1")
        assertEquals("α", (t.commands.single() as EditCommand.InsertText).text)
        assertEquals(listOf("α", "∫"), t.state.recents)
        val stale = controller.handle(state, "recent.9")
        assertTrue(stale.commands.isEmpty())
        assertEquals(state, stale.state)
    }

    @Test
    fun `long press variants replace base and reject unknown variants`() {
        val state = KeyboardState()
        val t = controller.handleVariant(state, "a", "α")
        // v0.4 commit-on-UP: base never committed, variant inserts directly.
        val cmd = t.commands.single() as EditCommand.InsertText
        assertEquals("α", cmd.text)
        assertEquals("α", t.state.recents.first())
        val bad = controller.handleVariant(state, "a", "not-a-variant")
        assertTrue(bad.commands.isEmpty())
        // Letter families exist for the whole alphabet.
        for (ch in 'a'..'z') {
            assertTrue("variants for $ch", MathCatalog.variantsFor(ch.toString()).isNotEmpty())
        }
        assertTrue(MathCatalog.variantsFor("=").contains("≠"))
        assertTrue(MathCatalog.variantsFor("∫").contains("∮"))
    }

    @Test
    fun `greek case toggle swaps all 24 positions`() {
        var state = mathState(MathCategory.GREEK)
        val lower = MathCatalog.symbolRows(state).flatten().map { it.label }
        assertEquals(24, lower.size)
        assertEquals("α", lower.first())
        state = controller.handle(state, "math.case").state
        val upper = MathCatalog.symbolRows(state).flatten().map { it.label }
        assertEquals(24, upper.size)
        assertEquals("Α", upper.first())
        assertEquals("Ω", upper.last())
    }

    @Test
    fun `stale keys from another category are ignored`() {
        val basics = mathState(MathCategory.BASICS)
        val stale = controller.handle(basics, "math.greek.0.0")
        assertTrue(stale.commands.isEmpty())
        assertEquals(basics, stale.state)
    }

    @Test
    fun `sigma opens math and category chip switches without emitting`() {
        val opened = controller.handle(KeyboardState(), "letters.math")
        assertEquals(KeyboardMode.MATH, opened.state.mode)
        assertTrue(opened.commands.isEmpty())
        val switched = controller.handle(opened.state, "cat.calculus")
        assertEquals(MathCategory.CALCULUS, switched.state.category)
        assertTrue(switched.commands.isEmpty())
    }
}
