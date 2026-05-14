package com.example.cinephile.ui.watchlistdetails

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.cinephile.data.database.AppDatabase
import com.example.cinephile.data.database.entities.MovieEntity
import kotlinx.coroutines.launch

class WatchlistDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val movieDao = AppDatabase.getDatabase(application).movieDao()

    fun getMoviesInWatchlist(watchlistId: Int) =
        movieDao.getMoviesInWatchlist(watchlistId).asLiveData()

    fun removeMovie(movie: MovieEntity) {
        viewModelScope.launch {
            movieDao.delete(movie)
        }
    }
}
