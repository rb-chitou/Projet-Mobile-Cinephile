package com.example.cinephile.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Movie Entity - Un film avec ses infos et métadonnées utilisateur
 */
@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey
    val id: Int,  // ID du film depuis TMDB
    val title: String,
    val posterPath: String? = null,
    val releaseDate: String? = null,
    val overview: String? = null,
    val voteAverage: Double = 0.0,  // Note TMDB
    val runtime: Int? = null,
    val director: String? = null,
    val cast: String? = null,  // Liste d'acteurs séparés par virgules
    val genres: String? = null,  // Liste de genres séparés par virgules

    // Métadonnées utilisateur
    val userRating: Float = 0f,  // Note de l'utilisateur (0.5 - 5.0)
    val isFavorite: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)