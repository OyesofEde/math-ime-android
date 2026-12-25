package com.mathime.keyboard.ime

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import com.mathime.keyboard.core.EditCommand
import com.mathime.keyboard.core.EditorAction
import com.mathime.keyboard.core.TextEditor

/**
 * The only class that mutates the target editor. It intentionally contains no
 * layout, state-machine or storage logic.
 */
class AndroidTextEditor(private val service: InputMethodService) : TextEditor {

    override fun execute(command: EditCommand) {
        try {
            executeInner(command)
        } catch (e: RuntimeException) {
            // Editor died mid-call (RemoteException surfaces wrapped); never
            // crash the IME for a dead editor.
        }
    }

    private fun executeInner(command: EditCommand) {
        when (command) {
            is EditCommand.InsertText -> commitText(command.text)
            EditCommand.Backspace -> deleteBackward()
            is EditCommand.ReplacePrevious -> replacePrevious(command.text, command.expectedBase)
            is EditCommand.ReplaceWord -> replaceWord(command.text, command.deleteCount)
            is EditCommand.PerformEditorAction -> performEditorAction(command)
        }
    }

    private fun commitText(text: String) {
        // newCursorPosition = 1 places the caret after the committed text.
        service.currentInputConnection?.commitText(text, 1)
    }

    private fun replaceWord(text: String, deleteCount: Int) {
        val connection = service.currentInputConnection ?: return
        if (deleteCount > 0) {
            val deleted = connection.deleteSurroundingTextInCodePoints(deleteCount, 0)
            if (!deleted) connection.deleteSurroundingText(deleteCount, 0)
        }
        connection.commitText(text, 1)
    }

    private fun replacePrevious(text: String, expectedBase: String) {
        val connection = service.currentInputConnection ?: return
        // Long-press variant: the base sign was committed on touch-down.
        // Only replace if the editor still shows exactly that base right
        // before an empty selection; otherwise no-op rather than guess
        // (cursor may have moved, or the field may refuse reads).
        val selection = connection.getSelectedText(0)
        if (!selection.isNullOrEmpty()) return
        val before = connection.getTextBeforeCursor(expectedBase.length, 0) ?: return
        if (before.toString() != expectedBase) return
        connection.beginBatchEdit()
        try {
            if (connection.deleteSurroundingText(expectedBase.length, 0)) {
                connection.commitText(text, 1)
            }
        } finally {
            connection.endBatchEdit()
        }
    }

    private fun deleteBackward() {
        val connection = service.currentInputConnection ?: return
        val selection = connection.getSelectedText(0)
        if (!selection.isNullOrEmpty()) {
            // Committing empty text replaces/removes the active selection.
            connection.commitText("", 1)
            return
        }
        // API 24+, code-point safe for surrogate pairs and emoji already in the field.
        val deleted = connection.deleteSurroundingTextInCodePoints(1, 0)
        if (!deleted) {
            // Compatibility fallback for an editor that only handles key events.
            connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
            connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
        }
    }

    private fun performEditorAction(command: EditCommand.PerformEditorAction) {
        val connection = service.currentInputConnection ?: return
        val actionCode = when (command.action) {
            EditorAction.GO -> EditorInfo.IME_ACTION_GO
            EditorAction.SEARCH -> EditorInfo.IME_ACTION_SEARCH
            EditorAction.SEND -> EditorInfo.IME_ACTION_SEND
            EditorAction.NEXT -> EditorInfo.IME_ACTION_NEXT
            EditorAction.DONE -> EditorInfo.IME_ACTION_DONE
            EditorAction.PREVIOUS -> EditorInfo.IME_ACTION_PREVIOUS
            EditorAction.CUSTOM -> command.customActionId ?: EditorInfo.IME_ACTION_NONE
        }
        if (actionCode == EditorInfo.IME_ACTION_NONE) {
            connection.commitText("\n", 1)
            return
        }
        val handled = connection.performEditorAction(actionCode)
        if (!handled) {
            // The connection may still be usable even if an unusual editor
            // declined the requested action; a newline is the safest fallback.
            connection.commitText("\n", 1)
        }
    }
}
