package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookmarkEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.CollectionItemEntity
import com.example.data.local.NoteEntity
import com.example.data.local.SurahBookmarkEntity
import com.example.data.model.SearchResult
import com.example.data.model.SearchScope
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Searching : SearchUiState
    data class Results(val query: String, val items: List<SearchResult>) : SearchUiState
}

class SearchViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = QuranRepository.getInstance(application)

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _scope = MutableStateFlow(SearchScope.ALL)
    val scope: StateFlow<SearchScope> = _scope.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        triggerSearch(newQuery, _scope.value)
    }

    fun onScopeChange(newScope: SearchScope) {
        _scope.value = newScope
        if (_query.value.trim().length >= 2) {
            triggerSearch(_query.value, newScope)
        }
    }

    fun runSearchNow() {
        triggerSearch(_query.value, _scope.value, debounceMs = 0L)
    }

    private fun triggerSearch(rawQuery: String, searchScope: SearchScope, debounceMs: Long = 200L) {
        searchJob?.cancel()
        val trimmed = rawQuery.trim()
        if (trimmed.length < 2) {
            _uiState.value = SearchUiState.Idle
            return
        }
        searchJob = viewModelScope.launch {
            _uiState.value = SearchUiState.Searching
            if (debounceMs > 0) delay(debounceMs)
            val results = repository.searchQuran(trimmed, scope = searchScope)
            _uiState.value = SearchUiState.Results(query = trimmed, items = results)
        }
    }
}

class BookmarksViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = QuranRepository.getInstance(application)

    val ayahBookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val surahBookmarks: StateFlow<List<SurahBookmarkEntity>> = repository.surahBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun removeAyahBookmark(globalNumber: Int) {
        viewModelScope.launch { repository.removeBookmark(globalNumber) }
    }

    fun removeSurahBookmark(surahId: Int) {
        viewModelScope.launch { repository.removeSurahBookmark(surahId) }
    }
}

class CollectionsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = QuranRepository.getInstance(application)

    val collections: StateFlow<List<CollectionEntity>> = repository.collections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val collectionItems: StateFlow<List<CollectionItemEntity>> = repository.collectionItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> = repository.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createCollection(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createCollection(name, description)
        }
    }

    fun deleteCollection(collectionId: Long) {
        viewModelScope.launch { repository.deleteCollection(collectionId) }
    }

    fun removeItemFromCollection(collectionId: Long, globalNumber: Int) {
        viewModelScope.launch { repository.removeAyahFromCollection(collectionId, globalNumber) }
    }

    fun deleteNote(globalNumber: Int) {
        viewModelScope.launch { repository.deleteNote(globalNumber) }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    suspend fun importBackupJson(json: String): Int = repository.importBackupJson(json)
}
