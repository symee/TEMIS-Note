package com.temisnote.data.local

import androidx.room.*
import com.temisnote.data.local.entity.Document
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE isDeleted = 0 ORDER BY lastModified DESC")
    fun getAllActiveDocuments(): Flow<List<Document>>

    @Query("SELECT * FROM documents WHERE isDeleted = 0 ORDER BY lastOpened DESC LIMIT :limit")
    suspend fun getRecentDocuments(limit: Int): List<Document>

    @Query("SELECT * FROM documents WHERE isFavorite = 1 AND isDeleted = 0")
    fun getFavoriteDocuments(): Flow<List<Document>>

    @Query("SELECT * FROM documents WHERE folderId = :folderId AND isDeleted = 0")
    fun getDocumentsInFolder(folderId: String): Flow<List<Document>>

    @Query("SELECT * FROM documents WHERE isDeleted = 1")
    fun getDeletedDocuments(): Flow<List<Document>>

    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun getDocumentById(id: String): Document?

    @Query("SELECT * FROM documents WHERE isDeleted = 0 AND (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%')")
    suspend fun searchDocuments(query: String): List<Document>

    @Insert
    suspend fun insert(document: Document)

    @Update
    suspend fun update(document: Document)

    @Query("UPDATE documents SET isDeleted = 1, deletedAt = :timestamp WHERE id = :id")
    suspend fun softDelete(id: String, timestamp: Long)

    @Query("UPDATE documents SET isDeleted = 0, deletedAt = NULL WHERE id = :id")
    suspend fun restore(id: String)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun hardDelete(id: String)

    @Query("UPDATE documents SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: String)

    @Query("UPDATE documents SET folderId = :folderId WHERE id = :documentId")
    suspend fun moveToFolder(documentId: String, folderId: String)

    @Query("UPDATE documents SET lastOpened = :timestamp WHERE id = :id")
    suspend fun updateLastOpened(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM documents WHERE isDeleted = 0 ORDER BY title ASC")
    fun sortByName(): Flow<List<Document>>

    @Query("SELECT * FROM documents WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun sortByDateCreated(): Flow<List<Document>>

    @Query("SELECT * FROM documents WHERE isDeleted = 0 ORDER BY lastModified DESC")
    fun sortByLastModified(): Flow<List<Document>>

    @Query("SELECT * FROM documents WHERE isDeleted = 0 ORDER BY lastOpened DESC")
    fun sortByLastOpened(): Flow<List<Document>>
}