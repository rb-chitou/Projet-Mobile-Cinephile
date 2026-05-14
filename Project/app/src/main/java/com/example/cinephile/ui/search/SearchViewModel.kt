package com.example.cinephile.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinephile.data.api.RetrofitInstance
import com.example.cinephile.data.api.models.Movie
import com.example.cinephile.utils.Constants
import kotlinx.coroutines.launch

/**
 * SearchViewModel - Gère la recherche de films via l'API TMDB
 */
class SearchViewModel : ViewModel() {

    // LiveData privé (modifiable)
    private val _movies = MutableLiveData<List<Movie>>()

    // LiveData public (lecture seule)
    val movies: LiveData<List<Movie>> = _movies

    // État de chargement
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Messages d'erreur
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    /**
     * Rechercher des films par titre
     */
    fun searchMovies(query: String) {
        if (query.isBlank()) {
            _errorMessage.value = "Please enter a search query"
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.searchMovies(
                    apiKey = Constants.API_KEY,
                    query = query
                )
                _movies.value = response.results
                _isLoading.value = false

            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Rechercher des films par année
     */
    fun searchMoviesByYear(year: Int) {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.searchMoviesByYear(
                    apiKey = Constants.API_KEY,
                    year = year
                )
                _movies.value = response.results
                _isLoading.value = false

            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Obtenir les films populaires (pour tester)
     */
    fun getPopularMovies() {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getPopularMovies(
                    apiKey = Constants.API_KEY
                )
                _movies.value = response.results
                _isLoading.value = false

            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Effacer les messages d'erreur
     */
    fun clearError() {
        _errorMessage.value = null
    }
}