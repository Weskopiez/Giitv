package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.TmdbRepository
import com.example.domain.MediaItem
import com.example.domain.UiState
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeFeed(
    val heroItems: List<MediaItem>,
    val trending: List<MediaItem>,
    val popularMovies: List<MediaItem>,
    val popularSeries: List<MediaItem>
)

class HomeViewModel(
    private val repository: TmdbRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<HomeFeed>>(UiState.Loading)
    val state: StateFlow<UiState<HomeFeed>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            val trendingDeferred = async { repository.getTrending() }
            val moviesDeferred = async { repository.getPopularMovies() }
            val seriesDeferred = async { repository.getPopularSeries() }

            val trendingResult = trendingDeferred.await()
            val moviesResult = moviesDeferred.await()
            val seriesResult = seriesDeferred.await()

            val firstError = trendingResult.exceptionOrNull()
                ?: moviesResult.exceptionOrNull()
                ?: seriesResult.exceptionOrNull()

            val trending = trendingResult.getOrDefault(emptyList())
            val movies = moviesResult.getOrDefault(emptyList())
            val series = seriesResult.getOrDefault(emptyList())

            if (trending.isEmpty() && movies.isEmpty() && series.isEmpty()) {
                _state.value = UiState.Error(firstError?.message ?: "Unable to load home catalogue.")
            } else {
                val heroItems = trending.take(4).ifEmpty { movies.take(4) }
                _state.value = UiState.Success(
                    HomeFeed(
                        heroItems = heroItems,
                        trending = trending,
                        popularMovies = movies,
                        popularSeries = series
                    )
                )
            }
        }
    }

    companion object {
        fun factory(repository: TmdbRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(repository) as T
                }
            }
    }
}
