package com.mathime.keyboard.core

import java.util.Locale

/**
 * Pure Kotlin state machine. No Android imports, views, input connections or
 * stored editor text. Given key intent + current state + editor context, it
 * returns the next UI state and zero or more editing commands.
 *
 * Strip keys (category chips, recents, search results) are resolved here too,
 * by index against current state, so a stale strip key can never insert a
 * sign that is no longer shown.
 */
class KeyboardController {

    fun initialState(
        recents: List<String> = emptyList(),
        favorites: List<String> = emptyList(),
        personalWords: Map<String, Int> = emptyMap(),
        editor: EditorContext = EditorContext()
    ): KeyboardState = KeyboardState(
        recents = recents.take(KeyboardState.MAX_RECENTS),
        favorites = favorites.take(KeyboardState.MAX_FAVORITES),
        personalWords = if (editor.privateMode) emptyMap() else personalWords,
        privateMode = editor.privateMode,
        enterLabel = editor.enterLabel
    )

    fun handle(
        state: KeyboardState,
        keyId: String,
        editor: EditorContext = EditorContext()
    ): Transition {
        stripTransition(state, keyId)?.let { return it }

        val key = if (state.mode == KeyboardMode.MATH) {
            MathCatalog.find(state, keyId)
        } else {
            TextKeymaps.find(state, keyId)
        } ?: return Transition(state, emptyList())

        return when (val action = key.action) {
            is KeyAction.Insert -> insert(state, action)
            is KeyAction.InsertSign -> insertSign(state, action.text)
            is KeyAction.SwitchMode -> Transition(modeSwitch(state, action.target))
            is KeyAction.SwitchCategory -> Transition(
                state.copy(mode = KeyboardMode.MATH, shift = ShiftState.OFF, category = action.category, greekUpper = false)
            )
            KeyAction.ToggleGreekCase -> {
                if (state.mode == KeyboardMode.MATH && state.category == MathCategory.GREEK) {
                    Transition(state.copy(greekUpper = !state.greekUpper))
                } else {
                    Transition(state)
                }
            }
            KeyAction.Shift -> {
                val next = when (state.shift) {
                    ShiftState.OFF -> ShiftState.ONCE
                    ShiftState.ONCE -> ShiftState.LOCKED
                    ShiftState.LOCKED -> ShiftState.OFF
                }
                Transition(state.copy(shift = next))
            }
            KeyAction.Backspace -> backspace(state)
            KeyAction.Space -> space(state)
            KeyAction.Return -> returnCommand(state, editor)
            KeyAction.OpenSearch -> Transition(
                state.copy(mode = KeyboardMode.SEARCH, shift = ShiftState.OFF, searchQuery = "")
            )
            KeyAction.CloseSearch -> Transition(
                state.copy(mode = KeyboardMode.MATH, shift = ShiftState.OFF, searchQuery = "")
            )
        }
    }

    /**
     * Long-press variant choice (v0.4 commit-on-UP): the base was never
     * committed, so the variant inserts directly. Only catalogued variant
     * texts are accepted.
     */
    fun handleVariant(state: KeyboardState, baseText: String, variantText: String): Transition {
        if (variantText !in MathCatalog.variantTexts) return Transition(state)
        if (baseText.isEmpty()) return Transition(state)
        return insertSign(state.copy(currentWord = ""), variantText)
    }

    /** Pin/unpin a favorite sign (long-press a recent/favorite chip). Cap 8. */
    fun handleToggleFavorite(state: KeyboardState, sign: String): Transition {
        if (sign.isEmpty()) return Transition(state)
        val next = if (sign in state.favorites) {
            state.favorites - sign
        } else {
            (listOf(sign) + state.favorites).take(KeyboardState.MAX_FAVORITES)
        }
        return Transition(state.copy(favorites = next))
    }

    /** Current English word suggestions for the strip (words only). */
    fun suggestions(state: KeyboardState): List<String> =
        if (state.mode == KeyboardMode.LETTERS) {
            WordEngine.suggest(state.currentWord, state.personalWords, state.privateMode)
        } else {
            emptyList()
        }

    /** Strip ids: cat.<key>, recent.<index>, search.<index>, strip.search. */
    private fun stripTransition(state: KeyboardState, keyId: String): Transition? {
        when {
            keyId == "strip.search" -> {
                if (state.mode == KeyboardMode.SEARCH) return Transition(state)
                return Transition(state.copy(mode = KeyboardMode.SEARCH, shift = ShiftState.OFF, searchQuery = ""))
            }
            keyId == "strip.closeSearch" -> {
                if (state.mode != KeyboardMode.SEARCH) return Transition(state)
                return Transition(state.copy(mode = KeyboardMode.MATH, shift = ShiftState.OFF, searchQuery = ""))
            }
            keyId.startsWith("cat.") -> {
                val category = MathCategory.fromKey(keyId.removePrefix("cat.")) ?: return Transition(state)
                return Transition(
                    state.copy(mode = KeyboardMode.MATH, shift = ShiftState.OFF, category = category, greekUpper = false)
                )
            }
            keyId.startsWith("suggest.") -> {
                val index = keyId.removePrefix("suggest.").toIntOrNull() ?: return Transition(state)
                val word = suggestions(state).getOrNull(index) ?: return Transition(state)
                val learned = WordEngine.learn(state.personalWords, word, state.privateMode)
                return Transition(
                    state.copy(currentWord = "", personalWords = learned),
                    listOf(EditCommand.ReplaceWord(word + " ", state.currentWord.length))
                )
            }
            keyId.startsWith("fav.") -> {
                val index = keyId.removePrefix("fav.").toIntOrNull() ?: return Transition(state)
                val sign = state.favorites.getOrNull(index) ?: return Transition(state)
                return insertSign(state, sign)
            }
            keyId.startsWith("recent.") -> {
                val index = keyId.removePrefix("recent.").toIntOrNull() ?: return Transition(state)
                val sign = state.recents.getOrNull(index) ?: return Transition(state)
                return insertSign(state, sign)
            }
            keyId.startsWith("search.") && keyId != "search.close" &&
                keyId != "search.space" && keyId != "search.backspace" && keyId != "search.return" -> {
                if (state.mode != KeyboardMode.SEARCH) return Transition(state)
                val index = keyId.removePrefix("search.").toIntOrNull() ?: return Transition(state)
                val sign = MathCatalog.search(state.searchQuery).getOrNull(index) ?: return Transition(state)
                return insertSign(state.copy(mode = KeyboardMode.MATH, searchQuery = ""), sign.text)
            }
        }
        return null
    }

    private fun modeSwitch(state: KeyboardState, target: KeyboardMode): KeyboardState {
        val enteredMath = target == KeyboardMode.MATH
        return state.copy(
            mode = target,
            currentWord = "",
            shift = ShiftState.OFF,
            greekUpper = if (enteredMath) false else state.greekUpper,
            searchQuery = if (target == KeyboardMode.SEARCH) state.searchQuery else ""
        )
    }

    private fun insert(state: KeyboardState, action: KeyAction.Insert): Transition {
        if (state.mode == KeyboardMode.SEARCH) {
            // Search typing feeds the query, never the editor.
            val ch = if (action.letter) action.text.lowercase(Locale.ROOT) else action.text
            return Transition(state.copy(searchQuery = (state.searchQuery + ch).take(32), shift = ShiftState.OFF))
        }
        if (state.mode == KeyboardMode.LETTERS && action.letter) {
            val nextShift = when {
                state.shift == ShiftState.ONCE -> ShiftState.OFF
                else -> state.shift
            }
            val text = if (state.shift != ShiftState.OFF) {
                action.text.uppercase(Locale.ROOT)
            } else {
                action.text
            }
            return Transition(
                state = state.copy(
                    shift = nextShift,
                    currentWord = (state.currentWord + text).take(32)
                ),
                commands = listOf(EditCommand.InsertText(text))
            )
        }
        if (action.text == "'" && state.currentWord.isNotEmpty()) {
            return Transition(
                state.copy(currentWord = (state.currentWord + "'").take(32)),
                listOf(EditCommand.InsertText("'"))
            )
        }
        // Punctuation/digits end the current word; learn it first.
        val learned = WordEngine.learn(state.personalWords, state.currentWord, state.privateMode)
        return Transition(
            state.copy(currentWord = "", personalWords = learned),
            listOf(EditCommand.InsertText(action.text))
        )
    }

    private fun insertSign(state: KeyboardState, text: String): Transition {
        val next = state.copy(
            currentWord = "",
            recents = if (state.privateMode) state.recents
                else KeyboardState.withRecent(state.recents, text),
            searchQuery = if (state.mode == KeyboardMode.SEARCH) "" else state.searchQuery,
            mode = if (state.mode == KeyboardMode.SEARCH) KeyboardMode.MATH else state.mode
        )
        return Transition(next, listOf(EditCommand.InsertText(text)))
    }

    private fun backspace(state: KeyboardState): Transition {
        if (state.mode == KeyboardMode.SEARCH) {
            return Transition(state.copy(searchQuery = state.searchQuery.dropLast(1)))
        }
        return Transition(
            state.copy(currentWord = state.currentWord.dropLast(1)),
            listOf(EditCommand.Backspace)
        )
    }

    private fun space(state: KeyboardState): Transition {
        if (state.mode == KeyboardMode.SEARCH) {
            val q = state.searchQuery
            val next = if (q.isEmpty() || q.endsWith(" ")) q else "$q "
            return Transition(state.copy(searchQuery = next.take(32)))
        }
        val learned = WordEngine.learn(state.personalWords, state.currentWord, state.privateMode)
        return Transition(
            state.copy(currentWord = "", personalWords = learned),
            listOf(EditCommand.InsertText(" "))
        )
    }

    private fun returnCommand(state: KeyboardState, editor: EditorContext): Transition {
        if (state.mode == KeyboardMode.SEARCH) {
            val first = MathCatalog.search(state.searchQuery).firstOrNull()
                ?: return Transition(state)
            return insertSign(state.copy(mode = KeyboardMode.MATH, searchQuery = ""), first.text)
        }
        val requested = editor.enterAction
        val command = if (requested == null) {
            EditCommand.InsertText("\n")
        } else {
            EditCommand.PerformEditorAction(
                action = requested,
                customActionId = if (requested == EditorAction.CUSTOM) editor.customActionId else null
            )
        }
        return Transition(state, listOf(command))
    }
}
