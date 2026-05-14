package com.example.cinephile.data.database.dao

import androidx.room.*
import com.example.cinephile.data.database.entities.WatchlistEntity
import kotlinx.coroutines.flow.Flow

/**
 * WatchlistDao - Opérations sur les watchlists
 */
@Dao
interface WatchlistDao {

    @Query("SELECT * FROM watchlists ORDER BY createdAt DESC")
    fun getAllWatchlists(): Flow<List<WatchlistEntity>>

    @Query("SELECT * FROM watchlists WHERE id = :watchlistId")
    suspend fun getWatchlistById(watchlistId: Int): WatchlistEntity?

    @Query("SELECT * FROM watchlists WHERE isCurrent = 1 LIMIT 1")
    suspend fun getCurrentWatchlist(): WatchlistEntity?

    @Insert
    suspend fun insert(watchlist: WatchlistEntity): Long

    @Update
    suspend fun update(watchlist: WatchlistEntity)

    @Delete
    suspend fun delete(watchlist: WatchlistEntity)

    @Query("UPDATE watchlists SET isCurrent = 0")
    suspend fun clearCurrentWatchlist()

    @Query("UPDATE watchlists SET isCurrent = 1 WHERE id = :watchlistId")
    suspend fun setCurrentWatchlist(watchlistId: Int)
}