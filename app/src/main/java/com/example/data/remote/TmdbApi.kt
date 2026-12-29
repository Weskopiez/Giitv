package com.example.data.remote

import com.example.data.model.TmdbDetailDto
import com.example.data.model.TmdbGenreListResponse
import com.example.data.model.TmdbMediaListResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {
    @GET("trending/all/week")
    suspend fun getTrendingAll(
        @Query("page") page: Int = 1
    ): TmdbMediaListResponse

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("page") page: Int = 1
    ): TmdbMediaListResponse

    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(
        @Query("page") page: Int = 1
    ): TmdbMediaListResponse

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(
        @Query("page") page: Int = 1
    ): TmdbMediaListResponse

    @GET("tv/popular")
    suspend fun getPopularSeries(
        @Query("page") page: Int = 1
    ): TmdbMediaListResponse

    @GET("tv/top_rated")
    suspend fun getTopRatedSeries(
        @Query("page") page: Int = 1
    ): TmdbMediaListResponse

    @GET("movie/{id}")
    suspend fun getMovieDetail(
        @Path("id") id: Int,
        @Query("append_to_response") appendToResponse: String = "credits"
    ): TmdbDetailDto

    @GET("tv/{id}")
    suspend fun getSeriesDetail(
        @Path("id") id: Int,
        @Query("append_to_response") appendToResponse: String = "credits"
    ): TmdbDetailDto

    @GET("movie/{id}/similar")
    suspend fun getSimilarMovies(
        @Path("id") id: Int
    ): TmdbMediaListResponse

    @GET("tv/{id}/similar")
    suspend fun getSimilarSeries(
        @Path("id") id: Int
    ): TmdbMediaListResponse

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("include_adult") includeAdult: Boolean = false
    ): TmdbMediaListResponse

    @GET("genre/movie/list")
    suspend fun getMovieGenres(): TmdbGenreListResponse

    @GET("genre/tv/list")
    suspend fun getTvGenres(): TmdbGenreListResponse
}
