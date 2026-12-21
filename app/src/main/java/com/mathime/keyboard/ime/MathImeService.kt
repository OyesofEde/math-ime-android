package com.mathime.keyboard.ime

import android.content.Context
import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import com.mathime.keyboard.core.EditorContext
import com.mathime.keyboard.core.KeyboardController
import com.mathime.keyboard.core.KeyboardState
import com.mathime.keyboard.ui.KeyboardRootView

/**
 * Android IME shell, V3.
 *
 * Keeps only transient UI state plus the recent-signs list. Recents are glyph
 * strings only (never typed text), stored locally in SharedPreferences so
 * the strip survives restarts. Nothing is logged, cached beyond that, or
 * sent over a network; the app has no INTERNET permission.
 */
class MathImeService : InputMethodService(), KeyboardRootView.KeyEventListener {

    private val controller = KeyboardController()
    private lateinit var textEditor: AndroidTextEditor
    private var keyboardView: KeyboardRootView? = null
    private var state: KeyboardState = controller.initialState()
    private var editorContext: EditorContext = EditorContext()
    private var savedRecents: List<String> = emptyList()

    override fun onCreate() {
        super.onCreate()
        textEditor = AndroidTextEditor(this)
        savedRecents = loadRecents()
        state = controller.initialState(savedRecents)
    }

    override fun onCreateInputView(): View {
        val view = KeyboardRootView(this).also {
            it.keyEventListener = this
            keyboardView = it
            it.render(state)
        }
        return view
    }

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        // Only the Enter behavior is needed. Reset local mode/Shift for the
        // newly focused editor; recents carry over, no target text is read.
        editorContext = EditorInfoMapper.map(info)
        state = controller.initialState(savedRecents)
        keyboardView?.render(state)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        state = controller.initialState(savedRecents)
        editorContext = EditorContext()
        keyboardView?.render(state)
        super.onFinishInputView(finishingInput)
    }

    override fun onKey(keyId: String) {
        val transition = controller.handle(state, keyId, editorContext)
        applyTransition(transition.state, transition.commands)
    }

    override fun onVariant(baseText: String, variantText: String) {
        val transition = controller.handleVariant(state, baseText, variantText)
        applyTransition(transition.state, transition.commands)
    }

    private fun applyTransition(
        next: KeyboardState,
        commands: List<com.mathime.keyboard.core.EditCommand>
    ) {
        state = next
        if (next.recents != savedRecents) {
            savedRecents = next.recents
            saveRecents(savedRecents)
        }
        keyboardView?.render(state)
        commands.forEach(textEditor::execute)
    }

    private fun loadRecents(): List<String> {
        val raw = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_RECENTS, null) ?: return emptyList()
        return raw.split(SEPARATOR).filter { it.isNotEmpty() }
            .take(KeyboardState.MAX_RECENTS)
    }

    private fun saveRecents(recents: List<String>) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_RECENTS, recents.joinToString(SEPARATOR))
            .apply()
    }

    private companion object {
        const val PREFS = "math_ime"
        const val KEY_RECENTS = "recent_signs"
        // Unit separator: glyphs/tokens never contain it.
        const val SEPARATOR = "\u001F"
    }
}
