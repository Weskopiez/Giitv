package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DemoCatalog
import com.example.data.TmdbRepository
import com.example.domain.MediaItem
import com.example.domain.UiState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val repository: TmdbRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _results = MutableStateFlow<UiState<List<MediaItem>>>(UiState.Success(emptyList()))
    val results: StateFlow<UiState<List<MediaItem>>> = _results.asStateFlow()

    val suggestions: List<String> = DemoCatalog.trendingSuggestions

    init {
        viewModelScope.launch {
            _query
                .debounce(350)
                .distinctUntilChanged()
                .collectLatest { text ->
                    performSearch(text)
                }
        }
    }

    fun updateQuery(newQuery: String) {
        _query.value = newQuery
        if (newQuery.trim().length < 2) {
            _results.value = UiState.Success(emptyList())
        }
    }

    fun submitSuggestion(suggestion: String) {
        _query.value = suggestion
        viewModelScope.launch {
            performSearch(suggestion)
        }
    }

    fun retry() {
        viewModelScope.launch {
            performSearch(_query.value)
        }
    }

    private suspend fun performSearch(raw: String) {
        val cleaned = raw.trim()
        if (cleaned.length < 2) {
            _results.value = UiState.Success(emptyList())
            return
        }
        _results.value = UiState.Loading
        val response = repository.search(cleaned)
        _results.value = response.fold(
            onSuccess = { UiState.Success(it) },
            onFailure = { UiState.Error(it.message ?: "Search failed.") }
        )
    }

    companion object {
        fun factory(repository: TmdbRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SearchViewModel(repository) as T
                }
            }
    }
}
