package com.temisnote.data.repository

import com.temisnote.data.local.DocumentDao
import com.temisnote.data.local.FolderDao
import com.temisnote.data.local.entity.Document
import com.temisnote.data.local.entity.DocumentType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocumentRepository @Inject constructor(
    private val documentDao: DocumentDao,
    private val folderDao: FolderDao
) {
    fun getAllDocuments(): Flow<List<Document>> = documentDao.getAllActiveDocuments()
    fun getRecentDocuments(limit: Int = 10) = documentDao.getRecentDocuments(limit)
    fun getFavoriteDocuments() = documentDao.getFavoriteDocuments()
    fun getDocumentsInFolder(folderId: String) = documentDao.getDocumentsInFolder(folderId)
    fun getDeletedDocuments() = documentDao.getDeletedDocuments()
    fun getFolders() = folderDao.getAllFolders()
    
    suspend fun getDocument(id: String): Document? = documentDao.getDocumentById(id)
    
    suspend fun createDocument(title: String, type: DocumentType, folderId: String? = "default"): Document {
        val document = Document(title = title, type = type, folderId = folderId)
        documentDao.insert(document)
        return document
    }
    
    suspend fun updateDocument(document: Document) {
        documentDao.update(document)
    }
    
    suspend fun deleteDocument(id: String) {
        documentDao.softDelete(id, System.currentTimeMillis())
    }
    
    suspend fun restoreDocument(id: String) {
        documentDao.restore(id)
    }
    
    suspend fun permanentlyDeleteDocument(id: String) {
        documentDao.hardDelete(id)
    }
    
    suspend fun duplicateDocument(id: String): Document? {
        val original = documentDao.getDocumentById(id) ?: return null
        val duplicated = original.copy(
            id = java.util.UUID.randomUUID().toString(),
            title = "${original.title} (Copy)",
            createdAt = System.currentTimeMillis(),
            lastModified = System.currentTimeMillis(),
            lastOpened = System.currentTimeMillis(),
            isDeleted = false
        )
        documentDao.insert(duplicated)
        return duplicated
    }
    
    suspend fun toggleFavorite(id: String) {
        documentDao.toggleFavorite(id)
    }
    
    suspend fun moveToFolder(documentId: String, folderId: String) {
        documentDao.moveToFolder(documentId, folderId)
    }
    
    suspend fun updateLastOpened(id: String) {
        documentDao.updateLastOpened(id)
    }
    
    suspend fun searchDocuments(query: String): List<Document> = documentDao.searchDocuments(query)
}