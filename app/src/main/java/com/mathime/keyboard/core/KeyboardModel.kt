package com.mathime.keyboard.core

/** The ordinary-text modes available before the math workspace lands in v0.1.0. */
enum class KeyboardMode {
    LETTERS,
    NUMBERS,
    ASCII_EXTRA,
    MATH
}

/** Top-level math pages in the approved six-tab rail. */
enum class MathTab(val key: String) {
    BASICS("basics"),
    GREEK("greek"),
    SETS_LOGIC("sets_logic"),
    CALCULUS("calculus"),
    PHYSICS("physics"),
    MORE("more");

    companion object {
        fun fromKey(key: String): MathTab? = entries.firstOrNull { it.key == key }
    }
}

/** Palettes inside the More tab, in generated display order. */
enum class MorePalette(val key: String) {
    SUPERSCRIPTS("powers_super"),
    SUBSCRIPTS("powers_sub"),
    LINEAR("linear"),
    FRACTIONS("fractions"),
    NUMBER_SETS("number_sets");

    companion object {
        fun fromKey(key: String): MorePalette? = entries.firstOrNull { it.key == key }
    }
}

/**
 * Shift behaves like a phone keyboard: tap once for one capital, tap twice to
 * latch caps, tap a third time to turn it off. One-shot shift is consumed only
 * by a letter.
 */
enum class ShiftState {
    OFF,
    ONCE,
    LOCKED
}

/** Visual role only; it carries no input behavior. */
enum class KeyRole {
    INPUT,
    ACTION,
    ACCENT,
    RETURN
}

/**
 * A key is data. The controller interprets [KeyAction]; the UI only paints
 * [label] and reports [id] back when the key is tapped.
 */
sealed interface KeyAction {
    data class Insert(val text: String, val letter: Boolean = false) : KeyAction
    data class SwitchMode(val target: KeyboardMode) : KeyAction
    data class SwitchMathTab(val tab: MathTab) : KeyAction
    data class SelectMorePalette(val palette: MorePalette) : KeyAction
    data object ToggleGreekCase : KeyAction
    data object Shift : KeyAction
    data object Backspace : KeyAction
    data object Space : KeyAction
    data object Return : KeyAction
}

data class KeyDef(
    val id: String,
    val label: String,
    val action: KeyAction,
    val weight: Float = 1f,
    val role: KeyRole = KeyRole.INPUT,
    val contentDescription: String = label
)

/** All state kept by the keyboard. It contains no target-app text. */
data class KeyboardState(
    val mode: KeyboardMode = KeyboardMode.LETTERS,
    val shift: ShiftState = ShiftState.OFF,
    val mathTab: MathTab = MathTab.BASICS,
    val greekUpper: Boolean = false,
    val morePalette: MorePalette = MorePalette.SUPERSCRIPTS
) {
    val lettersUppercase: Boolean
        get() = mode == KeyboardMode.LETTERS && shift != ShiftState.OFF
}

/** Actions Android editors can request for their Enter key. */
enum class EditorAction {
    GO,
    SEARCH,
    SEND,
    NEXT,
    DONE,
    PREVIOUS,
    CUSTOM
}

/**
 * The small, Android-independent part of EditorInfo needed for v0.0.2.
 * `enterAction == null` means Enter should insert a newline.
 */
data class EditorContext(
    val enterAction: EditorAction? = null,
    val customActionId: Int? = null
)

/** Commands are the only way this keyboard can affect a target editor. */
sealed interface EditCommand {
    data class InsertText(val text: String) : EditCommand
    data object Backspace : EditCommand
    data class PerformEditorAction(val action: EditorAction, val customActionId: Int? = null) : EditCommand
}

/** Implemented by the thin Android InputConnection adapter; fakeable in tests. */
interface TextEditor {
    fun execute(command: EditCommand)
}

data class Transition(
    val state: KeyboardState,
    val commands: List<EditCommand> = emptyList()
)
