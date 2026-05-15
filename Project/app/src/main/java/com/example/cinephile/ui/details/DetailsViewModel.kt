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
import com.example.cinephile.data.database.entities.WatchlistEntity
import com.example.cinephile.data.database.entities.WatchlistMovieCrossRef
import com.example.cinephile.utils.Constants
import kotlinx.coroutines.launch

class DetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val movieDao = AppDatabase.getDatabase(application).movieDao()
    private val watchlistDao = AppDatabase.getDatabase(application).watchlistDao()

    private val _movieDetails = MutableLiveData<MovieDetails?>()
    val movieDetails: LiveData<MovieDetails?> = _movieDetails

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _isFavorite = MutableLiveData<Boolean>()
    val isFavorite: LiveData<Boolean> = _isFavorite

    private val _userRating = MutableLiveData<Float>()
    val userRating: LiveData<Float> = _userRating

    private val _allWatchlists = MutableLiveData<List<WatchlistEntity>>()
    val allWatchlists: LiveData<List<WatchlistEntity>> = _allWatchlists

    private val _isInWatchlist = MutableLiveData<Boolean>()
    val isInWatchlist: LiveData<Boolean> = _isInWatchlist

    fun loadMovieDetails(movieId: Int) {
        viewModelScope.launch {
            try {
                val details = RetrofitInstance.api.getMovieDetails(
                    movieId = movieId,
                    apiKey = Constants.API_KEY
                )
                _movieDetails.value = details
                loadLocalMovieData(movieId)
            } catch (e: Exception) {
                _errorMessage.value = "Error loading movie: ${e.message}"
            }
        }
    }

    private suspend fun loadLocalMovieData(movieId: Int) {
        val movie = movieDao.getMovieById(movieId)
        _isFavorite.value = movie?.isFavorite ?: false
        _userRating.value = movie?.userRating ?: 0f
        _isInWatchlist.value = watchlistDao.getWatchlistsContainingMovie(movieId).isNotEmpty()
    }

    fun toggleFavorite(movieId: Int) {
        viewModelScope.launch {
            var movie = movieDao.getMovieById(movieId)
            if (movie == null) {
                movie = convertDetailsToEntity(movieId)
                movieDao.insert(movie)
            }
            val newFavoriteStatus = !movie.isFavorite
            movieDao.updateFavorite(movieId, newFavoriteStatus)
            _isFavorite.value = newFavoriteStatus
        }
    }

    fun updateRating(movieId: Int, rating: Float) {
        viewModelScope.launch {
            var movie = movieDao.getMovieById(movieId)
            if (movie == null) {
                movie = convertDetailsToEntity(movieId)
                movieDao.insert(movie)
            }
            movieDao.updateRating(movieId, rating)
            _userRating.value = rating
        }
    }

    fun loadAllWatchlists() {
        viewModelScope.launch {
            watchlistDao.getAllWatchlists().collect { watchlists ->
                _allWatchlists.value = watchlists
            }
        }
    }

    fun addToWatchlist(movieId: Int, watchlistId: Int) {
        viewModelScope.launch {
            var movie = movieDao.getMovieById(movieId)
            if (movie == null) {
                movie = convertDetailsToEntity(movieId)
                movieDao.insert(movie)
            }
            val crossRef = WatchlistMovieCrossRef(
                watchlistId = watchlistId,
                movieId = movieId
            )
            watchlistDao.addMovieToWatchlist(crossRef)
            _isInWatchlist.value = true
        }
    }

    private fun convertDetailsToEntity(movieId: Int): MovieEntity {
        val details = _movieDetails.value
        return MovieEntity(
            id = movieId,
            title = details?.title ?: "Unknown",
            posterPath = details?.posterPath,
            releaseDate = details?.releaseDate,
            overview = details?.overview,
            voteAverage = details?.voteAverage ?: 0.0,
            runtime = details?.runtime,
            director = details?.credits?.crew?.firstOrNull { it.job == "Director" }?.name,
            cast = details?.credits?.cast?.take(3)?.joinToString(", ") { it.name },
            genres = details?.genres?.joinToString(", ") { it.name }
        )
    }
}
