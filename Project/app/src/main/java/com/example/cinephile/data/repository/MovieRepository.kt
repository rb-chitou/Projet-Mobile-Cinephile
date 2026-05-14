package com.example.cinephile.data.repository

import android.content.Context
import com.example.cinephile.data.api.RetrofitInstance
import com.example.cinephile.data.api.models.Movie
import com.example.cinephile.data.api.models.MovieDetails
import com.example.cinephile.data.database.AppDatabase
import com.example.cinephile.data.database.entities.MovieEntity
import com.example.cinephile.utils.Constants
import kotlinx.coroutines.flow.Flow

/**
 * MovieRepository - Gère toutes les opérations sur les films
 *
 * Architecture :
 * - API TMDB (données fraîches)
 * - Room Database (cache local)
 *
 * Responsabilités :
 * - Recherche de films (API)
 * - Gestion du cache local
 * - Opérations favoris/watchlist
 * - Conversion API ↔ Database
 */
class MovieRepository(context: Context) {

    // API TMDB
    private val api = RetrofitInstance.api

    // Database Room
    private val database = AppDatabase.getDatabase(context)
    private val movieDao = database.movieDao()
    private val watchlistDao = database.watchlistDao()

    // ============================================
    // API - Recherche de films
    // ============================================

    /**
     * Rechercher des films par titre
     */
    suspend fun searchMovies(query: String): List<Movie> {
        return try {
            val response = api.searchMovies(
                apiKey = Constants.API_KEY,
                query = query
            )
            response.results
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Rechercher des films par année
     */
    suspend fun searchMoviesByYear(year: Int): List<Movie> {
        return try {
            val response = api.searchMoviesByYear(
                apiKey = Constants.API_KEY,
                year = year
            )
            response.results
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Obtenir les films populaires
     */
    suspend fun getPopularMovies(): List<Movie> {
        return try {
            val response = api.getPopularMovies(Constants.API_KEY)
            response.results
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Obtenir les détails complets d'un film
     */
    suspend fun getMovieDetails(movieId: Int): MovieDetails? {
        return try {
            api.getMovieDetails(
                movieId = movieId,
                apiKey = Constants.API_KEY
            )
        } catch (e: Exception) {
            null
        }
    }

    // ============================================
    // Database - Cache local
    // ============================================

    /**
     * Observer tous les films de la BDD locale
     */
    val allMovies: Flow<List<MovieEntity>> = movieDao.getAllMovies()

    /**
     * Observer les films favoris
     */
    val favoriteMovies: Flow<List<MovieEntity>> = movieDao.getFavoriteMovies()

    /**
     * Observer les films d'une watchlist
     */
    fun getMoviesInWatchlist(watchlistId: Int): Flow<List<MovieEntity>> {
        return movieDao.getMoviesInWatchlist(watchlistId)
    }

    /**
     * Obtenir un film depuis la BDD locale
     */
    suspend fun getMovieFromDatabase(movieId: Int): MovieEntity? {
        return movieDao.getMovieById(movieId)
    }

    // ============================================
    // Conversions API → Database
    // ============================================

    /**
     * Convertir Movie (API) → MovieEntity (Database)
     */
    private fun convertToEntity(movie: Movie, watchlistId: Int? = null): MovieEntity {
        return MovieEntity(
            id = movie.id,
            title = movie.title,
            posterPath = movie.posterPath,
            releaseDate = movie.releaseDate,
            overview = movie.overview,
            director = null, // Pas disponible dans Movie (seulement dans MovieDetails)
            cast = null,
            rating = 0f,
            isFavorite = false,
            watchlistId = watchlistId
        )
    }

    /**
     * Convertir MovieDetails (API) → MovieEntity (Database)
     */
    private fun convertDetailsToEntity(details: MovieDetails, watchlistId: Int? = null): MovieEntity {
        // Extraire le réalisateur depuis les crédits
        val director = details.credits?.crew?.find { it.job == "Director" }?.name

        // Extraire les 5 premiers acteurs
        val cast = details.credits?.cast?.take(5)?.joinToString(", ") { it.name }

        return MovieEntity(
            id = details.id,
            title = details.title,
            posterPath = details.posterPath,
            releaseDate = details.releaseDate,
            overview = details.overview,
            director = director,
            cast = cast,
            rating = 0f,
            isFavorite = false,
            watchlistId = watchlistId
        )
    }

    // ============================================
    // Actions - Favoris, Watchlist, Rating
    // ============================================

    /**
     * Ajouter un film à la watchlist actuelle
     */
    suspend fun addMovieToCurrentWatchlist(movie: Movie) {
        // 1. Récupérer la watchlist actuelle
        val currentWatchlist = watchlistDao.getCurrentWatchlist()

        // 2. Convertir et insérer
        val movieEntity = convertToEntity(movie, currentWatchlist?.id)
        movieDao.insert(movieEntity)
    }

    /**
     * Ajouter les détails d'un film à la watchlist
     */
    suspend fun addMovieDetailsToWatchlist(details: MovieDetails, watchlistId: Int) {
        val movieEntity = convertDetailsToEntity(details, watchlistId)
        movieDao.insert(movieEntity)
    }

    /**
     * Retirer un film d'une watchlist
     */
    suspend fun removeMovieFromWatchlist(movieId: Int) {
        val movie = movieDao.getMovieById(movieId)
        if (movie != null) {
            val updatedMovie = movie.copy(watchlistId = null)
            movieDao.update(updatedMovie)
        }
    }

    /**
     * Marquer/Démarquer un film comme favori
     */
    suspend fun toggleFavorite(movieId: Int) {
        val movie = movieDao.getMovieById(movieId)
        if (movie != null) {
            movieDao.updateFavoriteStatus(movieId, !movie.isFavorite)
        }
    }

    /**
     * Noter un film (0.5 - 5.0)
     */
    suspend fun rateMovie(movieId: Int, rating: Float) {
        movieDao.updateRating(movieId, rating)
    }

    /**
     * Sauvegarder un film dans la BDD (cache)
     */
    suspend fun saveMovie(movie: Movie) {
        val movieEntity = convertToEntity(movie)
        movieDao.insert(movieEntity)
    }

    /**
     * Sauvegarder les détails d'un film dans la BDD
     */
    suspend fun saveMovieDetails(details: MovieDetails) {
        val movieEntity = convertDetailsToEntity(details)
        movieDao.insert(movieEntity)
    }
}