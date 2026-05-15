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

    @Query("SELECT * FROM movies WHERE isFavorite = 1 ORDER BY addedAt DESC")
    fun getFavoriteMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE userRating > 0 ORDER BY userRating DESC")
    fun getRatedMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE id = :movieId")
    suspend fun getMovieById(movieId: Int): MovieEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movie: MovieEntity)

    @Update
    suspend fun update(movie: MovieEntity)

    @Delete
    suspend fun delete(movie: MovieEntity)

    @Query("UPDATE movies SET isFavorite = :isFavorite WHERE id = :movieId")
    suspend fun updateFavorite(movieId: Int, isFavorite: Boolean)

    @Query("UPDATE movies SET userRating = :rating WHERE id = :movieId")
    suspend fun updateRating(movieId: Int, rating: Float)
}