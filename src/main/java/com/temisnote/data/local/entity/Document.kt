package com.temisnote.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "documents")
data class Document(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val type: DocumentType,
    val content: String = "",
    val folderId: String? = null,
    val isFavorite: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastModified: Long = System.currentTimeMillis(),
    val lastOpened: Long = System.currentTimeMillis(),
    val version: Int = 1
)

enum class DocumentType {
    NOTE, SPREADSHEET, DOCUMENT, ACCOUNTING
}