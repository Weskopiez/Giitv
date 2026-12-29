package com.example.data

import com.example.R
import com.example.data.model.TmdbDetailDto
import com.example.data.model.TmdbMediaDto
import com.example.data.remote.TmdbApi
import com.example.data.remote.TmdbNetwork
import com.example.domain.MediaItem
import com.example.domain.MediaType
import com.example.domain.NotificationItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class TmdbRepository(
    private val api: TmdbApi
) {
    val isDemoMode: Boolean get() = TmdbNetwork.isDemoMode

    private var movieGenreMap: Map<Int, String> = emptyMap()
    private var tvGenreMap: Map<Int, String> = emptyMap()

    private val fallbackDrawables = listOf(
        R.drawable.img_hero_dune_vista,
        R.drawable.img_hero_orbital_horizon,
        R.drawable.img_hero_noir_city,
        R.drawable.img_hero_cloud_citadel
    )

    private fun fallbackFor(id: Int): Int =
        fallbackDrawables[kotlin.math.abs(id) % fallbackDrawables.size]

    private suspend fun ensureGenres() {
        if (movieGenreMap.isNotEmpty() && tvGenreMap.isNotEmpty()) return
        runCatching {
            if (movieGenreMap.isEmpty()) {
                movieGenreMap = api.getMovieGenres().genres.associate { it.id to it.name }
            }
            if (tvGenreMap.isEmpty()) {
                tvGenreMap = api.getTvGenres().genres.associate { it.id to it.name }
            }
        }
    }

    suspend fun getTrending(): Result<List<MediaItem>> = withContext(Dispatchers.IO) {
        if (isDemoMode) return@withContext Result.success(DemoCatalog.trending())
        safeCall {
            ensureGenres()
            api.getTrendingAll().results
                .filter { it.mediaType != "person" }
                .map { it.toMediaItem(fallbackType = MediaType.MOVIE) }
        }
    }

    suspend fun getPopularMovies(): Result<List<MediaItem>> = withContext(Dispatchers.IO) {
        if (isDemoMode) return@withContext Result.success(DemoCatalog.popularMovies())
        safeCall {
            ensureGenres()
            api.getPopularMovies().results.map { it.toMediaItem(MediaType.MOVIE) }
        }
    }

    suspend fun getNowPlayingMovies(): Result<List<MediaItem>> = withContext(Dispatchers.IO) {
        if (isDemoMode) return@withContext Result.success(DemoCatalog.nowPlayingMovies())
        safeCall {
            ensureGenres()
            api.getNowPlayingMovies().results.map { it.toMediaItem(MediaType.MOVIE) }
        }
    }

    suspend fun getTopRatedMovies(): Result<List<MediaItem>> = withContext(Dispatchers.IO) {
        if (isDemoMode) return@withContext Result.success(DemoCatalog.topRatedMovies())
        safeCall {
            ensureGenres()
            api.getTopRatedMovies().results.map { it.toMediaItem(MediaType.MOVIE) }
        }
    }

    suspend fun getPopularSeries(): Result<List<MediaItem>> = withContext(Dispatchers.IO) {
        if (isDemoMode) return@withContext Result.success(DemoCatalog.popularSeries())
        safeCall {
            ensureGenres()
            api.getPopularSeries().results.map { it.toMediaItem(MediaType.TV) }
        }
    }

    suspend fun getTopRatedSeries(): Result<List<MediaItem>> = withContext(Dispatchers.IO) {
        if (isDemoMode) return@withContext Result.success(DemoCatalog.topRatedSeries())
        safeCall {
            ensureGenres()
            api.getTopRatedSeries().results.map { it.toMediaItem(MediaType.TV) }
        }
    }

    suspend fun getDetail(type: MediaType, id: Int): Result<MediaItem> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            val found = DemoCatalog.findByKey(type, id)
            return@withContext if (found != null) {
                Result.success(found)
            } else {
                Result.failure(NoSuchElementException("Title not found"))
            }
        }
        safeCall {
            val dto = when (type) {
                MediaType.MOVIE -> api.getMovieDetail(id)
                MediaType.TV -> api.getSeriesDetail(id)
            }
            dto.toMediaItem(type)
        }
    }

    suspend fun getSimilar(type: MediaType, id: Int): Result<List<MediaItem>> = withContext(Dispatchers.IO) {
        if (isDemoMode) return@withContext Result.success(DemoCatalog.similar(type, id))
        safeCall {
            ensureGenres()
            val results = when (type) {
                MediaType.MOVIE -> api.getSimilarMovies(id).results
                MediaType.TV -> api.getSimilarSeries(id).results
            }
            results.take(10).map { it.toMediaItem(type) }
        }
    }

    suspend fun search(query: String): Result<List<MediaItem>> = withContext(Dispatchers.IO) {
        if (query.trim().length < 2) return@withContext Result.success(emptyList())
        if (isDemoMode) return@withContext Result.success(DemoCatalog.search(query))
        safeCall {
            ensureGenres()
            api.searchMulti(query).results
                .filter { it.mediaType == "movie" || it.mediaType == "tv" }
                .map { it.toMediaItem(MediaType.MOVIE) }
        }
    }

    fun getNotifications(liveTrending: List<MediaItem>): List<NotificationItem> {
        if (isDemoMode || liveTrending.isEmpty()) return DemoCatalog.notifications()
        return liveTrending.take(3).mapIndexed { idx, item ->
            NotificationItem(
                id = "live_${item.stableKey}",
                title = "${item.title} is trending",
                subtitle = "${item.primaryGenreLine} • ${item.formattedRating}★",
                badge = if (idx == 0) "HOT" else item.mediaType.name,
                mediaType = item.mediaType,
                mediaId = item.id
            )
        }
    }

    suspend fun resolveFavourites(keys: Set<String>): List<MediaItem> = withContext(Dispatchers.IO) {
        if (keys.isEmpty()) return@withContext emptyList()
        if (isDemoMode) {
            return@withContext DemoCatalog.allItems.filter { it.stableKey in keys }
        }
        keys.mapNotNull { encoded ->
            val parts = encoded.split(":")
            if (parts.size != 2) return@mapNotNull null
            val type = MediaType.fromWire(parts[0])
            val id = parts[1].toIntOrNull() ?: return@mapNotNull null
            getDetail(type, id).getOrNull()
        }
    }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (io: IOException) {
            Result.failure(Exception("Unable to reach TMDB. Check your connection.", io))
        } catch (t: Throwable) {
            Result.failure(Exception(t.message ?: "Unexpected error loading titles.", t))
        }
    }

    private fun TmdbMediaDto.toMediaItem(fallbackType: MediaType): MediaItem {
        val resolvedType = if (mediaType != null) MediaType.fromWire(mediaType) else fallbackType
        val genreMap = if (resolvedType == MediaType.MOVIE) movieGenreMap else tvGenreMap
        val mappedGenres = genreIds.mapNotNull { genreMap[it] }
        val rawDate = releaseDate ?: firstAirDate
        return MediaItem(
            id = id,
            mediaType = resolvedType,
            title = (title ?: name).orEmpty().ifBlank { "Untitled" },
            overview = overview.orEmpty().ifBlank { "No synopsis available yet." },
            posterUrl = TmdbNetwork.posterUrl(posterPath),
            backdropUrl = TmdbNetwork.backdropUrl(backdropPath ?: posterPath),
            fallbackRes = fallbackFor(id),
            releaseYear = rawDate?.take(4).orEmpty().ifBlank { "—" },
            rating = voteAverage ?: 0.0,
            genres = mappedGenres,
            cardPaletteIndex = kotlin.math.abs(id) % 6
        )
    }

    private fun TmdbDetailDto.toMediaItem(type: MediaType): MediaItem {
        val rawDate = releaseDate ?: firstAirDate
        val runtimeLabel = when {
            runtime != null && runtime > 0 -> "${runtime / 60}h ${runtime % 60}m"
            numberOfSeasons != null && numberOfSeasons > 0 ->
                if (numberOfSeasons == 1) "1 Season" else "$numberOfSeasons Seasons"
            else -> null
        }
        return MediaItem(
            id = id,
            mediaType = type,
            title = (title ?: name).orEmpty().ifBlank { "Untitled" },
            overview = overview.orEmpty().ifBlank { "No synopsis available yet." },
            posterUrl = TmdbNetwork.posterUrl(posterPath),
            backdropUrl = TmdbNetwork.backdropUrl(backdropPath ?: posterPath),
            fallbackRes = fallbackFor(id),
            releaseYear = rawDate?.take(4).orEmpty().ifBlank { "—" },
            rating = voteAverage ?: 0.0,
            genres = genres.map { it.name },
            runtimeLabel = runtimeLabel,
            tagline = tagline?.takeIf { it.isNotBlank() },
            cast = credits?.cast?.take(6)?.map { it.name }.orEmpty(),
            cardPaletteIndex = kotlin.math.abs(id) % 6
        )
    }
}
