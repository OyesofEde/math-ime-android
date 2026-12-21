package com.mathime.keyboard.core

import com.mathime.keyboard.catalog.GeneratedMathCatalog
import com.mathime.keyboard.catalog.GeneratedPalette

data class MathTabSpec(
    val tab: MathTab,
    val glyph: String,
    val label: String,
    val shortLabel: String,
    val accessibleName: String
)

data class MorePaletteSpec(
    val palette: MorePalette,
    val label: String,
    val title: String,
    val accessibleName: String
)

/**
 * Typed access to the generated catalog. v0.2.0 activates all five primary
 * pages and the More palettes. Every glyph/token comes from the approved
 * research keymap via GeneratedMathCatalog.
 */
object MathCatalog {

    private val shortLabels = mapOf(
        MathTab.BASICS to "Basics",
        MathTab.GREEK to "Greek",
        MathTab.SETS_LOGIC to "Sets/Logic",
        MathTab.CALCULUS to "Calculus",
        MathTab.PHYSICS to "Physics",
        MathTab.MORE to "More"
    )

    private val paletteShortLabels = mapOf(
        MorePalette.SUPERSCRIPTS to "xⁿ",
        MorePalette.SUBSCRIPTS to "xₙ",
        MorePalette.LINEAR to "Linear",
        MorePalette.FRACTIONS to "Fractions",
        MorePalette.NUMBER_SETS to "Number sets"
    )

    val tabs: List<MathTabSpec> = GeneratedMathCatalog.tabs.map { generated ->
        val tab = MathTab.fromKey(generated.id)
            ?: error("Unknown math tab id in generated catalog: ${generated.id}")
        MathTabSpec(
            tab = tab,
            glyph = generated.glyph,
            label = generated.label,
            shortLabel = shortLabels.getValue(tab),
            accessibleName = generated.accessibleName
        )
    }

    val morePalettes: List<MorePaletteSpec> = GeneratedMathCatalog.morePalettes.map { generated ->
        val palette = MorePalette.fromKey(generated.id)
            ?: error("Unknown More palette id in generated catalog: ${generated.id}")
        MorePaletteSpec(
            palette = palette,
            label = paletteShortLabels.getValue(palette),
            title = generated.title,
            accessibleName = "Show ${generated.title} palette"
        )
    }

    private fun generatedPalette(palette: MorePalette): GeneratedPalette =
        GeneratedMathCatalog.morePalettes.first { it.id == palette.key }

    private fun tabKey(tab: MathTab): KeyDef = tabs.first { it.tab == tab }.let { spec ->
        KeyDef(
            id = "tab.${tab.key}",
            label = spec.glyph,
            action = KeyAction.SwitchMathTab(tab),
            role = KeyRole.ACTION,
            contentDescription = spec.accessibleName
        )
    }

    /** IDs for the six persistent category tabs. */
    fun tabKeys(): List<KeyDef> = MathTab.entries.map(::tabKey)

    /** IDs for the five More palette chips; only valid while More is active. */
    fun paletteKeys(): List<KeyDef> = morePalettes.map { spec ->
        KeyDef(
            id = "palette.${spec.palette.key}",
            label = spec.label,
            action = KeyAction.SelectMorePalette(spec.palette),
            role = KeyRole.ACTION,
            contentDescription = spec.accessibleName
        )
    }

    /** All tabs are live as of v0.2.0. */
    fun isAvailable(tab: MathTab): Boolean = true

    private fun matrix(tab: MathTab, greekUpper: Boolean, morePalette: MorePalette): List<List<String>> = when (tab) {
        MathTab.BASICS -> GeneratedMathCatalog.basics
        MathTab.GREEK -> if (greekUpper) GeneratedMathCatalog.greekUpper else GeneratedMathCatalog.greek
        MathTab.SETS_LOGIC -> GeneratedMathCatalog.sets_logic
        MathTab.CALCULUS -> GeneratedMathCatalog.calculus
        MathTab.PHYSICS -> GeneratedMathCatalog.physics
        MathTab.MORE -> generatedPalette(morePalette).rows
    }

    /**
     * Six-column symbol/token rows. For More the row id includes the palette so
     * selecting another palette cannot interpret a stale old row id.
     */
    fun symbolRows(state: KeyboardState): List<List<KeyDef>> {
        if (state.mode != KeyboardMode.MATH) return emptyList()
        return matrix(state.mathTab, state.greekUpper, state.morePalette).mapIndexed { rowIndex, row ->
            row.mapIndexed { colIndex, value ->
                val id = if (state.mathTab == MathTab.MORE) {
                    "math.more.${state.morePalette.key}.$rowIndex.$colIndex"
                } else {
                    "math.${state.mathTab.key}.$rowIndex.$colIndex"
                }
                val spoken = when (value) {
                    "k_B" -> "k subscript B, plain text fallback"
                    "N_A" -> "N subscript A, plain text fallback"
                    "⁰" -> "Superscript zero"
                    "¹" -> "Superscript one"
                    "²" -> "Superscript two"
                    "³" -> "Superscript three"
                    "₀" -> "Subscript zero"
                    "₁" -> "Subscript one"
                    "₂" -> "Subscript two"
                    else -> value
                }
                KeyDef(
                    id = id,
                    label = value,
                    action = KeyAction.Insert(value),
                    contentDescription = "Insert $spoken"
                )
            }
        }
    }

    /** Bottom action row; Greek swaps its third slot for the one-tap case key. */
    fun bottomKeys(state: KeyboardState): List<KeyDef> {
        val keys = mutableListOf(
            KeyDef(
                id = "math.abc",
                label = "ABC",
                action = KeyAction.SwitchMode(KeyboardMode.LETTERS),
                weight = 1.03f,
                role = KeyRole.ACTION,
                contentDescription = "Return to letters"
            ),
            KeyDef(
                id = "math.numbers",
                label = "?123",
                action = KeyAction.SwitchMode(KeyboardMode.NUMBERS),
                weight = 1.18f,
                role = KeyRole.ACTION,
                contentDescription = "Numbers and punctuation"
            )
        )
        if (state.mathTab == MathTab.GREEK) {
            val upper = state.greekUpper
            keys += KeyDef(
                id = "math.case",
                label = if (upper) "αΑ" else "Αα",
                action = KeyAction.ToggleGreekCase,
                weight = 1.08f,
                role = KeyRole.ACTION,
                contentDescription = if (upper) "Switch Greek to lowercase" else "Switch Greek to uppercase"
            )
        } else {
            keys += KeyDef(
                id = "math.comma",
                label = ",",
                action = KeyAction.Insert(","),
                weight = 1.05f,
                contentDescription = "Comma"
            )
        }
        keys += KeyDef(
            id = "math.space",
            label = "space",
            action = KeyAction.Space,
            weight = 2.0f,
            contentDescription = "Space"
        )
        keys += KeyDef(
            id = "math.backspace",
            label = "⌫",
            action = KeyAction.Backspace,
            weight = 1.10f,
            role = KeyRole.ACTION,
            contentDescription = "Backspace"
        )
        keys += KeyDef(
            id = "math.return",
            label = "↵",
            action = KeyAction.Return,
            weight = 1.08f,
            role = KeyRole.RETURN,
            contentDescription = "Return"
        )
        return keys
    }

    /** All valid key ids in MATH mode: rail, palette chips (More), grid and bottom row. */
    fun find(state: KeyboardState, keyId: String): KeyDef? {
        if (state.mode != KeyboardMode.MATH) return null
        return tabKeys().firstOrNull { it.id == keyId }
            ?: (if (state.mathTab == MathTab.MORE) paletteKeys().firstOrNull { it.id == keyId } else null)
            ?: symbolRows(state).asSequence().flatten().firstOrNull { it.id == keyId }
            ?: bottomKeys(state).firstOrNull { it.id == keyId }
    }
}
