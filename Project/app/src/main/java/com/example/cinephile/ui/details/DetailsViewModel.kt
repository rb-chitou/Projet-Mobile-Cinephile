package com.example.cinephile.ui.details

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.asLiveData
import com.example.cinephile.data.api.RetrofitInstance
import com.example.cinephile.data.api.models.MovieDetails
import com.example.cinephile.data.database.AppDatabase
import com.example.cinephile.data.database.entities.MovieEntity
import com.example.cinephile.utils.Constants
import kotlinx.coroutines.launch

/**
 * DetailsViewModel - Gère les détails d'un film et les actions (favoris, watchlist, rating)
 */
class DetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val movieDao = database.movieDao()
    private val watchlistDao = database.watchlistDao()

    val watchlists = watchlistDao.getAllWatchlists().asLiveData()

    // Détails du film depuis l'API
    private val _movieDetails = MutableLiveData<MovieDetails>()
    val movieDetails: LiveData<MovieDetails> = _movieDetails

    // Film depuis la base de données locale
    private val _localMovie = MutableLiveData<MovieEntity?>()
    val localMovie: LiveData<MovieEntity?> = _localMovie

    // État de chargement
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Messages d'erreur
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // Messages de succès
    private val _successMessage = MutableLiveData<String?>()
    val successMessage: LiveData<String?> = _successMessage

    /**
     * Charger les détails d'un film depuis l'API
     */
    fun loadMovieDetails(movieId: Int) {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                // 1. Charger depuis l'API
                val details = RetrofitInstance.api.getMovieDetails(
                    movieId = movieId,
                    apiKey = Constants.API_KEY
                )
                _movieDetails.value = details

                // 2. Vérifier si le film existe dans la BDD locale
                val localMovie = movieDao.getMovieById(movieId)
                _localMovie.value = localMovie

                _isLoading.value = false

            } catch (e: Exception) {
                _errorMessage.value = "Error loading movie: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Mettre à jour la note du film (0.5 - 5.0)
     */
    fun updateRating(movieId: Int, rating: Float) {
        viewModelScope.launch {
            try {
                // Vérifier si le film existe déjà
                var movie = movieDao.getMovieById(movieId)

                if (movie == null) {
                    // Film pas encore en BDD → Le créer depuis les détails API
                    val details = _movieDetails.value
                    if (details != null) {
                        movie = convertDetailsToEntity(details, rating)
                        movieDao.insert(movie)
                    }
                } else {
                    // Film existe → Juste mettre à jour la note
                    movieDao.updateRating(movieId, rating)
                }

                // Recharger le film local
                _localMovie.value = movieDao.getMovieById(movieId)
                _successMessage.value = "Rating saved: $rating stars"

            } catch (e: Exception) {
                _errorMessage.value = "Error saving rating: ${e.message}"
            }
        }
    }

    /**
     * Basculer l'état favori du film
     */
    fun toggleFavorite(movieId: Int) {
        viewModelScope.launch {
            try {
                var movie = movieDao.getMovieById(movieId)

                if (movie == null) {
                    // Film pas en BDD → Le créer comme favori
                    val details = _movieDetails.value
                    if (details != null) {
                        movie = convertDetailsToEntity(details, isFavorite = true)
                        movieDao.insert(movie)
                        _successMessage.value = "Added to favorites"
                    }
                } else {
                    // Inverser l'état favori
                    val newStatus = !movie.isFavorite
                    movieDao.updateFavoriteStatus(movieId, newStatus)

                    _successMessage.value = if (newStatus) {
                        "Added to favorites"
                    } else {
                        "Removed from favorites"
                    }
                }

                // Recharger
                _localMovie.value = movieDao.getMovieById(movieId)

            } catch (e: Exception) {
                _errorMessage.value = "Error updating favorites: ${e.message}"
            }
        }
    }

    /**
     * Ajouter/Retirer le film de la watchlist actuelle
     */
    fun toggleWatchlist(movieId: Int) {
        viewModelScope.launch {
            try {
                // Récupérer la watchlist actuelle
                val currentWatchlist = watchlistDao.getCurrentWatchlist()

                if (currentWatchlist == null) {
                    _errorMessage.value = "No active watchlist. Create one first!"
                    return@launch
                }

                var movie = movieDao.getMovieById(movieId)

                if (movie == null) {
                    // Film pas en BDD → Le créer dans la watchlist
                    val details = _movieDetails.value
                    if (details != null) {
                        movie = convertDetailsToEntity(details, watchlistId = currentWatchlist.id)
                        movieDao.insert(movie)
                        _successMessage.value = "Added to watchlist: ${currentWatchlist.name}"
                    }
                } else {
                    if (movie.watchlistId == currentWatchlist.id) {
                        // Déjà dans cette watchlist → Retirer
                        movieDao.update(movie.copy(watchlistId = null))
                        _successMessage.value = "Removed from watchlist"
                    } else {
                        // Pas dans cette watchlist → Ajouter
                        movieDao.update(movie.copy(watchlistId = currentWatchlist.id))
                        _successMessage.value = "Added to watchlist: ${currentWatchlist.name}"
                    }
                }

                // Recharger
                _localMovie.value = movieDao.getMovieById(movieId)

            } catch (e: Exception) {
                _errorMessage.value = "Error updating watchlist: ${e.message}"
            }
        }
    }

    /**
     * Ajouter le film dans une watchlist spécifique
     */
    fun addToWatchlist(movieId: Int, watchlistId: Int, watchlistName: String) {
        viewModelScope.launch {
            try {
                var movie = movieDao.getMovieById(movieId)
                val details = _movieDetails.value ?: return@launch

                if (movie == null) {
                    movie = convertDetailsToEntity(details, watchlistId = watchlistId)
                    movieDao.insert(movie)
                } else {
                    movieDao.update(movie.copy(watchlistId = watchlistId))
                }

                _localMovie.value = movieDao.getMovieById(movieId)
                _successMessage.value = "Added to \"$watchlistName\""
            } catch (e: Exception) {
                _errorMessage.value = "Error adding to watchlist: ${e.message}"
            }
        }
    }

    /**
     * Convertir MovieDetails (API) en MovieEntity (Database)
     */
    private fun convertDetailsToEntity(
        details: MovieDetails,
        rating: Float = 0f,
        isFavorite: Boolean = false,
        watchlistId: Int? = null
    ): MovieEntity {
        // Extraire le réalisateur des crédits
        val director = details.credits?.crew?.firstOrNull { it.job == "Director" }?.name

        // Extraire les 3 premiers acteurs
        val cast = details.credits?.cast?.take(3)?.joinToString(", ") { it.name }

        return MovieEntity(
            id = details.id,
            title = details.title,
            posterPath = details.posterPath,
            releaseDate = details.releaseDate,
            overview = details.overview,
            director = director,
            cast = cast,
            rating = rating,
            isFavorite = isFavorite,
            watchlistId = watchlistId
        )
    }

    /**
     * Effacer les messages
     */
    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}