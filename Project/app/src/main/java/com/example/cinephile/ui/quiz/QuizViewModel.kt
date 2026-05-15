package com.example.cinephile.ui.quiz

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinephile.data.database.AppDatabase
import com.example.cinephile.data.database.entities.QuizEntity
import com.example.cinephile.data.database.entities.WatchlistEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val quizDao = AppDatabase.getDatabase(application).quizDao()
    private val watchlistDao = AppDatabase.getDatabase(application).watchlistDao()

    val allQuizzes: Flow<List<QuizEntity>> = quizDao.getAllQuizzes()

    fun createQuiz(name: String, watchlistId: Int) {
        viewModelScope.launch {
            val quiz = QuizEntity(
                name = name,
                watchlistId = watchlistId
            )
            quizDao.insert(quiz)
        }
    }

    fun deleteQuiz(quiz: QuizEntity) {
        viewModelScope.launch {
            quizDao.delete(quiz)
        }
    }

    suspend fun getAllWatchlists(): List<WatchlistEntity> {
        return try {
            watchlistDao.getAllWatchlists().first()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}