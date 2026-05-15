package com.example.cinephile.data.api

import com.example.cinephile.data.api.models.MovieDetails
import com.example.cinephile.data.api.models.MovieResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Interface API TMDB
 * Documentation : https://developers.themoviedb.org/3
 */
interface TmdbApi {

    /**
     * Rechercher des films par titre
     */
    @GET("search/movie")
    suspend fun searchMovies(
        @Query("api_key") apiKey: String,
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): MovieResponse

    /**
     * Rechercher des films par année de sortie
     * Utilise primary_release_year pour filtrer UNIQUEMENT les films de cette année
     */
    @GET("discover/movie")
    suspend fun searchMoviesByYear(
        @Query("api_key") apiKey: String,
        @Query("primary_release_year") year: Int,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1
    ): MovieResponse

    /**
     * Rechercher des films par genre
     */
    @GET("discover/movie")
    suspend fun searchMoviesByGenre(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int = 1
    ): MovieResponse

    /**
     * Rechercher des films par note minimale
     * @param minRating Note minimale sur 10 (TMDB utilise 0-10)
     */
    @GET("discover/movie")
    suspend fun searchMoviesByRating(
        @Query("api_key") apiKey: String,
        @Query("vote_average.gte") minRating: Double,
        @Query("sort_by") sortBy: String = "vote_average.desc",
        @Query("page") page: Int = 1
    ): MovieResponse

    /**
     * Obtenir les détails complets d'un film
     * Inclut les crédits (cast & crew)
     */
    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("append_to_response") appendToResponse: String = "credits"
    ): MovieDetails

    /**
     * Films populaires
     */
    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int = 1
    ): MovieResponse

    /**
     * Films similaires à un film donné
     */
    @GET("movie/{movie_id}/similar")
    suspend fun getSimilarMovies(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("page") page: Int = 1
    ): MovieResponse
}