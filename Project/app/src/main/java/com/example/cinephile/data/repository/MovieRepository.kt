package com.example.cinephile.data.repository

import android.content.Context
import com.example.cinephile.data.api.RetrofitInstance
import com.example.cinephile.data.api.models.Movie
import com.example.cinephile.data.api.models.MovieDetails
import com.example.cinephile.data.database.AppDatabase
import com.example.cinephile.data.database.entities.MovieEntity
import com.example.cinephile.data.database.entities.WatchlistMovieCrossRef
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
     * Observer les films d'une watchlist (nouveau système avec CrossRef)
     */
    fun getMoviesInWatchlist(watchlistId: Int): Flow<List<MovieEntity>> {
        return watchlistDao.getMoviesInWatchlist(watchlistId)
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
    private fun convertToEntity(movie: Movie): MovieEntity {
        return MovieEntity(
            id = movie.id,
            title = movie.title,
            posterPath = movie.posterPath,
            releaseDate = movie.releaseDate,
            overview = movie.overview,
            voteAverage = movie.voteAverage ?: 0.0
        )
    }

    /**
     * Convertir MovieDetails (API) → MovieEntity (Database)
     */
    private fun convertDetailsToEntity(details: MovieDetails): MovieEntity {
        // Extraire le réalisateur depuis les crédits
        val director = details.credits?.crew?.find { it.job == "Director" }?.name

        // Extraire les 5 premiers acteurs
        val cast = details.credits?.cast?.take(5)?.joinToString(", ") { it.name }

        // Extraire les genres
        val genres = details.genres?.joinToString(", ") { it.name }

        return MovieEntity(
            id = details.id,
            title = details.title,
            posterPath = details.posterPath,
            releaseDate = details.releaseDate,
            overview = details.overview,
            voteAverage = details.voteAverage ?: 0.0,
            runtime = details.runtime,
            director = director,
            cast = cast,
            genres = genres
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
            ?: return  // Pas de watchlist actuelle

        // 2. Créer/mettre à jour le film dans la BDD
        var movieEntity = movieDao.getMovieById(movie.id)
        if (movieEntity == null) {
            movieEntity = convertToEntity(movie)
            movieDao.insert(movieEntity)
        }

        // 3. Créer la liaison watchlist-movie
        val crossRef = WatchlistMovieCrossRef(
            watchlistId = currentWatchlist.id,
            movieId = movie.id
        )
        watchlistDao.addMovieToWatchlist(crossRef)
    }

    /**
     * Ajouter un film à une watchlist spécifique
     */
    suspend fun addMovieToWatchlist(movieId: Int, watchlistId: Int) {
        // 1. Vérifier si le film existe
        var movieEntity = movieDao.getMovieById(movieId)
        if (movieEntity == null) {
            // Charger depuis l'API si pas en BDD
            val details = getMovieDetails(movieId)
            if (details != null) {
                movieEntity = convertDetailsToEntity(details)
                movieDao.insert(movieEntity)
            } else {
                return  // Film introuvable
            }
        }

        // 2. Créer la liaison
        val crossRef = WatchlistMovieCrossRef(
            watchlistId = watchlistId,
            movieId = movieId
        )
        watchlistDao.addMovieToWatchlist(crossRef)
    }

    /**
     * Retirer un film d'une watchlist
     */
    suspend fun removeMovieFromWatchlist(movieId: Int, watchlistId: Int) {
        watchlistDao.removeMovieFromWatchlistById(watchlistId, movieId)
    }

    /**
     * Marquer/Démarquer un film comme favori
     */
    suspend fun toggleFavorite(movieId: Int) {
        val movie = movieDao.getMovieById(movieId)
        if (movie != null) {
            movieDao.updateFavorite(movieId, !movie.isFavorite)
        }
    }

    /**
     * Noter un film (0.5 - 5.0)
     */
    suspend fun rateMovie(movieId: Int, rating: Float) {
        // Créer le film s'il n'existe pas
        var movie = movieDao.getMovieById(movieId)
        if (movie == null) {
            val details = getMovieDetails(movieId)
            if (details != null) {
                movie = convertDetailsToEntity(details)
                movieDao.insert(movie)
            }
        }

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