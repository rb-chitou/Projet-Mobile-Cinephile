package com.example.cinephile.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Watchlist Entity - Une liste de films créée par l'utilisateur
 */
@Entity(tableName = "watchlists")
data class WatchlistEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val isCurrent: Boolean = false,  // Watchlist actuelle
    val createdAt: Long = System.currentTimeMillis()
)