package com.example.cinephile.data.database.dao

import androidx.room.*
import com.example.cinephile.data.database.entities.MovieEntity
import kotlinx.coroutines.flow.Flow

/**
 * MovieDao - Opérations sur les films
 */
@Dao
interface MovieDao {

    @Query("SELECT * FROM movies ORDER BY addedAt DESC")
    fun getAllMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE watchlistId = :watchlistId ORDER BY addedAt DESC")
    fun getMoviesInWatchlist(watchlistId: Int): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE isFavorite = 1 ORDER BY addedAt DESC")
    fun getFavoriteMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE rating > 0 ORDER BY rating DESC")
    fun getRatedMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE id = :movieId")
    suspend fun getMovieById(movieId: Int): MovieEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movie: MovieEntity)

    @Update
    suspend fun update(movie: MovieEntity)

    @Delete
    suspend fun delete(movie: MovieEntity)

    @Query("DELETE FROM movies WHERE watchlistId = :watchlistId")
    suspend fun deleteMoviesInWatchlist(watchlistId: Int)

    @Query("UPDATE movies SET isFavorite = :isFavorite WHERE id = :movieId")
    suspend fun updateFavoriteStatus(movieId: Int, isFavorite: Boolean)

    @Query("UPDATE movies SET rating = :rating WHERE id = :movieId")
    suspend fun updateRating(movieId: Int, rating: Float)
}