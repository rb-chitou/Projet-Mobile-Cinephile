package com.example.cinephile.data.database.dao

import androidx.room.*
import com.example.cinephile.data.database.entities.MovieEntity
import com.example.cinephile.data.database.entities.WatchlistEntity
import com.example.cinephile.data.database.entities.WatchlistMovieCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {

    // ========== WATCHLIST CRUD ==========

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(watchlist: WatchlistEntity): Long

    @Update
    suspend fun update(watchlist: WatchlistEntity)

    @Delete
    suspend fun delete(watchlist: WatchlistEntity)

    @Query("SELECT * FROM watchlists ORDER BY createdAt DESC")
    fun getAllWatchlists(): Flow<List<WatchlistEntity>>

    @Query("SELECT * FROM watchlists WHERE id = :watchlistId")
    suspend fun getWatchlistById(watchlistId: Int): WatchlistEntity?

    // ========== CURRENT WATCHLIST ==========

    @Query("SELECT * FROM watchlists WHERE isCurrent = 1 LIMIT 1")
    suspend fun getCurrentWatchlist(): WatchlistEntity?

    @Query("UPDATE watchlists SET isCurrent = 0")
    suspend fun clearCurrentWatchlist()

    @Transaction
    suspend fun setCurrentWatchlist(watchlistId: Int) {
        clearCurrentWatchlist()
        updateCurrentStatus(watchlistId, true)
    }

    @Query("UPDATE watchlists SET isCurrent = :isCurrent WHERE id = :watchlistId")
    suspend fun updateCurrentStatus(watchlistId: Int, isCurrent: Boolean)

    // ========== MOVIE-WATCHLIST RELATIONSHIP ==========

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addMovieToWatchlist(crossRef: WatchlistMovieCrossRef)

    @Delete
    suspend fun removeMovieFromWatchlist(crossRef: WatchlistMovieCrossRef)

    @Query("DELETE FROM watchlist_movie_cross_ref WHERE watchlistId = :watchlistId AND movieId = :movieId")
    suspend fun removeMovieFromWatchlistById(watchlistId: Int, movieId: Int)

    // ========== QUERY MOVIES IN WATCHLIST ==========

    @Query("""
        SELECT m.* FROM movies m
        INNER JOIN watchlist_movie_cross_ref w ON m.id = w.movieId
        WHERE w.watchlistId = :watchlistId
        ORDER BY w.addedAt DESC
    """)
    fun getMoviesInWatchlist(watchlistId: Int): Flow<List<MovieEntity>>

    @Query("""
        SELECT * FROM watchlists w
        WHERE EXISTS (
            SELECT 1 FROM watchlist_movie_cross_ref
            WHERE watchlistId = w.id AND movieId = :movieId
        )
    """)
    suspend fun getWatchlistsContainingMovie(movieId: Int): List<WatchlistEntity>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM watchlist_movie_cross_ref 
            WHERE watchlistId = :watchlistId AND movieId = :movieId
        )
    """)
    suspend fun isMovieInWatchlist(watchlistId: Int, movieId: Int): Boolean

    @Query("SELECT COUNT(*) FROM watchlist_movie_cross_ref WHERE watchlistId = :watchlistId")
    suspend fun getMovieCount(watchlistId: Int): Int
}