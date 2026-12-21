package com.mathime.keyboard.core

import java.util.Locale

/**
 * Pure Kotlin state machine. No Android imports, views, input connections or
 * stored editor text. Given key intent + current state + editor context, it
 * returns the next UI state and zero or more editing commands.
 */
class KeyboardController {

    fun initialState(): KeyboardState = KeyboardState()

    fun handle(
        state: KeyboardState,
        keyId: String,
        editor: EditorContext = EditorContext()
    ): Transition {
        // A key from a stale layout or an unknown id is ignored completely.
        val key = if (state.mode == KeyboardMode.MATH) {
            MathCatalog.find(state, keyId)
        } else {
            TextKeymaps.find(state, keyId)
        }
            ?: return Transition(state, emptyList())

        return when (val action = key.action) {
            is KeyAction.Insert -> insert(state, action)
            is KeyAction.SwitchMode -> Transition(modeSwitch(state, action.target))
            is KeyAction.SwitchMathTab -> Transition(
                state.copy(mode = KeyboardMode.MATH, shift = ShiftState.OFF, mathTab = action.tab, greekUpper = false)
            )
            is KeyAction.SelectMorePalette -> {
                if (state.mode == KeyboardMode.MATH && state.mathTab == MathTab.MORE) {
                    Transition(state.copy(morePalette = action.palette))
                } else {
                    Transition(state)
                }
            }
            KeyAction.ToggleGreekCase -> {
                if (state.mode == KeyboardMode.MATH && state.mathTab == MathTab.GREEK) {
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
            KeyAction.Backspace -> Transition(state, listOf(EditCommand.Backspace))
            KeyAction.Space -> Transition(state, listOf(EditCommand.InsertText(" ")))
            KeyAction.Return -> returnCommand(state, editor)
        }
    }

    private fun modeSwitch(state: KeyboardState, target: KeyboardMode): KeyboardState {
        val enteredMath = target == KeyboardMode.MATH
        return state.copy(
            mode = target,
            shift = ShiftState.OFF,
            // Entering math from ordinary letters always starts with lowercase
            // Greek available; the last active math tab is retained.
            greekUpper = if (enteredMath) false else state.greekUpper
        )
    }

    private fun insert(state: KeyboardState, action: KeyAction.Insert): Transition {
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

    private fun returnCommand(state: KeyboardState, editor: EditorContext): Transition {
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
