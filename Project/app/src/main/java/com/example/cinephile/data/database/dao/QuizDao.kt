package com.example.cinephile.data.database.dao

import androidx.room.*
import com.example.cinephile.data.database.entities.QuizEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quiz: QuizEntity): Long

    @Update
    suspend fun update(quiz: QuizEntity)

    @Delete
    suspend fun delete(quiz: QuizEntity)

    @Query("SELECT * FROM quizzes ORDER BY createdAt DESC")
    fun getAllQuizzes(): Flow<List<QuizEntity>>

    @Query("SELECT * FROM quizzes WHERE id = :quizId")
    suspend fun getQuizById(quizId: Int): QuizEntity?

    @Query("SELECT * FROM quizzes WHERE watchlistId = :watchlistId")
    fun getQuizzesByWatchlist(watchlistId: Int): Flow<List<QuizEntity>>
}