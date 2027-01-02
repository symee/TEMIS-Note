package com.temisnote.util

import android.widget.EditText

class UndoRedoManager {
    private val undoStack = mutableListOf<Operation>()
    private val redoStack = mutableListOf<Operation>()
    
    data class Operation(
        val before: String,
        val after: String,
        val selectionStart: Int,
        val selectionEnd: Int
    )
    
    fun recordTextChange(editText: EditText) {
        undoStack.add(Operation(
            before = editText.text.toString(),
            after = editText.text.toString(),
            selectionStart = editText.selectionStart,
            selectionEnd = editText.selectionEnd
        ))
        if (undoStack.size > 100) undoStack.removeAt(0)
        redoStack.clear()
    }
    
    fun undo(editText: EditText) {
        if (undoStack.isEmpty()) return
        val op = undoStack.removeAt(undoStack.size - 1)
        redoStack.add(op)
        editText.setText(op.before)
        editText.setSelection(op.selectionStart, op.selectionEnd)
    }
    
    fun redo(editText: EditText) {
        if (redoStack.isEmpty()) return
        val op = redoStack.removeAt(redoStack.size - 1)
        undoStack.add(op)
        editText.setText(op.after)
        editText.setSelection(op.selectionStart, op.selectionEnd)
    }
    
    fun clear() {
        undoStack.clear()
        redoStack.clear()
    }
}