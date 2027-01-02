package com.temisnote.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.temisnote.data.local.entity.Document
import com.temisnote.data.repository.DocumentRepository
import com.temisnote.engine.export.DocxExporter
import com.temisnote.engine.export.PdfExporter
import com.temisnote.engine.export.XlsxExporter
import com.temisnote.engine.spreadsheet.SpreadsheetEngine
import com.temisnote.engine.spreadsheet.SpreadsheetView
import com.temisnote.ui.editor.RichTextEditorView
import com.temisnote.util.AutosaveManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DocumentEditorViewModel @Inject constructor(
    private val repository: DocumentRepository,
    private val docxExporter: DocxExporter,
    private val pdfExporter: PdfExporter,
    private val xlsxExporter: XlsxExporter
) : ViewModel() {
    
    private val _document = MutableLiveData<Document?>()
    val document: LiveData<Document?> = _document
    
    private val autosaveManager = AutosaveManager(repository, viewModelScope)
    private var richTextEditor: RichTextEditorView? = null
    private var spreadsheetView: SpreadsheetView? = null
    
    fun loadDocument(id: String) {
        viewModelScope.launch {
            val doc = repository.getDocument(id)
            _document.value = doc
            autosaveManager.startAutosave(id)
        }
    }
    
    fun attachRichTextEditor(editor: RichTextEditorView) {
        richTextEditor = editor
        _document.value?.let { doc ->
            if (doc.content.isNotEmpty()) {
                editor.setText(doc.content)
            }
        }
        editor.addTextChangedListener {
            autosaveManager.markDirty()
        }
    }
    
    fun attachSpreadsheet(spreadsheet: SpreadsheetView) {
        spreadsheetView = spreadsheet
    }
    
    fun detachEditor() {
        richTextEditor = null
        spreadsheetView = null
        autosaveManager.stopAutosave()
    }
    
    fun saveDocument() {
        viewModelScope.launch {
            val currentDoc = _document.value ?: return@launch
            val content = when {
                richTextEditor != null -> richTextEditor?.text?.toString() ?: currentDoc.content
                else -> currentDoc.content
            }
            val updated = currentDoc.copy(
                content = content,
                lastModified = System.currentTimeMillis(),
                version = currentDoc.version + 1
            )
            repository.updateDocument(updated)
            _document.value = updated
        }
    }
    
    fun undo() {
        richTextEditor?.undo()
    }
    
    fun redo() {
        richTextEditor?.redo()
    }
    
    fun exportDocument(format: Int) {
        viewModelScope.launch {
            val doc = _document.value ?: return@launch
            when (format) {
                0 -> docxExporter.exportDocument(doc, richTextEditor?.getHtmlForExport() ?: doc.content)
                1 -> pdfExporter.exportDocument(doc, richTextEditor?.text?.toString() ?: doc.content)
                2 -> xlsxExporter.exportSpreadsheet(doc, SpreadsheetEngine().toSpreadsheetData())
            }
        }
    }
}