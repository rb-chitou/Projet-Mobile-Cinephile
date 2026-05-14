package com.example.cinephile.data.api.models

import com.google.gson.annotations.SerializedName

/**
 * Modèles de données pour l'API TMDB
 */

// Réponse de recherche de films
data class MovieResponse(
    val page: Int,
    val results: List<Movie>,
    @SerializedName("total_pages")
    val totalPages: Int,
    @SerializedName("total_results")
    val totalResults: Int
)

// Film dans les résultats de recherche
data class Movie(
    val id: Int,
    val title: String,
    @SerializedName("poster_path")
    val posterPath: String?,
    @SerializedName("release_date")
    val releaseDate: String?,
    val overview: String?,
    @SerializedName("vote_average")
    val voteAverage: Double?,
    @SerializedName("genre_ids")
    val genreIds: List<Int>?
)

// Détails complets d'un film
data class MovieDetails(
    val id: Int,
    val title: String,
    @SerializedName("poster_path")
    val posterPath: String?,
    @SerializedName("backdrop_path")
    val backdropPath: String?,
    @SerializedName("release_date")
    val releaseDate: String?,
    val overview: String?,
    val runtime: Int?,
    val genres: List<Genre>?,
    @SerializedName("vote_average")
    val voteAverage: Double?,
    val credits: Credits?
)

data class Genre(
    val id: Int,
    val name: String
)

data class Credits(
    val cast: List<Cast>?,
    val crew: List<Crew>?
)

data class Cast(
    val id: Int,
    val name: String,
    val character: String?,
    @SerializedName("profile_path")
    val profilePath: String?
)

data class Crew(
    val id: Int,
    val name: String,
    val job: String?,
    val department: String?
)