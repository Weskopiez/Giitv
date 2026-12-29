package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.giiDataStore by preferencesDataStore(name = "gii_tv_prefs")

class FavouritesStore(private val context: Context) {

    private val activeProfileKey = stringPreferencesKey("active_profile_id")
    private val loggedOutKey = booleanPreferencesKey("is_logged_out")

    private fun favsKey(profileId: String) = stringSetPreferencesKey("favs_$profileId")

    val activeProfileId: Flow<String> = context.giiDataStore.data.map { prefs ->
        prefs[activeProfileKey] ?: Profile.Goldwin.id
    }

    val isLoggedOut: Flow<Boolean> = context.giiDataStore.data.map { prefs ->
        prefs[loggedOutKey] ?: false
    }

    fun observeFavouriteKeys(profileId: String): Flow<Set<String>> =
        context.giiDataStore.data.map { prefs ->
            prefs[favsKey(profileId)] ?: emptySet()
        }

    suspend fun toggleFavourite(profileId: String, stableKey: String): Boolean {
        var isNowAdded = false
        context.giiDataStore.edit { prefs ->
            val key = favsKey(profileId)
            val current = prefs[key]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(stableKey)) {
                current.remove(stableKey)
                isNowAdded = false
            } else {
                current.add(stableKey)
                isNowAdded = true
            }
            prefs[key] = current
        }
        return isNowAdded
    }

    suspend fun selectProfile(profileId: String) {
        context.giiDataStore.edit { prefs ->
            prefs[activeProfileKey] = profileId
            prefs[loggedOutKey] = false
        }
    }

    suspend fun logOut() {
        context.giiDataStore.edit { prefs ->
            prefs[loggedOutKey] = true
        }
    }
}
