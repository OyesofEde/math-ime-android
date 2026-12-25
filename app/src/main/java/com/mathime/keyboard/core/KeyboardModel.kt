package com.mathime.keyboard.core

/**
 * V4 (v0.4.0) keyboard model.
 *
 * One fixed keyboard height in every mode; sign-finding is one level of
 * categories plus recents, search-by-name and long-press variants. The old
 * six-tab rail with nested "More" palettes is gone.
 */
enum class KeyboardMode {
    LETTERS,
    NUMBERS,
    ASCII_EXTRA,
    MATH,
    SEARCH
}

/** One-level math categories, in strip order. No nesting. */
enum class MathCategory(val key: String, val label: String) {
    RECENT("recent", "Recent"),
    FAVORITES("favorites", "★ Favorites"),
    BASICS("basics", "Basics"),
    GREEK("greek", "Greek"),
    SETS_LOGIC("sets_logic", "Sets/Logic"),
    CALCULUS("calculus", "Calculus"),
    PHYSICS("physics", "Physics"),
    GEOMETRY("geometry", "Geometry"),
    ARROWS("arrows", "Arrows"),
    BRACKETS("brackets", "Brackets"),
    CHEM_UNITS("chem_units", "Chem/Units"),
    SUPERSCRIPTS("superscripts", "xⁿ"),
    SUBSCRIPTS("subscripts", "xₙ"),
    FRACTIONS("fractions", "Fractions"),
    NUMBER_SETS("number_sets", "Number sets"),
    LINEAR("linear", "Linear");

    companion object {
        fun fromKey(key: String): MathCategory? = entries.firstOrNull { it.key == key }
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
 * [label] and reports [id] back when the key is touched.
 */
sealed interface KeyAction {
    /** Ordinary text (letters, digits, ASCII punctuation). */
    data class Insert(val text: String, val letter: Boolean = false) : KeyAction

    /** A math sign/token: inserts and is remembered in recents (glyph only). */
    data class InsertSign(val text: String) : KeyAction

    data class SwitchMode(val target: KeyboardMode) : KeyAction
    data class SwitchCategory(val category: MathCategory) : KeyAction
    data object ToggleGreekCase : KeyAction
    data object Shift : KeyAction
    data object Backspace : KeyAction
    data object Space : KeyAction
    data object Return : KeyAction
    data object OpenSearch : KeyAction
    data object CloseSearch : KeyAction
}

data class KeyDef(
    val id: String,
    val label: String,
    val action: KeyAction,
    val weight: Float = 1f,
    val role: KeyRole = KeyRole.INPUT,
    val contentDescription: String = label,
    val hasVariants: Boolean = false
)

/**
 * All state kept by the keyboard. It contains no target-app text.
 * [recents] holds glyph strings only (never typed text), most recent first.
 * [searchQuery] is text typed into the keyboard's own sign search; it is
 * discarded when search closes and never contains editor text.
 */
data class KeyboardState(
    val mode: KeyboardMode = KeyboardMode.LETTERS,
    val shift: ShiftState = ShiftState.OFF,
    val category: MathCategory = MathCategory.BASICS,
    val greekUpper: Boolean = false,
    val recents: List<String> = emptyList(),
    val searchQuery: String = "",
    val favorites: List<String> = emptyList(),
    /** Word being typed with this keyboard (letters only); never read from editor. */
    val currentWord: String = "",
    /** Personal word usage counts, learned locally; empty in private fields. */
    val personalWords: Map<String, Int> = emptyMap(),
    val privateMode: Boolean = false,
    val enterLabel: String = "↵"
) {
    val lettersUppercase: Boolean
        get() = mode == KeyboardMode.LETTERS && shift != ShiftState.OFF

    companion object {
        const val MAX_RECENTS = 12
        const val MAX_FAVORITES = 8
        const val MAX_PERSONAL_WORDS = 200

        /** MRU insert: dedup, newest first, capped. Pure and testable. */
        fun withRecent(recents: List<String>, sign: String): List<String> =
            (listOf(sign) + recents.filter { it != sign }).take(MAX_RECENTS)
    }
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

/** The small, Android-independent part of EditorInfo the keyboard needs. */
data class EditorContext(
    val enterAction: EditorAction? = null,
    val customActionId: Int? = null,
    val privateMode: Boolean = false,
    val enterLabel: String = "↵"
)

/** Commands are the only way this keyboard can affect a target editor. */
sealed interface EditCommand {
    data class InsertText(val text: String) : EditCommand
    data object Backspace : EditCommand

    /** Long-press variant: replace the just-committed base sign. */
    data class ReplacePrevious(val text: String, val expectedBase: String) : EditCommand

    /** Word suggestion: delete [deleteCount] code points, insert [text]. */
    data class ReplaceWord(val text: String, val deleteCount: Int) : EditCommand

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

/**
 * Fixed keyboard height, in dp, as a function of the screen. This is the
 * single source for the height invariant: every mode uses the same total.
 * Portrait matches a normal keyboard (~31% of screen height, clamped);
 * S21 (914dp tall) -> 279dp. Landscape is shorter because the screen is.
 */
object KeyboardHeight {
    fun totalDp(screenHeightDp: Int, landscape: Boolean): Int =
        if (landscape) {
            (screenHeightDp * 0.52f).toInt().coerceIn(196, 236)
        } else {
            (screenHeightDp * 0.306f).toInt().coerceIn(252, 292)
        }

    const val STRIP_DP = 40
    const val STRIP_LANDSCAPE_DP = 32
    const val ROW_COUNT = 4
    const val MAX_CONTENT_WIDTH_DP = 620

    fun stripDp(landscape: Boolean): Int = if (landscape) STRIP_LANDSCAPE_DP else STRIP_DP

    /** Adaptive horizontal key gap by available width (Luna+Savant). */
    fun gapDp(widthDp: Int): Int = when {
        widthDp < 360 -> 2
        widthDp < 412 -> 3
        else -> 4
    }

    fun sidePaddingDp(widthDp: Int): Int = when {
        widthDp < 360 -> 2
        widthDp < 412 -> 4
        else -> 5
    }
}
