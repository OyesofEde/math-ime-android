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
 * Android IME shell, V4 (v0.4.0).
 *
 * Persists locally only: recent sign glyphs, favorite sign glyphs, and
 * personal English word usage counts for word suggestion. Nothing is
 * learned or recorded in password/incognito/no-learning fields. No
 * INTERNET permission, no analytics, no typed editor text retained.
 */
class MathImeService : InputMethodService(), KeyboardRootView.KeyEventListener {

    private val controller = KeyboardController()
    private lateinit var textEditor: AndroidTextEditor
    private var keyboardView: KeyboardRootView? = null
    private var state: KeyboardState = controller.initialState()
    private var editorContext: EditorContext = EditorContext()
    private var savedRecents: List<String> = emptyList()
    private var savedFavorites: List<String> = emptyList()
    private var savedPersonal: Map<String, Int> = emptyMap()

    override fun onCreate() {
        super.onCreate()
        textEditor = AndroidTextEditor(this)
        // Load prefs + warm fonts off the main thread (first-show budget).
        Thread {
            val recents = loadList(KEY_RECENTS)
            val favorites = loadList(KEY_FAVORITES)
            val personal = loadPersonal()
            runCatching {
                resources.getFont(com.mathime.keyboard.R.font.noto_sans_variable)
                resources.getFont(com.mathime.keyboard.R.font.noto_sans_math_regular)
            }
            android.os.Handler(mainLooper).post {
                savedRecents = recents
                savedFavorites = favorites
                savedPersonal = personal
                state = controller.initialState(recents, favorites, personal, editorContext)
                keyboardView?.render(state)
            }
        }.start()
    }

    override fun onCreateInputView(): View {
        val view = KeyboardRootView(this).also {
            it.keyEventListener = this
            keyboardView = it
            it.render(state)
        }
        return view
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        editorContext = EditorInfoMapper.map(info)
        state = controller.initialState(savedRecents, savedFavorites, savedPersonal, editorContext)
        keyboardView?.render(state)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        keyboardView?.cancelTimers()
        state = controller.initialState(savedRecents, savedFavorites, savedPersonal, editorContext)
        editorContext = EditorContext()
        keyboardView?.render(state)
        super.onFinishInputView(finishingInput)
    }

    override fun onWindowHidden() {
        keyboardView?.cancelTimers()
        super.onWindowHidden()
    }

    override fun onKey(keyId: String) {
        val transition = controller.handle(state, keyId, editorContext)
        applyTransition(transition.state, transition.commands)
    }

    override fun onVariant(baseText: String, variantText: String) {
        val transition = controller.handleVariant(state, baseText, variantText)
        applyTransition(transition.state, transition.commands)
    }

    override fun onToggleFavorite(sign: String) {
        val transition = controller.handleToggleFavorite(state, sign)
        applyTransition(transition.state, transition.commands)
    }

    private fun applyTransition(
        next: KeyboardState,
        commands: List<com.mathime.keyboard.core.EditCommand>
    ) {
        state = next
        if (!next.privateMode) {
            if (next.recents != savedRecents) {
                savedRecents = next.recents
                saveList(KEY_RECENTS, savedRecents)
            }
            if (next.favorites != savedFavorites) {
                savedFavorites = next.favorites
                saveList(KEY_FAVORITES, savedFavorites)
            }
            if (next.personalWords != savedPersonal) {
                savedPersonal = next.personalWords
                savePersonal(savedPersonal)
            }
        }
        keyboardView?.render(state)
        commands.forEach(textEditor::execute)
    }

    private fun prefs() = getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun loadList(key: String): List<String> {
        val raw = prefs().getString(key, null) ?: return emptyList()
        return raw.split(SEPARATOR).filter { it.isNotEmpty() }
    }

    private fun saveList(key: String, values: List<String>) {
        prefs().edit().putString(key, values.joinToString(SEPARATOR)).apply()
    }

    private fun loadPersonal(): Map<String, Int> {
        val raw = prefs().getString(KEY_PERSONAL, null) ?: return emptyMap()
        return raw.split(SEPARATOR).mapNotNull { entry ->
            val parts = entry.split("=")
            val count = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
            parts[0] to count
        }.toMap()
    }

    private fun savePersonal(words: Map<String, Int>) {
        val raw = words.entries.joinToString(SEPARATOR) { "${it.key}=${it.value}" }
        prefs().edit().putString(KEY_PERSONAL, raw).apply()
    }

    private companion object {
        const val PREFS = "math_ime"
        const val KEY_RECENTS = "recent_signs"
        const val KEY_FAVORITES = "favorite_signs"
        const val KEY_PERSONAL = "personal_words"
        const val SEPARATOR = "\u001F"
    }
}
