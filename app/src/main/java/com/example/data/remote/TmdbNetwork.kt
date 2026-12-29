package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object TmdbNetwork {
    const val BASE_URL = "https://api.themoviedb.org/3/"
    const val IMAGE_BASE_POSTER = "https://image.tmdb.org/t/p/w500"
    const val IMAGE_BASE_BACKDROP = "https://image.tmdb.org/t/p/w1280"

    private const val PLACEHOLDER_KEY = "MY_TMDB_API_KEY"

    val apiKey: String
        get() = runCatching { BuildConfig.TMDB_API_KEY.trim() }.getOrDefault("")

    val isDemoMode: Boolean
        get() = apiKey.isEmpty() || apiKey.equals(PLACEHOLDER_KEY, ignoreCase = true)

    fun createApi(): TmdbApi {
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val url = original.url.newBuilder()
                .addQueryParameter("api_key", apiKey)
                .addQueryParameter("language", "en-US")
                .build()
            chain.proceed(original.newBuilder().url(url).build())
        }

        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val okHttp = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        val moshi = Moshi.Builder().build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TmdbApi::class.java)
    }

    fun posterUrl(path: String?): String? =
        path?.takeIf { it.isNotBlank() }?.let { "$IMAGE_BASE_POSTER$it" }

    fun backdropUrl(path: String?): String? =
        path?.takeIf { it.isNotBlank() }?.let { "$IMAGE_BASE_BACKDROP$it" }
}
