package com.example.cinephile.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Table de liaison Many-to-Many entre Watchlists et Films
 * Un film peut être dans plusieurs watchlists
 * Une watchlist peut contenir plusieurs films
 */
@Entity(
    tableName = "watchlist_movie_cross_ref",
    primaryKeys = ["watchlistId", "movieId"],
    foreignKeys = [
        ForeignKey(
            entity = WatchlistEntity::class,
            parentColumns = ["id"],
            childColumns = ["watchlistId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movieId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("watchlistId"), Index("movieId")]
)
data class WatchlistMovieCrossRef(
    val watchlistId: Int,
    val movieId: Int,
    val addedAt: Long = System.currentTimeMillis()
)