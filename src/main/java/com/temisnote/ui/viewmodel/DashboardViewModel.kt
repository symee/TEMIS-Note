package com.temisnote.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.temisnote.data.local.entity.Document
import com.temisnote.data.local.entity.DocumentType
import com.temisnote.data.repository.DocumentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: DocumentRepository
) : ViewModel() {
    
    val documents: LiveData<List<Document>> = repository.getAllDocuments()
    private val _searchResults = MutableLiveData<List<Document>>()
    val searchResults: LiveData<List<Document>> = _searchResults
    
    suspend fun createDocument(title: String, type: DocumentType): Document {
        return repository.createDocument(title, type)
    }
    
    fun updateLastOpened(id: String) {
        viewModelScope.launch { repository.updateLastOpened(id) }
    }
    
    fun toggleFavorite(id: String) {
        viewModelScope.launch { repository.toggleFavorite(id) }
    }
    
    fun deleteDocument(id: String) {
        viewModelScope.launch { repository.deleteDocument(id) }
    }
    
    fun search(query: String) {
        viewModelScope.launch {
            _searchResults.value = repository.searchDocuments(query)
        }
    }
}