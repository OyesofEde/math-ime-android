package com.mathime.keyboard.core

/**
 * v0.0.2 ordinary-text key map. It follows the approved research key map for
 * letters and ASCII punctuation. Math tabs are added through generated
 * keymaps in v0.1.0/v0.2.0; they are deliberately absent here.
 */
object TextKeymaps {

    private fun letter(ch: Char) = KeyDef(
        id = "letters.$ch",
        label = ch.toString(),
        action = KeyAction.Insert(ch.toString(), letter = true),
        contentDescription = "Letter $ch"
    )

    private fun charKey(prefix: String, value: String, description: String = value) = KeyDef(
        id = "$prefix.${value.ifBlank { "blank" }}",
        label = value,
        action = KeyAction.Insert(value),
        contentDescription = description
    )

    private fun modeKey(id: String, label: String, target: KeyboardMode, description: String, weight: Float = 1f) = KeyDef(
        id = id,
        label = label,
        action = KeyAction.SwitchMode(target),
        weight = weight,
        role = KeyRole.ACTION,
        contentDescription = description
    )

    private val shiftKey = KeyDef(
        id = "letters.shift",
        label = "⇧",
        action = KeyAction.Shift,
        weight = 1.42f,
        role = KeyRole.ACTION,
        contentDescription = "Shift"
    )

    private val lettersBackspace = KeyDef(
        id = "letters.backspace",
        label = "⌫",
        action = KeyAction.Backspace,
        weight = 1.42f,
        role = KeyRole.ACTION,
        contentDescription = "Backspace"
    )

    private val lettersSpace = KeyDef(
        id = "letters.space",
        label = "space",
        action = KeyAction.Space,
        weight = 3.0f,
        contentDescription = "Space"
    )

    private val lettersReturn = KeyDef(
        id = "letters.return",
        label = "↵",
        action = KeyAction.Return,
        weight = 1.12f,
        role = KeyRole.RETURN,
        contentDescription = "Return"
    )

    private val lettersRows: List<List<KeyDef>> = listOf(
        "qwertyuiop".map(::letter),
        "asdfghjkl".map(::letter),
        listOf(shiftKey) + "zxcvbnm".map(::letter) + lettersBackspace,
        listOf(
            KeyDef(
                id = "letters.math",
                label = "∑",
                action = KeyAction.SwitchMode(KeyboardMode.MATH),
                weight = 1.12f,
                role = KeyRole.ACCENT,
                contentDescription = "Math symbols"
            ),
            modeKey("letters.numbers", "?123", KeyboardMode.NUMBERS, "Numbers and punctuation", 1.22f),
            charKey("letters", ",", "Comma"),
            lettersSpace,
            charKey("letters", ".", "Full stop"),
            lettersReturn
        )
    )

    private val toExtraKey = KeyDef(
        id = "numbers.extra",
        label = "=\\<",
        action = KeyAction.SwitchMode(KeyboardMode.ASCII_EXTRA),
        role = KeyRole.ACTION,
        contentDescription = "More ASCII punctuation"
    )

    private val numbersRows: List<List<KeyDef>> = listOf(
        "1234567890".map { charKey("numbers", it.toString(), "Digit $it") },
        listOf("-", "/", ":", ";", "(", ")", "$", "&", "@", "\"").map { charKey("numbers", it) },
        listOf(".", ",", "?", "!", "'", "#", "%", "+", "=", "*").map { charKey("numbers", it) }
    )

    private val extraRows: List<List<KeyDef>> = listOf(
        listOf("~", "\\", "|", "<", ">", "^").map { charKey("extra", it) },
        listOf("_", "[", "]", "{", "}", "`").map { charKey("extra", it) }
    )

    private val lettersModeKey = modeKey("extra.letters", "ABC", KeyboardMode.LETTERS, "Letters")

    private val toNumbersKey = KeyDef(
        id = "extra.numbers",
        label = "?123",
        action = KeyAction.SwitchMode(KeyboardMode.NUMBERS),
        weight = 1.15f,
        role = KeyRole.ACTION,
        contentDescription = "Numbers and punctuation"
    )

    private fun bottomRow(prefix: String, first: KeyDef, second: KeyDef): List<KeyDef> = listOf(
        first,
        second,
        KeyDef(
            id = "$prefix.space",
            label = "space",
            action = KeyAction.Space,
            weight = 3.0f,
            contentDescription = "Space"
        ),
        KeyDef(
            id = "$prefix.backspace",
            label = "⌫",
            action = KeyAction.Backspace,
            weight = 1.15f,
            role = KeyRole.ACTION,
            contentDescription = "Backspace"
        ),
        KeyDef(
            id = "$prefix.return",
            label = "↵",
            action = KeyAction.Return,
            weight = 1.15f,
            role = KeyRole.RETURN,
            contentDescription = "Return"
        )
    )

    /** Rows including the bottom action row, in display order. */
    fun rows(state: KeyboardState): List<List<KeyDef>> = when (state.mode) {
        KeyboardMode.LETTERS -> lettersRows
        KeyboardMode.NUMBERS -> numbersRows + listOf(
            bottomRow("numbers", lettersModeKey, toExtraKey)
        )
        KeyboardMode.ASCII_EXTRA -> extraRows + listOf(
            bottomRow("extra", lettersModeKey, toNumbersKey)
        )
        // Math mode is served by MathCatalog/GeneratedMathCatalog, not this
        // ordinary-text table. Keeping this branch explicit makes the split clear.
        KeyboardMode.MATH -> emptyList()
    }

    /** IDs must identify a key in the current mode only. */
    fun find(state: KeyboardState, keyId: String): KeyDef? =
        rows(state).asSequence().flatten().firstOrNull { it.id == keyId }
}
