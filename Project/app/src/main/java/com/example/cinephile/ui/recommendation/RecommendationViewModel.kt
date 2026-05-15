package com.example.cinephile.ui.recommendation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.cinephile.data.api.RetrofitInstance
import com.example.cinephile.data.api.models.Movie
import com.example.cinephile.data.database.AppDatabase
import com.example.cinephile.utils.Constants
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class RecommendationViewModel(application: Application) : AndroidViewModel(application) {

    private val movieDao = AppDatabase.getDatabase(application).movieDao()

    private val _recommendations = MutableLiveData<List<Movie>>()
    val recommendations: LiveData<List<Movie>> = _recommendations

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isEmpty = MutableLiveData<Boolean>()
    val isEmpty: LiveData<Boolean> = _isEmpty

    fun loadRecommendations() {
        viewModelScope.launch {
            _isLoading.value = true

            // 1. Récupérer les films favoris et notés depuis Room
            val allMovies = movieDao.getAllMovies().first()
            val sourceMovies = allMovies.filter { it.isFavorite || it.userRating >= 3f }

            if (sourceMovies.isEmpty()) {
                _isEmpty.value = true
                _isLoading.value = false
                return@launch
            }

            val seenIds = allMovies.map { it.id }.toSet()

            // 2. Pour chaque film source, récupérer les films similaires en parallèle
            val scoreMap = mutableMapOf<Int, Pair<Movie, Int>>()

            val jobs = sourceMovies.map { sourceMovie ->
                async {
                    try {
                        val similar = RetrofitInstance.api.getSimilarMovies(
                            movieId = sourceMovie.id,
                            apiKey = Constants.API_KEY
                        ).results

                        // Bonus si le film source est favori ET bien noté
                        val bonus = if (sourceMovie.isFavorite && sourceMovie.userRating >= 3f) 2 else 1

                        similar.filter { it.id !in seenIds }
                            .forEach { movie ->
                                val current = scoreMap[movie.id]
                                if (current == null) {
                                    scoreMap[movie.id] = Pair(movie, bonus)
                                } else {
                                    scoreMap[movie.id] = Pair(movie, current.second + bonus)
                                }
                            }
                    } catch (_: Exception) {}
                }
            }
            jobs.awaitAll()

            // 3. Trier par score décroissant, prendre les 20 meilleurs
            val sorted = scoreMap.values
                .sortedByDescending { it.second }
                .take(20)
                .map { it.first }

            _recommendations.value = sorted
            _isEmpty.value = sorted.isEmpty()
            _isLoading.value = false
        }
    }
}
