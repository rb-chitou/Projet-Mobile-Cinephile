package com.example.cinephile.ui.watchlistdetails

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.cinephile.data.database.AppDatabase
import com.example.cinephile.data.database.entities.MovieEntity
import kotlinx.coroutines.launch

/**
 * WatchlistDetailsViewModel - Version SIMPLIFIÉE avec LiveData
 */
class WatchlistDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val watchlistDao = AppDatabase.getDatabase(application).watchlistDao()

    /**
     * Obtenir les films d'une watchlist (retourne LiveData - plus simple)
     */
    fun getMoviesInWatchlist(watchlistId: Int): LiveData<List<MovieEntity>> {
        return watchlistDao.getMoviesInWatchlist(watchlistId).asLiveData()
    }

    /**
     * Retirer un film d'une watchlist
     */
    fun removeMovie(watchlistId: Int, movieId: Int) {
        viewModelScope.launch {
            watchlistDao.removeMovieFromWatchlistById(watchlistId, movieId)
        }
    }
}