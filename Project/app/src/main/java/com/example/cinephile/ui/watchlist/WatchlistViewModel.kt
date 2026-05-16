package com.example.cinephile.ui.watchlist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.cinephile.data.database.AppDatabase
import com.example.cinephile.data.database.entities.WatchlistEntity
import kotlinx.coroutines.launch

class WatchlistViewModel(application: Application) : AndroidViewModel(application) {

    private val watchlistDao = AppDatabase.getDatabase(application).watchlistDao()

    val watchlists = watchlistDao.getAllWatchlists().asLiveData()

    fun addWatchlist(name: String) {
        viewModelScope.launch {
            watchlistDao.insert(WatchlistEntity(name = name))
        }
    }

    fun deleteWatchlist(watchlist: WatchlistEntity) {
        viewModelScope.launch {
            watchlistDao.delete(watchlist)
        }
    }

    fun setCurrentWatchlist(watchlistId: Int) {
        viewModelScope.launch {
            watchlistDao.setCurrentWatchlist(watchlistId)
        }
    }

    fun renameWatchlist(watchlist: WatchlistEntity, newName: String) {
        viewModelScope.launch {
            watchlistDao.update(watchlist.copy(name = newName))
        }
    }
}
