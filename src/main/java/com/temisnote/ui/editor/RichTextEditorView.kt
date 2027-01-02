package com.temisnote.ui.editor

import android.content.Context
import android.graphics.Typeface
import android.text.InputType
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatEditText
import com.temisnote.util.UndoRedoManager
import java.text.SimpleDateFormat
import java.util.*

class RichTextEditorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatEditText(context, attrs, defStyleAttr) {
    
    private val undoRedoManager = UndoRedoManager()
    
    init {
        setupEditor()
    }
    
    private fun setupEditor() {
        textSize = 16f
        setLineSpacing(8f, 1f)
        isVerticalScrollBarEnabled = true
        setPadding(32, 32, 32, 32)
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
    }
    
    fun toggleBold() {
        val start = selectionStart
        val end = selectionEnd
        if (start < 0 || end <= start) return
        val styledText = editableText
        val existing = styledText.getSpans(start, end, StyleSpan::class.java)
            .firstOrNull { it.style == Typeface.BOLD }
        if (existing != null) styledText.removeSpan(existing)
        else styledText.setSpan(StyleSpan(Typeface.BOLD), start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        undoRedoManager.recordTextChange(this)
    }
    
    fun toggleItalic() {
        val start = selectionStart
        val end = selectionEnd
        if (start < 0 || end <= start) return
        val styledText = editableText
        val existing = styledText.getSpans(start, end, StyleSpan::class.java)
            .firstOrNull { it.style == Typeface.ITALIC }
        if (existing != null) styledText.removeSpan(existing)
        else styledText.setSpan(StyleSpan(Typeface.ITALIC), start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        undoRedoManager.recordTextChange(this)
    }
    
    fun toggleUnderline() {
        val start = selectionStart
        val end = selectionEnd
        if (start < 0 || end <= start) return
        val styledText = editableText
        val existing = styledText.getSpans(start, end, UnderlineSpan::class.java).firstOrNull()
        if (existing != null) styledText.removeSpan(existing)
        else styledText.setSpan(UnderlineSpan(), start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        undoRedoManager.recordTextChange(this)
    }
    
    fun setTextColor(color: Int) {
        val start = selectionStart
        val end = selectionEnd
        if (start < 0 || end <= start) return
        editableText.setSpan(ForegroundColorSpan(color), start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        undoRedoManager.recordTextChange(this)
    }
    
    fun setTextSize(size: Float) {
        val start = selectionStart
        val end = selectionEnd
        if (start < 0 || end <= start) return
        editableText.setSpan(
            AbsoluteSizeSpan((size * resources.displayMetrics.scaledDensity).toInt()),
            start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        undoRedoManager.recordTextChange(this)
    }
    
    fun insertTable(rows: Int, columns: Int) {
        val tableMarkdown = buildTableMarkdown(rows, columns)
        val sel = selectionStart
        text.insert(sel, "\n$tableMarkdown\n")
        undoRedoManager.recordTextChange(this)
    }
    
    fun insertImage(uri: android.net.Uri) {
        val sel = selectionStart
        text.insert(sel, "\n[Image: $uri]\n")
        undoRedoManager.recordTextChange(this)
    }
    
    fun insertDate() {
        val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        val sel = selectionStart
        text.insert(sel, sdf.format(Date()))
        undoRedoManager.recordTextChange(this)
    }
    
    fun insertTime() {
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        val sel = selectionStart
        text.insert(sel, sdf.format(Date()))
        undoRedoManager.recordTextChange(this)
    }
    
    fun insertHorizontalLine() {
        val sel = selectionStart
        text.insert(sel, "\n────────────────────\n")
        undoRedoManager.recordTextChange(this)
    }
    
    fun insertChecklist() {
        val checklist = "\n☐ Item\n☐ Item\n☐ Item\n"
        val sel = selectionStart
        text.insert(sel, checklist)
        undoRedoManager.recordTextChange(this)
    }
    
    fun insertQuote() {
        val sel = selectionStart
        text.insert(sel, "\n▎ ")
        undoRedoManager.recordTextChange(this)
    }
    
    fun undo() {
        undoRedoManager.undo(this)
    }
    
    fun redo() {
        undoRedoManager.redo(this)
    }
    
    private fun buildTableMarkdown(rows: Int, columns: Int): String {
        val builder = StringBuilder()
        builder.append("|")
        repeat(columns) { builder.append(" Column |") }
        builder.append("\n")
        builder.append("|")
        repeat(columns) { builder.append("----|") }
        builder.append("\n")
        repeat(rows) {
            builder.append("|")
            repeat(columns) { builder.append(" Content |") }
            builder.append("\n")
        }
        return builder.toString()
    }
    
    fun getHtmlForExport(): String {
        return "<p>${text}</p>"
    }
}