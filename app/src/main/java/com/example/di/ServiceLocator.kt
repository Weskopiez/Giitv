package com.example.di

import android.content.Context
import com.example.data.TmdbRepository
import com.example.data.local.FavouritesStore
import com.example.data.remote.TmdbNetwork

object ServiceLocator {
    @Volatile
    private var initialized = false

    lateinit var repository: TmdbRepository
        private set

    lateinit var favouritesStore: FavouritesStore
        private set

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val appContext = context.applicationContext
            repository = TmdbRepository(TmdbNetwork.createApi())
            favouritesStore = FavouritesStore(appContext)
            initialized = true
        }
    }
}
