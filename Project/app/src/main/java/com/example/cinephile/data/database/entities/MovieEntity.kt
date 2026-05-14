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
    val posterPath: String?,
    val releaseDate: String?,
    val overview: String?,
    val director: String?,
    val cast: String?,  // Liste d'acteurs (JSON string)

    // Métadonnées utilisateur
    val rating: Float = 0f,  // Note de l'utilisateur (0.5 - 5.0)
    val isFavorite: Boolean = false,
    val watchlistId: Int?,  // ID de la watchlist contenant ce film
    val addedAt: Long = System.currentTimeMillis()
)