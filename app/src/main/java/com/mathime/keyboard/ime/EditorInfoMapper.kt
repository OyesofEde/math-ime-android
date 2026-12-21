package com.mathime.keyboard.ime

import android.view.inputmethod.EditorInfo
import com.mathime.keyboard.core.EditorAction
import com.mathime.keyboard.core.EditorContext

/**
 * Converts Android's EditorInfo bit fields into the small, pure-Kotlin editor
 * contract. No IME identity, package name or typed text is retained.
 */
object EditorInfoMapper {

    fun map(info: EditorInfo): EditorContext {
        val options = info.imeOptions
        // Multiline editors set this flag: Enter must remain a newline even if
        // an action was also suggested by the editor.
        if ((options and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) {
            return EditorContext()
        }
        val masked = options and EditorInfo.IME_MASK_ACTION
        val action = when (masked) {
            EditorInfo.IME_ACTION_UNSPECIFIED,
            EditorInfo.IME_ACTION_NONE -> null
            EditorInfo.IME_ACTION_GO -> EditorAction.GO
            EditorInfo.IME_ACTION_SEARCH -> EditorAction.SEARCH
            EditorInfo.IME_ACTION_SEND -> EditorAction.SEND
            EditorInfo.IME_ACTION_NEXT -> EditorAction.NEXT
            EditorInfo.IME_ACTION_DONE -> EditorAction.DONE
            EditorInfo.IME_ACTION_PREVIOUS -> EditorAction.PREVIOUS
            else -> if (info.actionId != 0) EditorAction.CUSTOM else null
        }
        return EditorContext(
            enterAction = action,
            customActionId = if (action == EditorAction.CUSTOM) info.actionId else null
        )
    }
}
