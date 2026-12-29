package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.TmdbRepository
import com.example.data.local.FavouritesStore
import com.example.domain.MediaItem
import com.example.domain.NotificationItem
import com.example.domain.Profile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
    private val repository: TmdbRepository,
    private val store: FavouritesStore
) : ViewModel() {

    val isDemoMode: Boolean get() = repository.isDemoMode

    val activeProfile: StateFlow<Profile> = store.activeProfileId
        .map { Profile.byId(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Profile.Goldwin)

    val isLoggedOut: StateFlow<Boolean> = store.isLoggedOut
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val favouriteKeys: StateFlow<Set<String>> = store.activeProfileId
        .flatMapLatest { profileId -> store.observeFavouriteKeys(profileId) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    private val _favouriteItems = MutableStateFlow<List<MediaItem>>(emptyList())
    val favouriteItems: StateFlow<List<MediaItem>> = _favouriteItems.asStateFlow()

    private val _ambientBackdropItem = MutableStateFlow<MediaItem?>(null)
    val ambientBackdropItem: StateFlow<MediaItem?> = _ambientBackdropItem.asStateFlow()

    private val _activePlayerItem = MutableStateFlow<MediaItem?>(null)
    val activePlayerItem: StateFlow<MediaItem?> = _activePlayerItem.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    init {
        _notifications.value = repository.getNotifications(emptyList())
        viewModelScope.launch {
            favouriteKeys.collect { keys ->
                _favouriteItems.value = repository.resolveFavourites(keys)
            }
        }
    }

    fun updateAmbientBackdrop(item: MediaItem?) {
        if (item != null) {
            _ambientBackdropItem.value = item
        }
    }

    fun updateNotificationsFromTrending(items: List<MediaItem>) {
        _notifications.value = repository.getNotifications(items)
    }

    fun toggleFavourite(item: MediaItem) {
        viewModelScope.launch {
            val added = store.toggleFavourite(activeProfile.value.id, item.stableKey)
            showToast(if (added) "Added “${item.title}” to My List" else "Removed from My List")
        }
    }

    fun selectProfile(profile: Profile) {
        viewModelScope.launch {
            store.selectProfile(profile.id)
            showToast("Signed in as ${profile.name}")
        }
    }

    fun logOut() {
        viewModelScope.launch {
            store.logOut()
        }
    }

    fun openPlayer(item: MediaItem) {
        _activePlayerItem.value = item
    }

    fun closePlayer() {
        _activePlayerItem.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
        viewModelScope.launch {
            delay(2400)
            if (_toastMessage.value == message) {
                _toastMessage.value = null
            }
        }
    }

    companion object {
        fun factory(repository: TmdbRepository, store: FavouritesStore): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AppViewModel(repository, store) as T
                }
            }
    }
}
