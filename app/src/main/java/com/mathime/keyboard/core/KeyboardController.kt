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

    fun initialState(recents: List<String> = emptyList()): KeyboardState =
        KeyboardState(recents = recents.take(KeyboardState.MAX_RECENTS))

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
     * Long-press variant choice. The base was already committed on touch-down,
     * so the variant replaces it. Only catalogued variant texts are accepted.
     */
    fun handleVariant(state: KeyboardState, baseText: String, variantText: String): Transition {
        if (variantText !in MathCatalog.variantTexts) return Transition(state)
        if (baseText.isEmpty()) return Transition(state)
        val isSign = variantText.length > 1 || variantText[0].code > 0x7F
        val next = if (isSign) {
            state.copy(recents = KeyboardState.withRecent(state.recents, variantText))
        } else {
            state
        }
        return Transition(
            next,
            listOf(EditCommand.ReplacePrevious(variantText, baseText))
        )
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
        if (state.mode == KeyboardMode.LETTERS && action.letter && state.shift != ShiftState.OFF) {
            val nextShift = if (state.shift == ShiftState.ONCE) ShiftState.OFF else ShiftState.LOCKED
            val upper = action.text.uppercase(Locale.ROOT)
            return Transition(
                state = state.copy(shift = nextShift),
                commands = listOf(EditCommand.InsertText(upper))
            )
        }
        return Transition(state, listOf(EditCommand.InsertText(action.text)))
    }

    private fun insertSign(state: KeyboardState, text: String): Transition {
        val next = state.copy(
            recents = KeyboardState.withRecent(state.recents, text),
            searchQuery = if (state.mode == KeyboardMode.SEARCH) "" else state.searchQuery,
            mode = if (state.mode == KeyboardMode.SEARCH) KeyboardMode.MATH else state.mode
        )
        return Transition(next, listOf(EditCommand.InsertText(text)))
    }

    private fun backspace(state: KeyboardState): Transition {
        if (state.mode == KeyboardMode.SEARCH) {
            return Transition(state.copy(searchQuery = state.searchQuery.dropLast(1)))
        }
        return Transition(state, listOf(EditCommand.Backspace))
    }

    private fun space(state: KeyboardState): Transition {
        if (state.mode == KeyboardMode.SEARCH) {
            val q = state.searchQuery
            val next = if (q.isEmpty() || q.endsWith(" ")) q else "$q "
            return Transition(state.copy(searchQuery = next.take(32)))
        }
        return Transition(state, listOf(EditCommand.InsertText(" ")))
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
