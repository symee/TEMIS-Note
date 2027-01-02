package com.temisnote.util

import com.temisnote.data.repository.DocumentRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutosaveManager @Inject constructor(
    private val repository: DocumentRepository,
    private val scope: CoroutineScope
) {
    private var currentDocumentId: String? = null
    private var isDirty = false
    private val saveInterval = 3000L
    
    fun startAutosave(documentId: String) {
        currentDocumentId = documentId
        isDirty = false
        scope.launch {
            while (currentDocumentId != null) {
                delay(saveInterval)
                if (isDirty) {
                    saveNow()
                }
            }
        }
    }
    
    fun markDirty() {
        isDirty = true
    }
    
    fun stopAutosave() {
        if (isDirty) {
            saveNow()
        }
        currentDocumentId = null
        isDirty = false
    }
    
    fun emergencySave() {
        if (isDirty) saveNow()
    }
    
    private fun saveNow() {
        scope.launch {
            currentDocumentId?.let { id ->
                repository.getDocument(id)?.let { doc ->
                    repository.updateDocument(doc.copy(lastModified = System.currentTimeMillis()))
                    isDirty = false
                }
            }
        }
    }
}