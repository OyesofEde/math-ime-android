// GENERATED FILE — do not edit by hand.
// Source: data/keymap.json (approved research keymap).
// Source SHA-256: 3a139414792e5afdfe5b7cb25c1da2f35a59d92240f2b4dd7b170a3a73058ddd
// Regenerate: python tools/generate_math_catalog.py
package com.mathime.keyboard.catalog

internal data class GeneratedTab(
    val id: String,
    val glyph: String,
    val label: String,
    val accessibleName: String
)

internal data class GeneratedPalette(
    val id: String,
    val label: String,
    val title: String,
    val rows: List<List<String>>
)

internal object GeneratedMathCatalog {
    const val SOURCE_SHA256 = "3a139414792e5afdfe5b7cb25c1da2f35a59d92240f2b4dd7b170a3a73058ddd"

    val tabs: List<GeneratedTab> = listOf(
        GeneratedTab("basics", "±", "Basics", "Basics: arithmetic, comparison and common geometry"),
        GeneratedTab("greek", "α", "Greek", "Greek letters"),
        GeneratedTab("sets_logic", "∈", "Sets & Logic", "Sets and logic"),
        GeneratedTab("calculus", "∫", "Calculus", "Calculus and analysis"),
        GeneratedTab("physics", "φ", "Physics", "Physics constants and units"),
        GeneratedTab("more", "⋯", "More", "More symbol and script palettes"),
    )

    val morePalettes: List<GeneratedPalette> = listOf(
        GeneratedPalette(
            id = "powers_super",
            label = "xⁿ",
            title = "Superscripts",
            rows = listOf(
                listOf("⁰", "¹", "²", "³", "⁴", "⁵"),
                listOf("⁶", "⁷", "⁸", "⁹", "⁺", "⁻"),
                listOf("⁼", "⁽", "⁾", "ⁿ", "ⁱ", "ᵀ"),
            ),
        ),
        GeneratedPalette(
            id = "powers_sub",
            label = "xₙ",
            title = "Subscripts",
            rows = listOf(
                listOf("₀", "₁", "₂", "₃", "₄", "₅"),
                listOf("₆", "₇", "₈", "₉", "₊", "₋"),
                listOf("₌", "₍", "₎"),
            ),
        ),
        GeneratedPalette(
            id = "linear",
            label = "Linear algebra",
            title = "Linear algebra",
            rows = listOf(
                listOf("‖", "⟨", "⟩", "†", "⊗", "⊕"),
            ),
        ),
        GeneratedPalette(
            id = "fractions",
            label = "Fractions",
            title = "Fractions",
            rows = listOf(
                listOf("¼", "½", "¾", "⅓", "⅔", "⁄"),
            ),
        ),
        GeneratedPalette(
            id = "number_sets",
            label = "Number sets",
            title = "Number sets & subset variants",
            rows = listOf(
                listOf("ℂ", "ℕ", "ℚ", "ℝ", "ℤ"),
                listOf("⊊", "⊋"),
            ),
        ),
    )

    val basics: List<List<String>> =
listOf(
            listOf("+", "−", "×", "÷", "±", "·"),
            listOf("=", "≠", "≈", "≤", "≥", "∝"),
            listOf("≪", "≫", "≡", "≅", "∼", "∞"),
            listOf("√", "△", "°", "∠", "⊥", "∥"),
        )

    val greek: List<List<String>> =
listOf(
            listOf("α", "β", "γ", "δ", "ε", "ζ"),
            listOf("η", "θ", "ι", "κ", "λ", "μ"),
            listOf("ν", "ξ", "ο", "π", "ρ", "σ"),
            listOf("τ", "υ", "φ", "χ", "ψ", "ω"),
        )

    val sets_logic: List<List<String>> =
listOf(
            listOf("∈", "∉", "∋", "∅", "∖", "∩"),
            listOf("∪", "⊂", "⊃", "⊆", "⊇", "⊄"),
            listOf("⊅", "¬", "∀", "∃", "∄", "∧"),
            listOf("∨", "∴", "∵", "⇒", "⇔", "⊕"),
        )

    val calculus: List<List<String>> =
listOf(
            listOf("∂", "∇", "∆", "′", "∞", "ℓ"),
            listOf("∑", "∏", "∐", "∫", "∮", "∬"),
            listOf("∭", "∯", "∰", "→", "←", "↑"),
            listOf("↓", "↔", "↦", "↕", "↺", "↻"),
        )

    val physics: List<List<String>> =
listOf(
            listOf("ℏ", "ε₀", "μ₀", "mₑ", "mₚ", "a₀"),
            listOf("k_B", "N_A", "R", "G", "h", "e"),
            listOf("Ω", "Å", "μ", "°C", "Hz", "eV"),
            listOf("N", "Pa", "J", "W", "V", "°"),
        )

    val greekUpper: List<List<String>> =
listOf(
            listOf("Α", "Β", "Γ", "Δ", "Ε", "Ζ"),
            listOf("Η", "Θ", "Ι", "Κ", "Λ", "Μ"),
            listOf("Ν", "Ξ", "Ο", "Π", "Ρ", "Σ"),
            listOf("Τ", "Υ", "Φ", "Χ", "Ψ", "Ω"),
        )
}
