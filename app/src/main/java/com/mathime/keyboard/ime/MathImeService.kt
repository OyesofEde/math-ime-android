package com.mathime.keyboard.ime

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import com.mathime.keyboard.core.EditorContext
import com.mathime.keyboard.core.KeyboardController
import com.mathime.keyboard.core.KeyboardState
import com.mathime.keyboard.ui.KeyboardRootView

/**
 * Android IME shell for v0.0.2.
 *
 * It keeps only transient UI state (mode, Shift). Typed characters are sent
 * straight from KeyboardController commands through AndroidTextEditor to the
 * focused editor. Nothing is logged, persisted, cached or sent over a network.
 */
class MathImeService : InputMethodService(), KeyboardRootView.KeyEventListener {

    private val controller = KeyboardController()
    private lateinit var textEditor: AndroidTextEditor
    private var keyboardView: KeyboardRootView? = null
    private var state: KeyboardState = controller.initialState()
    private var editorContext: EditorContext = EditorContext()

    override fun onCreate() {
        super.onCreate()
        textEditor = AndroidTextEditor(this)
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
        // Only the Enter behavior is needed in v0.0.2. Reset local mode/Shift
        // for the newly focused editor; no target text is read or retained.
        editorContext = EditorInfoMapper.map(info)
        state = controller.initialState()
        keyboardView?.render(state)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        // Drop transient layout state promptly when the keyboard hides.
        state = controller.initialState()
        editorContext = EditorContext()
        keyboardView?.render(state)
        super.onFinishInputView(finishingInput)
    }

    override fun onKey(keyId: String) {
        val transition = controller.handle(state, keyId, editorContext)
        state = transition.state
        keyboardView?.render(state)
        transition.commands.forEach(textEditor::execute)
    }
}
