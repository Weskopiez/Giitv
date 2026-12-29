package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.TmdbRepository
import com.example.domain.LibraryCategory
import com.example.domain.LibraryFilter
import com.example.domain.MediaItem
import com.example.domain.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val repository: TmdbRepository,
    val category: LibraryCategory
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(LibraryFilter.POPULAR)
    val selectedFilter: StateFlow<LibraryFilter> = _selectedFilter.asStateFlow()

    private val _state = MutableStateFlow<UiState<List<MediaItem>>>(UiState.Loading)
    val state: StateFlow<UiState<List<MediaItem>>> = _state.asStateFlow()

    val availableFilters: List<LibraryFilter> = when (category) {
        LibraryCategory.MOVIES -> listOf(
            LibraryFilter.POPULAR,
            LibraryFilter.NOW_PLAYING,
            LibraryFilter.TOP_RATED
        )
        LibraryCategory.SERIES -> listOf(
            LibraryFilter.POPULAR,
            LibraryFilter.TOP_RATED
        )
    }

    init {
        load(LibraryFilter.POPULAR)
    }

    fun selectFilter(filter: LibraryFilter) {
        if (_selectedFilter.value == filter && _state.value is UiState.Success) return
        _selectedFilter.value = filter
        load(filter)
    }

    fun retry() = load(_selectedFilter.value)

    private fun load(filter: LibraryFilter) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            val result = when (category) {
                LibraryCategory.MOVIES -> when (filter) {
                    LibraryFilter.NOW_PLAYING -> repository.getNowPlayingMovies()
                    LibraryFilter.TOP_RATED -> repository.getTopRatedMovies()
                    else -> repository.getPopularMovies()
                }
                LibraryCategory.SERIES -> when (filter) {
                    LibraryFilter.TOP_RATED -> repository.getTopRatedSeries()
                    else -> repository.getPopularSeries()
                }
            }
            _state.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Failed to load catalogue.") }
            )
        }
    }

    companion object {
        fun factory(
            repository: TmdbRepository,
            category: LibraryCategory
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LibraryViewModel(repository, category) as T
            }
        }
    }
}
