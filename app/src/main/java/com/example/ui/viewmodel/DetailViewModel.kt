package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.TmdbRepository
import com.example.domain.MediaItem
import com.example.domain.MediaType
import com.example.domain.UiState
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailPayload(
    val item: MediaItem,
    val similar: List<MediaItem>
)

class DetailViewModel(
    private val repository: TmdbRepository,
    private val mediaType: MediaType,
    private val mediaId: Int
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<DetailPayload>>(UiState.Loading)
    val state: StateFlow<UiState<DetailPayload>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            val detailDeferred = async { repository.getDetail(mediaType, mediaId) }
            val similarDeferred = async { repository.getSimilar(mediaType, mediaId) }

            val detailResult = detailDeferred.await()
            val similarList = similarDeferred.await().getOrDefault(emptyList())

            _state.value = detailResult.fold(
                onSuccess = { UiState.Success(DetailPayload(it, similarList)) },
                onFailure = { UiState.Error(it.message ?: "Unable to load title details.") }
            )
        }
    }

    companion object {
        fun factory(
            repository: TmdbRepository,
            mediaType: MediaType,
            mediaId: Int
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DetailViewModel(repository, mediaType, mediaId) as T
            }
        }
    }
}
