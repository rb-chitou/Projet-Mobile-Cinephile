package com.example.cinephile.ui.quiz

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.cinephile.data.database.AppDatabase
import com.example.cinephile.data.database.entities.MovieEntity
import com.example.cinephile.utils.QuizGenerator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class QuizPlayViewModel(application: Application) : AndroidViewModel(application) {

    private val quizDao = AppDatabase.getDatabase(application).quizDao()
    private val watchlistDao = AppDatabase.getDatabase(application).watchlistDao()

    private var questions = listOf<QuizGenerator.Question>()
    private var currentQuestionIndex = 0

    private val _currentQuestion = MutableLiveData<QuizGenerator.Question?>()
    val currentQuestion: LiveData<QuizGenerator.Question?> = _currentQuestion

    private val _score = MutableLiveData<Int>(0)
    val score: LiveData<Int> = _score

    val totalQuestions: Int
        get() = questions.size

    /**
     * Charger le quiz et générer les questions
     */
    fun loadQuiz(quizId: Int) {
        viewModelScope.launch {
            try {
                // 1. Charger le quiz
                val quiz = quizDao.getQuizById(quizId) ?: return@launch

                // 2. Charger les films de la watchlist
                val movies = watchlistDao.getMoviesInWatchlist(quiz.watchlistId).first()

                // 3. Générer les questions (max 10)
                questions = QuizGenerator.generateQuestions(movies).take(10)

                // 4. Réinitialiser et afficher la première question
                currentQuestionIndex = 0
                _score.value = 0
                showCurrentQuestion()
            } catch (e: Exception) {
                e.printStackTrace()
                _currentQuestion.value = null
            }
        }
    }

    private fun showCurrentQuestion() {
        if (currentQuestionIndex < questions.size) {
            _currentQuestion.value = questions[currentQuestionIndex]
        } else {
            _currentQuestion.value = null // Quiz terminé
        }
    }

    fun checkAnswer(selectedAnswer: String): Boolean {
        val correct = _currentQuestion.value?.correctAnswer == selectedAnswer
        if (correct) {
            _score.value = (_score.value ?: 0) + 1
        }
        return correct
    }

    fun nextQuestion() {
        currentQuestionIndex++
        showCurrentQuestion()
    }
}