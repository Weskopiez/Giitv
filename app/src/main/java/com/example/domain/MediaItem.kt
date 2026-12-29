package com.example.domain

import androidx.annotation.DrawableRes

enum class MediaType(val wireValue: String) {
    MOVIE("movie"),
    TV("tv");

    companion object {
        fun fromWire(value: String?): MediaType =
            if (value.equals("tv", ignoreCase = true)) TV else MOVIE
    }
}

enum class ProfileAccent {
    PERIWINKLE,
    CORAL
}

data class Profile(
    val id: String,
    val name: String,
    val roleSummary: String,
    val initials: String,
    val accent: ProfileAccent
) {
    companion object {
        val Goldwin = Profile(
            id = "goldwin",
            name = "Goldwin",
            roleSummary = "Cinema • Sci-Fi • Thrillers",
            initials = "G",
            accent = ProfileAccent.PERIWINKLE
        )

        val Tziona = Profile(
            id = "tziona",
            name = "Tziona",
            roleSummary = "Series • Fantasy • Drama",
            initials = "T",
            accent = ProfileAccent.CORAL
        )

        val All = listOf(Goldwin, Tziona)

        fun byId(id: String?): Profile = All.firstOrNull { it.id == id } ?: Goldwin
    }
}

data class MediaItem(
    val id: Int,
    val mediaType: MediaType,
    val title: String,
    val overview: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    @param:DrawableRes val fallbackRes: Int,
    val releaseYear: String,
    val rating: Double,
    val genres: List<String>,
    val runtimeLabel: String? = null,
    val tagline: String? = null,
    val cast: List<String> = emptyList(),
    val cardPaletteIndex: Int = 0
) {
    val stableKey: String get() = "${mediaType.name}:$id"

    val primaryGenreLine: String
        get() = genres.take(2).joinToString(" • ").ifBlank {
            if (mediaType == MediaType.MOVIE) "Feature Film" else "Series"
        }

    val formattedRating: String
        get() = String.format(java.util.Locale.US, "%.1f", rating)
}

data class NotificationItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val mediaType: MediaType,
    val mediaId: Int
)

enum class LibraryCategory {
    MOVIES,
    SERIES
}

enum class LibraryFilter {
    ALL,
    POPULAR,
    TOP_RATED,
    NOW_PLAYING
}

sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
