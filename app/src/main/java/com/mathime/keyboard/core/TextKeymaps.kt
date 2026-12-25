package com.mathime.keyboard.core

/**
 * Ordinary-text key maps (letters, numbers, ASCII extra) plus the search
 * typing rows. Math pages live in [MathCatalog].
 */
object TextKeymaps {

    private fun letter(ch: Char) = KeyDef(
        id = "letters.$ch",
        label = ch.toString(),
        action = KeyAction.Insert(ch.toString(), letter = true),
        contentDescription = "Letter $ch",
        hasVariants = true
    )

    private fun charKey(prefix: String, value: String, description: String = value) = KeyDef(
        id = "$prefix.${value.ifBlank { "blank" }}",
        label = value,
        action = KeyAction.Insert(value),
        contentDescription = description,
        hasVariants = MathCatalog.variantsFor(value).isNotEmpty()
    )

    private fun modeKey(id: String, label: String, target: KeyboardMode, description: String, weight: Float = 1f) = KeyDef(
        id = id,
        label = label,
        action = KeyAction.SwitchMode(target),
        weight = weight,
        role = KeyRole.ACTION,
        contentDescription = description
    )

    private val shiftKey = KeyDef("letters.shift", "⇧", KeyAction.Shift, 1.42f, KeyRole.ACTION, "Shift")
    private val backspaceKey = KeyDef("letters.backspace", "⌫", KeyAction.Backspace, 1.42f, KeyRole.ACTION, "Backspace")
    private val spaceKey = KeyDef("letters.space", "space", KeyAction.Space, 3.0f, KeyRole.INPUT, "Space")
    private val returnKey = KeyDef("letters.return", "↵", KeyAction.Return, 1.12f, KeyRole.RETURN, "Return")

    private val letterRows: List<List<KeyDef>> = listOf(
        "qwertyuiop".map(::letter),
        "asdfghjkl".map(::letter),
        listOf(shiftKey) + "zxcvbnm".map(::letter) + backspaceKey
    )

    private val lettersRows: List<List<KeyDef>> = letterRows + listOf(
        listOf(
            KeyDef("letters.math", "∑", KeyAction.SwitchMode(KeyboardMode.MATH), 1.12f, KeyRole.ACCENT, "Math signs"),
            modeKey("letters.numbers", "?123", KeyboardMode.NUMBERS, "Numbers and punctuation", 1.22f),
            charKey("letters", ",", "Comma"),
            spaceKey,
            charKey("letters", ".", "Full stop"),
            returnKey
        )
    )

    /** Search typing: same letters, bottom row closes search / edits query. */
    private val searchRows: List<List<KeyDef>> = letterRows + listOf(
        listOf(
            KeyDef("search.close", "←", KeyAction.CloseSearch, 1.12f, KeyRole.ACTION, "Close sign search"),
            KeyDef("search.space", "space", KeyAction.Space, 3.0f, KeyRole.INPUT, "Space in search"),
            KeyDef("search.backspace", "⌫", KeyAction.Backspace, 1.15f, KeyRole.ACTION, "Delete search letter"),
            KeyDef("search.return", "↵", KeyAction.Return, 1.12f, KeyRole.RETURN, "Insert first result")
        )
    )

    private val numbersRows: List<List<KeyDef>> = listOf(
        "1234567890".map { charKey("numbers", it.toString(), "Digit $it") },
        listOf("-", "/", ":", ";", "(", ")", "$", "&", "@", "\"").map { charKey("numbers", it) },
        listOf(".", ",", "?", "!", "'", "#", "%", "+", "=", "*").map { charKey("numbers", it) },
        listOf(
            modeKey("numbers.letters", "ABC", KeyboardMode.LETTERS, "Letters", 1.15f),
            modeKey("numbers.extra", "=\\<", KeyboardMode.ASCII_EXTRA, "More ASCII punctuation", 1.15f),
            KeyDef("numbers.math", "∑", KeyAction.SwitchMode(KeyboardMode.MATH), 1.0f, KeyRole.ACCENT, "Math signs"),
            KeyDef("numbers.space", "space", KeyAction.Space, 2.4f, KeyRole.INPUT, "Space"),
            KeyDef("numbers.backspace", "⌫", KeyAction.Backspace, 1.15f, KeyRole.ACTION, "Backspace"),
            KeyDef("numbers.return", "↵", KeyAction.Return, 1.12f, KeyRole.RETURN, "Return")
        )
    )

    private val extraRows: List<List<KeyDef>> = listOf(
        listOf("~", "\\", "|", "<", ">", "^", "_", "[", "]", "{").map { charKey("extra", it) },
        listOf("}", "`", "₦", "€", "£", "¥", "•", "…", "—", "–").map { charKey("extra", it) },
        listOf("«", "»", "‹", "›", "“", "”", "‘", "’", "©", "®").map { charKey("extra", it) },
        listOf(
            modeKey("extra.letters", "ABC", KeyboardMode.LETTERS, "Letters", 1.15f),
            modeKey("extra.numbers", "?123", KeyboardMode.NUMBERS, "Numbers", 1.15f),
            KeyDef("extra.math", "∑", KeyAction.SwitchMode(KeyboardMode.MATH), 1.0f, KeyRole.ACCENT, "Math signs"),
            KeyDef("extra.space", "space", KeyAction.Space, 2.4f, KeyRole.INPUT, "Space"),
            KeyDef("extra.backspace", "⌫", KeyAction.Backspace, 1.15f, KeyRole.ACTION, "Backspace"),
            KeyDef("extra.return", "↵", KeyAction.Return, 1.12f, KeyRole.RETURN, "Return")
        )
    )

    /** Exactly four rows in every ordinary/search mode (height invariant). */
    fun rows(state: KeyboardState): List<List<KeyDef>> {
        val base = baseRows(state)
        if (state.enterLabel == "↵" || state.mode == KeyboardMode.SEARCH) return base
        return base.map { row ->
            row.map { key ->
                if (key.action == KeyAction.Return) {
                    key.copy(label = state.enterLabel, contentDescription = state.enterLabel)
                } else key
            }
        }
    }

    private fun baseRows(state: KeyboardState): List<List<KeyDef>> = when (state.mode) {
        KeyboardMode.LETTERS -> lettersRows
        KeyboardMode.NUMBERS -> numbersRows
        KeyboardMode.ASCII_EXTRA -> extraRows
        KeyboardMode.SEARCH -> searchRows
        KeyboardMode.MATH -> emptyList()
    }

    /** IDs must identify a key in the current mode only. */
    fun find(state: KeyboardState, keyId: String): KeyDef? =
        rows(state).asSequence().flatten().firstOrNull { it.id == keyId }
}
