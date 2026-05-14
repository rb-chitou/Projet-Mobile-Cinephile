package com.example.cinephile.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Quiz Entity - Un quiz basé sur une watchlist
 */
@Entity(tableName = "quizzes")
data class QuizEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val watchlistId: Int,  // Watchlist associée
    val questions: String,  // Questions générées (JSON string)
    val bestScore: Int = 0,  // Meilleur score obtenu
    val timesPlayed: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)