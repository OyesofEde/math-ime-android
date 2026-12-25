package com.mathime.keyboard.core

/** One searchable sign: the exact string committed, plus names to find it by. */
data class Sign(val text: String, val name: String, val aliases: List<String> = emptyList())

/**
 * V3 sign catalog: one level of categories, 8 columns x 3 rows per page,
 * plus a name index for search and long-press variant families.
 *
 * Every v0.2.0 sign is still reachable (grid, search or long-press), and
 * roughly ninety student signs were added (geometry, arrows, brackets,
 * chemistry/units, script letters, more fractions). Glyph coverage was
 * checked against the bundled Noto fonts; only signs present in at least
 * one bundled font are included.
 */
object MathCatalog {

    const val COLUMNS = 8
    const val ROWS = 3

    private fun rows(vararg r: String): List<List<String>> =
        r.map { line -> line.split(" ").filter { it.isNotEmpty() } }

    /** Category pages. RECENT is dynamic and built from state instead. */
    private val pages: Map<MathCategory, List<List<String>>> = mapOf(
        MathCategory.BASICS to rows(
            "+ − × ÷ ± ∓ · =",
            "≠ ≈ ≤ ≥ ∝ ≪ ≫ ≡",
            "≅ ∼ ∞ √ ° % ‰ ⁄"
        ),
        MathCategory.SETS_LOGIC to rows(
            "∈ ∉ ∋ ∌ ∅ ∖ ∩ ∪",
            "⊂ ⊃ ⊆ ⊇ ⊄ ⊅ ⋃ ⋂",
            "¬ ∀ ∃ ∄ ∧ ∨ ∴ ∵"
        ),
        MathCategory.CALCULUS to rows(
            "∂ ∇ ∆ ′ ″ ∞ ℓ ∑",
            "∏ ∐ ∫ ∮ ∬ ∭ ∯ ∰",
            "∘ ≃ ≲ ≳ ⋯ ⋮ ⋱ ∎"
        ),
        MathCategory.PHYSICS to rows(
            "ℏ ε₀ μ₀ mₑ mₚ a₀ k_B N_A",
            "R G h e Ω Å μ °C",
            "Hz eV N Pa J W V °"
        ),
        MathCategory.GEOMETRY to rows(
            "∠ ∟ ∡ ∢ ⊥ ⟂ ∥ ∦",
            "△ ⊿ ◇ ◯ □ ⌒ ⌓ ⌀",
            "√ ∛ ∜ ∶ ∷ ∺ ✓ ★"
        ),
        MathCategory.ARROWS to rows(
            "→ ← ↑ ↓ ↔ ↕ ↦ ⇒",
            "⇔ ⇐ ⟶ ⟵ ⟷ ⟹ ⟺",
            "↺ ↻ ⇑ ⇓ ↪ ↠ ⇝ ⇀"
        ),
        MathCategory.BRACKETS to rows(
            "( ) [ ] { } ⟨ ⟩",
            "⌊ ⌋ ⌈ ⌉ ⟦ ⟧ ‖ |",
            "« » ‹ › “ ” ‘ ’"
        ),
        MathCategory.CHEM_UNITS to rows(
            "⇌ ⇄ ⇋ ₦ € £ ¥ ₹",
            "℃ ℉ ‰ µ ″ ‴ ℧ Ω",
            "mol cd lm lx Bq Gy Sv kat"
        ),
        MathCategory.SUPERSCRIPTS to rows(
            "⁰ ¹ ² ³ ⁴ ⁵ ⁶ ⁷",
            "⁸ ⁹ ⁺ ⁻ ⁼ ⁽ ⁾ ⁿ",
            "ⁱ ᵀ ᵃ ᵇ ᶜ ᵈ ᵉ ˣ"
        ),
        MathCategory.SUBSCRIPTS to rows(
            "₀ ₁ ₂ ₃ ₄ ₅ ₆ ₇",
            "₈ ₉ ₊ ₋ ₌ ₍ ₎ ₐ",
            "ₑ ₕ ₖ ₗ ₘ ₙ ₚ ₛ"
        ),
        MathCategory.FRACTIONS to rows(
            "¼ ½ ¾ ⅓ ⅔ ⅛ ⅜ ⅝",
            "⅞ ⅕ ⅖ ⅗ ⅘ ⅙ ⅚ ⁄"
        ),
        MathCategory.NUMBER_SETS to rows(
            "ℂ ℕ ℚ ℝ ℤ ℙ ℍ 𝔽",
            "ℵ ℘ ℜ ℑ ℓ ℏ ℮ ⊊",
            "⊋ ∁ ⊔ ⊓ ⊢ ⊣ ⊨ ⊤"
        ),
        MathCategory.LINEAR to rows(
            "‖ ⟨ ⟩ † ‡ ⊗ ⊕ ⊙",
            "⊖ ⊘ ⊛ ∗ ⋆ ≔ ≝ ≟",
            "⊻ ⊼ ⊽ ⊤ ⊥ ⊢ ⊣ ⊨"
        )
    )

    private val greekLower = rows(
        "α β γ δ ε ζ η θ",
        "ι κ λ μ ν ξ ο π",
        "ρ σ τ υ φ χ ψ ω"
    )
    private val greekUpper = rows(
        "Α Β Γ Δ Ε Ζ Η Θ",
        "Ι Κ Λ Μ Ν Ξ Ο Π",
        "Ρ Σ Τ Υ Φ Χ Ψ Ω"
    )

    /** Sign rows for the active category; always exactly [ROWS] rows. */
    fun symbolRows(state: KeyboardState): List<List<KeyDef>> {
        if (state.mode != KeyboardMode.MATH) return emptyList()
        val grid: List<List<String>> = when (state.category) {
            MathCategory.RECENT -> state.recents.chunked(COLUMNS)
            MathCategory.FAVORITES -> state.favorites.chunked(COLUMNS)
            MathCategory.GREEK -> if (state.greekUpper) greekUpper else greekLower
            else -> pages[state.category].orEmpty()
        }
        val padded = (grid + List(ROWS) { emptyList() }).take(ROWS)
        return padded.mapIndexed { rowIndex, row ->
            row.mapIndexed { colIndex, value ->
                KeyDef(
                    id = "math.${state.category.key}.$rowIndex.$colIndex",
                    label = value,
                    action = KeyAction.InsertSign(value),
                    contentDescription = "Insert ${nameOf(value)}",
                    hasVariants = variantsFor(value).isNotEmpty()
                )
            }
        }
    }

    /** Bottom action row in math mode; Greek swaps comma for the case key. */
    fun bottomKeys(state: KeyboardState): List<KeyDef> {
        val keys = mutableListOf(
            KeyDef("math.abc", "ABC", KeyAction.SwitchMode(KeyboardMode.LETTERS), 1.03f, KeyRole.ACTION, "Return to letters"),
            KeyDef("math.numbers", "?123", KeyAction.SwitchMode(KeyboardMode.NUMBERS), 1.18f, KeyRole.ACTION, "Numbers and punctuation")
        )
        if (state.category == MathCategory.GREEK) {
            val upper = state.greekUpper
            keys += KeyDef(
                "math.case", if (upper) "αΑ" else "Αα", KeyAction.ToggleGreekCase, 1.08f, KeyRole.ACTION,
                if (upper) "Switch Greek to lowercase" else "Switch Greek to uppercase"
            )
        } else {
            keys += KeyDef("math.comma", ",", KeyAction.Insert(","), 1.05f, KeyRole.INPUT, "Comma")
        }
        keys += KeyDef("math.space", "space", KeyAction.Space, 2.0f, KeyRole.INPUT, "Space")
        keys += KeyDef("math.backspace", "⌫", KeyAction.Backspace, 1.10f, KeyRole.ACTION, "Backspace")
        keys += KeyDef("math.return", "↵", KeyAction.Return, 1.08f, KeyRole.RETURN, "Return")
        return keys
    }

    /** Category chip keys for the strip, in display order. */
    private val categoryGlyphs = mapOf(
        MathCategory.BASICS to "±", MathCategory.GREEK to "π",
        MathCategory.SETS_LOGIC to "∈", MathCategory.CALCULUS to "∫",
        MathCategory.PHYSICS to "ℏ", MathCategory.GEOMETRY to "∠",
        MathCategory.ARROWS to "→", MathCategory.BRACKETS to "⟨⟩",
        MathCategory.CHEM_UNITS to "⇌", MathCategory.NUMBER_SETS to "ℝ",
        MathCategory.LINEAR to "⊗"
    )

    fun categoryKeys(): List<KeyDef> = MathCategory.entries.map { category ->
        KeyDef(
            id = "cat.${category.key}",
            label = categoryGlyphs[category]?.let { "$it ${category.label}" } ?: category.label,
            action = KeyAction.SwitchCategory(category),
            role = KeyRole.ACTION,
            contentDescription = "Show ${category.label} signs"
        )
    }

    fun find(state: KeyboardState, keyId: String): KeyDef? {
        if (state.mode != KeyboardMode.MATH) return null
        return categoryKeys().firstOrNull { it.id == keyId }
            ?: symbolRows(state).asSequence().flatten().firstOrNull { it.id == keyId }
            ?: bottomKeys(state).firstOrNull { it.id == keyId }
    }

    // ---- Search index -------------------------------------------------------

    /**
     * Names/aliases for finding signs by typing: "integral", "alpha",
     * "subset", "epsilon zero", "naira". Greek letters are indexed by name
     * in both cases. Anything not named here is still findable by its glyph.
     */
    private val names: Map<String, Pair<String, List<String>>> = buildMap {
        fun n(text: String, name: String, vararg aliases: String) {
            put(text, name to aliases.toList())
        }
        n("+", "plus"); n("−", "minus", "subtract"); n("×", "times", "multiply", "cross", "x")
        n("÷", "divide", "division"); n("±", "plus minus", "plus or minus"); n("∓", "minus plus")
        n("·", "dot", "middle dot", "middot"); n("=", "equals", "equal")
        n("≠", "not equal", "not equals", "neq", "!="); n("≈", "approximately", "approx", "almost equal", "~=")
        n("≤", "less than or equal", "leq", "<="); n("≥", "greater than or equal", "geq", ">=")
        n("∝", "proportional", "propto"); n("≪", "much less", "ll"); n("≫", "much greater", "gg")
        n("≡", "identical", "equivalent", "equiv", "congruent mod"); n("≅", "congruent", "cong")
        n("∼", "similar", "tilde", "sim", "distributed"); n("∞", "infinity", "infinite", "infty")
        n("√", "square root", "sqrt", "root"); n("∛", "cube root"); n("∜", "fourth root")
        n("°", "degree", "degrees"); n("%", "percent"); n("‰", "per mille", "permille")
        n("⁄", "fraction slash")
        n("∈", "in", "element", "belongs", "member"); n("∉", "not in", "not element", "notin")
        n("∋", "contains", "ni"); n("∌", "does not contain"); n("∅", "empty set", "null set", "emptyset")
        n("∖", "set minus", "difference"); n("∩", "intersection", "cap"); n("∪", "union", "cup")
        n("⊂", "subset", "proper subset"); n("⊃", "superset"); n("⊆", "subset or equal", "subseteq")
        n("⊇", "superset or equal"); n("⊄", "not subset"); n("⊅", "not superset")
        n("⋃", "big union", "n-ary union"); n("⋂", "big intersection", "n-ary intersection")
        n("¬", "not", "negation"); n("∀", "for all", "forall"); n("∃", "exists", "there exists")
        n("∄", "not exists"); n("∧", "and", "wedge", "logical and"); n("∨", "or", "vee", "logical or")
        n("∴", "therefore"); n("∵", "because"); n("⇒", "implies", "implication", "=>")
        n("⇔", "if and only if", "iff", "equivalent arrow"); n("⇐", "implied by")
        n("∂", "partial", "partial derivative", "del"); n("∇", "nabla", "gradient", "del operator")
        n("∆", "delta increment", "laplacian", "change"); n("′", "prime", "derivative")
        n("″", "double prime", "arcseconds", "inches"); n("‴", "triple prime")
        n("ℓ", "script l", "ell"); n("∑", "sum", "summation", "sigma sum", "total")
        n("∏", "product", "pi product"); n("∐", "coproduct")
        n("∫", "integral", "integrate", "int"); n("∮", "contour integral", "closed integral", "oint")
        n("∬", "double integral"); n("∭", "triple integral"); n("∯", "surface integral")
        n("∰", "volume integral"); n("∘", "composition", "compose", "ring", "function composition")
        n("≃", "asymptotically equal", "simeq"); n("≲", "less or approximate"); n("≳", "greater or approximate")
        n("⋯", "ellipsis", "dots", "cdots"); n("⋮", "vertical dots"); n("⋱", "diagonal dots")
        n("∎", "end of proof", "qed")
        n("ℏ", "h bar", "reduced planck", "hbar"); n("ε₀", "epsilon zero", "epsilon naught", "permittivity", "eps0")
        n("μ₀", "mu zero", "mu naught", "permeability"); n("mₑ", "electron mass")
        n("mₚ", "proton mass"); n("a₀", "bohr radius"); n("k_B", "boltzmann constant", "k b")
        n("N_A", "avogadro", "avogadro number"); n("Ω", "ohm", "omega capital", "resistance")
        n("Å", "angstrom"); n("°C", "celsius", "degrees celsius", "centigrade")
        n("℃", "celsius sign"); n("℉", "fahrenheit"); n("Hz", "hertz"); n("eV", "electron volt")
        n("Pa", "pascal"); n("∠", "angle"); n("∟", "right angle"); n("∡", "measured angle")
        n("∢", "spherical angle"); n("⊥", "perpendicular", "perp", "orthogonal")
        n("⟂", "perpendicular sign"); n("∥", "parallel"); n("∦", "not parallel")
        n("△", "triangle"); n("⊿", "right triangle"); n("◇", "rhombus", "diamond")
        n("◯", "circle"); n("□", "square", "box", "qed box"); n("⌒", "arc")
        n("⌓", "segment"); n("⌀", "diameter"); n("∶", "ratio"); n("∷", "proportion")
        n("✓", "check", "tick"); n("★", "star")
        n("→", "right arrow", "to", "maps", "->"); n("←", "left arrow", "<-"); n("↑", "up arrow")
        n("↓", "down arrow"); n("↔", "left right arrow"); n("↕", "up down arrow")
        n("↦", "maps to", "mapsto"); n("⟶", "long right arrow"); n("⟵", "long left arrow")
        n("⟷", "long left right arrow"); n("⟹", "long implies"); n("⟺", "long iff")
        n("↺", "anticlockwise", "counterclockwise"); n("↻", "clockwise")
        n("⇑", "double up arrow"); n("⇓", "double down arrow"); n("↪", "hook arrow", "injection")
        n("↠", "two headed arrow", "surjection"); n("⇝", "squiggle arrow", "leads to")
        n("⇀", "harpoon", "vector arrow")
        n("⟨", "angle bracket left", "bra"); n("⟩", "angle bracket right", "ket")
        n("⌊", "floor", "left floor"); n("⌋", "right floor"); n("⌈", "ceiling", "left ceiling")
        n("⌉", "right ceiling"); n("⟦", "double bracket left"); n("⟧", "double bracket right")
        n("‖", "norm", "parallel bars", "double bar")
        n("⇌", "equilibrium", "reversible equilibrium"); n("⇄", "reversible"); n("⇋", "equilibrium harpoons")
        n("₦", "naira", "nigerian naira"); n("€", "euro"); n("£", "pound", "sterling")
        n("¥", "yen"); n("₹", "rupee"); n("µ", "micro", "micro sign"); n("℧", "mho", "siemens")
        n("ℂ", "complex numbers", "complex set"); n("ℕ", "natural numbers", "naturals")
        n("ℚ", "rational numbers", "rationals"); n("ℝ", "real numbers", "reals")
        n("ℤ", "integers", "integer set"); n("ℙ", "primes", "prime set", "projective")
        n("ℍ", "quaternions"); n("𝔽", "finite field"); n("ℵ", "aleph", "cardinality")
        n("℘", "power set", "weierstrass"); n("ℜ", "real part"); n("ℑ", "imaginary part")
        n("⊊", "proper subset variant"); n("⊋", "proper superset variant")
        n("∁", "complement"); n("⊔", "disjoint union", "square cup"); n("⊓", "square cap", "meet")
        n("⊢", "proves", "turnstile"); n("⊣", "reverse turnstile"); n("⊨", "models", "satisfies")
        n("⊤", "top", "true")
        n("†", "dagger"); n("‡", "double dagger"); n("⊗", "tensor", "otimes", "circled times")
        n("⊕", "direct sum", "oplus", "circled plus"); n("⊙", "circled dot", "hadamard")
        n("⊖", "circled minus"); n("⊘", "circled division"); n("⊛", "circled asterisk")
        n("∗", "asterisk operator"); n("⋆", "star operator")
        n("≔", "defined as", "colon equals"); n("≝", "definition equal"); n("≟", "questioned equal")
        n("⊻", "xor", "exclusive or"); n("⊼", "nand"); n("⊽", "nor")
        val greekNames = listOf(
            "alpha", "beta", "gamma", "delta", "epsilon", "zeta", "eta", "theta",
            "iota", "kappa", "lambda", "mu", "nu", "xi", "omicron", "pi",
            "rho", "sigma", "tau", "upsilon", "phi", "chi", "psi", "omega"
        )
        greekLower.flatten().zip(greekNames).forEach { (g, name) -> n(g, name, "greek $name") }
        greekUpper.flatten().zip(greekNames).forEach { (g, name) -> n(g, "$name capital", "greek $name capital") }
        n("λ", "lambda", "wavelength"); n("π", "pi", "3.14159"); n("θ", "theta", "angle theta")
        n("Δ", "delta capital", "change delta"); n("Σ", "sigma capital", "sum capital")
        n("Ω", "omega capital", "ohm")
        listOf("⁰", "¹", "²", "³", "⁴", "⁵", "⁶", "⁷", "⁸", "⁹").forEachIndexed { i, g ->
            n(g, "superscript $i", "power $i", "squared".takeIf { i == 2 }.orEmpty(), "cubed".takeIf { i == 3 }.orEmpty())
        }
        listOf("₀", "₁", "₂", "₃", "₄", "₅", "₆", "₇", "₈", "₉").forEachIndexed { i, g ->
            n(g, "subscript $i")
        }
        n("½", "one half", "half"); n("¼", "one quarter", "quarter"); n("¾", "three quarters")
        n("⅓", "one third", "third"); n("⅔", "two thirds")
    }

    fun nameOf(text: String): String = names[text]?.first ?: text

    /** Every distinct sign in the catalog, for search and reachability tests. */
    val allSigns: List<Sign> by lazy {
        val texts = LinkedHashSet<String>()
        pages.values.forEach { grid -> grid.forEach { row -> texts += row } }
        greekLower.forEach { texts += it }
        greekUpper.forEach { texts += it }
        variants.values.forEach { texts += it }
        texts.map { text ->
            val (name, aliases) = names[text] ?: (text to emptyList())
            Sign(text, name, aliases.filter { it.isNotEmpty() })
        }
    }

    /**
     * Search by name/alias/glyph. Ranking: exact name/alias, then prefix,
     * then substring. Empty query returns recents-friendly basics.
     */
    fun search(query: String, limit: Int = 24): List<Sign> {
        val q = query.trim().lowercase().removePrefix("\\")
        if (q.isEmpty()) return emptyList()
        fun score(sign: Sign): Int {
            val fields = listOf(sign.name) + sign.aliases
            return when {
                sign.text == query.trim() -> 0
                fields.any { it == q } -> 1
                fields.any { it.startsWith(q) } -> 2
                fields.any { field -> field.split(" ").any { it.startsWith(q) } } -> 3
                fields.any { it.contains(q) } -> 4
                else -> Int.MAX_VALUE
            }
        }
        return allSigns.map { it to score(it) }
            .filter { it.second != Int.MAX_VALUE }
            .sortedWith(compareBy({ it.second }, { it.first.name }))
            .take(limit)
            .map { it.first }
    }

    // ---- Long-press variants ------------------------------------------------

    /**
     * Long-press families. Letters give Greek (the fastest path to α, π, λ…),
     * digits give superscripts, symbols give their relatives. The base sign
     * is committed on touch-down; choosing a variant replaces it.
     */
    val variants: Map<String, List<String>> = mapOf(
        "a" to listOf("α", "Α", "∀", "∝"),
        "b" to listOf("β", "Β"),
        "c" to listOf("χ", "ℂ", "∁", "℃"),
        "d" to listOf("δ", "Δ", "∂", "∇"),
        "e" to listOf("ε", "Ε", "∈", "℮", "eV"),
        "f" to listOf("φ", "Φ", "ℱ"),
        "g" to listOf("γ", "Γ"),
        "h" to listOf("η", "ℏ", "ℍ"),
        "i" to listOf("ι", "∫", "∞"),
        "j" to listOf("ĵ", "ʲ"),
        "k" to listOf("κ", "k_B"),
        "l" to listOf("λ", "Λ", "ℓ"),
        "m" to listOf("μ", "µ", "mₑ", "mₚ"),
        "n" to listOf("ν", "ℕ", "∩"),
        "o" to listOf("ο", "Ο", "Ω", "∮"),
        "p" to listOf("π", "Π", "∏", "ℙ"),
        "q" to listOf("θ", "Θ", "ℚ"),
        "r" to listOf("ρ", "ℝ", "ℜ"),
        "s" to listOf("σ", "Σ", "∑", "∫"),
        "t" to listOf("τ", "Τ", "⊤"),
        "u" to listOf("υ", "∪", "μ"),
        "v" to listOf("ν", "∨", "√"),
        "w" to listOf("ω", "Ω"),
        "x" to listOf("ξ", "Ξ", "×"),
        "y" to listOf("ψ", "Ψ"),
        "z" to listOf("ζ", "ℤ"),
        "0" to listOf("⁰", "₀", "∅", "°"),
        "1" to listOf("¹", "₁", "½"),
        "2" to listOf("²", "₂", "√"),
        "3" to listOf("³", "₃", "∛"),
        "4" to listOf("⁴", "₄", "¼"),
        "5" to listOf("⁵", "₅"),
        "6" to listOf("⁶", "₆"),
        "7" to listOf("⁷", "₇"),
        "8" to listOf("⁸", "₈", "∞"),
        "9" to listOf("⁹", "₉"),
        "=" to listOf("≠", "≈", "≤", "≥", "≡", "≔", "≝", "≟"),
        "<" to listOf("≤", "≪", "≲", "⊂", "⊆", "⟨"),
        ">" to listOf("≥", "≫", "≳", "⊃", "⊇", "⟩"),
        "+" to listOf("±", "∓", "⊕"),
        "-" to listOf("−", "±", "→"),
        "*" to listOf("×", "·", "∗", "⋆", "⊗"),
        "/" to listOf("÷", "⁄", "∖"),
        "(" to listOf(")", "[", "]", "{", "}", "⟨", "⟩", "⌊", "⌈"),
        "±" to listOf("∓", "⊕", "⊖", "⊙", "⊗"),
        "×" to listOf("·", "∗", "⋆", "⊗", "⊘", "⊛"),
        "÷" to listOf("⁄", "⊘"),
        "∫" to listOf("∬", "∭", "∮", "∯", "∰"),
        "∑" to listOf("∏", "∐"),
        "∂" to listOf("∇", "∆"),
        "∈" to listOf("∉", "∋", "∌"),
        "∪" to listOf("∩", "⋃", "⋂", "⊔", "⊓"),
        "∧" to listOf("∨", "⊻", "⊼", "⊽"),
        "¬" to listOf("∀", "∃", "∄", "⊤", "⊥"),
        "⇒" to listOf("⇔", "⇐", "⟹", "⟺"),
        "→" to listOf("←", "↔", "↦", "↪", "↠", "⇝", "⟶", "⟷"),
        "↑" to listOf("↓", "⇑", "⇓", "↺", "↻"),
        "°" to listOf("′", "″", "‴", "℃", "℉"),
        "∠" to listOf("∟", "∡", "∢", "⊥", "∥", "∦", "⟂"),
        "△" to listOf("⊿", "□", "◇", "◯", "⌀", "⌒"),
        "†" to listOf("‡"),
        "′" to listOf("″", "‴"),
        "ε" to listOf("ε₀", "∈"),
        "μ" to listOf("μ₀", "µ"),
        "∞" to listOf("ℵ", "℘"),
        "⇌" to listOf("⇄", "⇋"),
        "⋯" to listOf("⋮", "⋱")
    )

    fun variantsFor(baseText: String): List<String> =
        variants[baseText.lowercase()] ?: variants[baseText] ?: emptyList()

    /** All texts that may legally arrive as a long-press variant choice. */
    val variantTexts: Set<String> by lazy { variants.values.flatten().toSet() }
}
