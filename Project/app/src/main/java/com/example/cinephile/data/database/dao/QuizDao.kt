package com.example.cinephile.data.database.dao

import androidx.room.*
import com.example.cinephile.data.database.entities.QuizEntity
import kotlinx.coroutines.flow.Flow

/**
 * QuizDao - Opérations sur les quiz
 */
@Dao
interface QuizDao {

    @Query("SELECT * FROM quizzes ORDER BY createdAt DESC")
    fun getAllQuizzes(): Flow<List<QuizEntity>>

    @Query("SELECT * FROM quizzes WHERE watchlistId = :watchlistId")
    fun getQuizzesForWatchlist(watchlistId: Int): Flow<List<QuizEntity>>

    @Query("SELECT * FROM quizzes WHERE id = :quizId")
    suspend fun getQuizById(quizId: Int): QuizEntity?

    @Insert
    suspend fun insert(quiz: QuizEntity): Long

    @Update
    suspend fun update(quiz: QuizEntity)

    @Delete
    suspend fun delete(quiz: QuizEntity)

    @Query("UPDATE quizzes SET bestScore = :score, timesPlayed = timesPlayed + 1 WHERE id = :quizId")
    suspend fun updateScore(quizId: Int, score: Int)
}