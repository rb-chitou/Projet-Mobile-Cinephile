package com.example.cinephile.ui.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.cinephile.data.api.RetrofitInstance
import com.example.cinephile.data.api.models.Movie
import com.example.cinephile.data.database.AppDatabase
import com.example.cinephile.data.database.entities.MovieEntity
import com.example.cinephile.data.database.entities.WatchlistMovieCrossRef
import com.example.cinephile.utils.Constants
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * SearchViewModel avec pagination (Load More)
 */
class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val watchlistDao = AppDatabase.getDatabase(application).watchlistDao()
    private val movieDao = AppDatabase.getDatabase(application).movieDao()

    private val _movies = MutableLiveData<List<Movie>>()
    val movies: LiveData<List<Movie>> = _movies

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _hasMorePages = MutableLiveData<Boolean>()
    val hasMorePages: LiveData<Boolean> = _hasMorePages

    private val _watchlistMessage = MutableLiveData<String?>()
    val watchlistMessage: LiveData<String?> = _watchlistMessage

    // Nouvelle LiveData pour les watchlists + film
    private val _allWatchlists = MutableLiveData<Pair<List<com.example.cinephile.data.database.entities.WatchlistEntity>, Movie?>>()
    val allWatchlists: LiveData<Pair<List<com.example.cinephile.data.database.entities.WatchlistEntity>, Movie?>> = _allWatchlists

    // Film temporaire pour le dialog
    private var pendingMovie: Movie? = null

    // État de la dernière recherche pour Load More
    private var lastSearchType: SearchType = SearchType.POPULAR
    private var lastQuery: String = ""
    private var lastYear: Int = 0
    private var lastGenreId: Int = 0
    private var lastMinRating: Double = 0.0
    private var currentPage: Int = 1
    private var totalPages: Int = 1

    enum class SearchType {
        POPULAR, BY_TITLE, BY_YEAR, BY_GENRE, BY_RATING
    }

    /**
     * Charger toutes les watchlists pour afficher le dialog
     */
    fun loadAllWatchlists(movie: Movie) {
        pendingMovie = movie
        viewModelScope.launch {
            val watchlists = watchlistDao.getAllWatchlists().first()
            _allWatchlists.value = Pair(watchlists, pendingMovie)
        }
    }

    /**
     * ⭐ CORRIGÉ : Ajouter un film avec DÉTAILS COMPLETS (director + cast)
     */
    fun addMovieToWatchlist(movie: Movie, watchlistId: Int) {
        viewModelScope.launch {
            try {
                // 1. Charger les DÉTAILS complets depuis l'API
                val details = RetrofitInstance.api.getMovieDetails(
                    movieId = movie.id,
                    apiKey = Constants.API_KEY
                )

                // 2. Créer MovieEntity avec TOUTES les infos
                var movieEntity = movieDao.getMovieById(movie.id)
                if (movieEntity == null) {
                    // Extraire director et cast depuis les crédits
                    val director = details.credits?.crew?.find { it.job == "Director" }?.name
                    val cast = details.credits?.cast?.take(5)?.joinToString(", ") { it.name }

                    movieEntity = MovieEntity(
                        id = movie.id,
                        title = movie.title,
                        posterPath = movie.posterPath,
                        releaseDate = movie.releaseDate,
                        overview = movie.overview,
                        voteAverage = movie.voteAverage ?: 0.0,
                        runtime = details.runtime,
                        director = director,  // ⭐ AJOUTÉ
                        cast = cast,          // ⭐ AJOUTÉ
                        genres = details.genres?.joinToString(", ") { it.name }
                    )
                    movieDao.insert(movieEntity)
                }

                // 3. Obtenir le nom de la watchlist
                val watchlist = watchlistDao.getWatchlistById(watchlistId)

                // 4. Vérifier si déjà dans la watchlist
                val alreadyInWatchlist = watchlistDao.isMovieInWatchlist(watchlistId, movie.id)

                if (alreadyInWatchlist) {
                    _watchlistMessage.value = "${movie.title} is already in ${watchlist?.name}"
                } else {
                    // 5. Ajouter à la watchlist
                    val crossRef = WatchlistMovieCrossRef(
                        watchlistId = watchlistId,
                        movieId = movie.id
                    )
                    watchlistDao.addMovieToWatchlist(crossRef)
                    _watchlistMessage.value = "Added ${movie.title} to ${watchlist?.name}"
                }
            } catch (e: Exception) {
                _watchlistMessage.value = "Error adding to watchlist: ${e.message}"
            }
        }
    }

    fun clearWatchlistMessage() {
        _watchlistMessage.value = null
    }

    fun clearWatchlists() {
        _allWatchlists.value = Pair(emptyList(), null)
    }

    /**
     * Rechercher par titre
     */
    fun searchMovies(query: String, page: Int = 1) {
        if (query.isBlank()) {
            _errorMessage.value = "Please enter a search query"
            return
        }

        lastSearchType = SearchType.BY_TITLE
        lastQuery = query
        currentPage = page

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.searchMovies(
                    apiKey = Constants.API_KEY,
                    query = query,
                    page = page
                )

                if (page == 1) {
                    _movies.value = response.results
                } else {
                    // Ajouter à la liste existante
                    val currentMovies = _movies.value ?: emptyList()
                    _movies.value = currentMovies + response.results
                }

                totalPages = response.totalPages ?: 1
                _hasMorePages.value = currentPage < totalPages
                _isLoading.value = false

            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Rechercher par année
     */
    fun searchMoviesByYear(year: Int, page: Int = 1) {
        lastSearchType = SearchType.BY_YEAR
        lastYear = year
        currentPage = page

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.searchMoviesByYear(
                    apiKey = Constants.API_KEY,
                    year = year,
                    page = page
                )

                if (page == 1) {
                    _movies.value = response.results
                } else {
                    val currentMovies = _movies.value ?: emptyList()
                    _movies.value = currentMovies + response.results
                }

                totalPages = response.totalPages ?: 1
                _hasMorePages.value = currentPage < totalPages
                _isLoading.value = false

            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Rechercher par genre
     */
    fun searchMoviesByGenre(genreId: Int, page: Int = 1) {
        lastSearchType = SearchType.BY_GENRE
        lastGenreId = genreId
        currentPage = page

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.searchMoviesByGenre(
                    apiKey = Constants.API_KEY,
                    genreId = genreId,
                    page = page
                )

                if (page == 1) {
                    _movies.value = response.results
                } else {
                    val currentMovies = _movies.value ?: emptyList()
                    _movies.value = currentMovies + response.results
                }

                totalPages = response.totalPages ?: 1
                _hasMorePages.value = currentPage < totalPages
                _isLoading.value = false

            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Rechercher par note minimale
     */
    fun searchMoviesByRating(minRating: Double, page: Int = 1) {
        lastSearchType = SearchType.BY_RATING
        lastMinRating = minRating
        currentPage = page

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.searchMoviesByRating(
                    apiKey = Constants.API_KEY,
                    minRating = minRating,
                    page = page
                )

                if (page == 1) {
                    _movies.value = response.results
                } else {
                    val currentMovies = _movies.value ?: emptyList()
                    _movies.value = currentMovies + response.results
                }

                totalPages = response.totalPages ?: 1
                _hasMorePages.value = currentPage < totalPages
                _isLoading.value = false

            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Films populaires
     */
    fun getPopularMovies(page: Int = 1) {
        lastSearchType = SearchType.POPULAR
        currentPage = page

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getPopularMovies(
                    apiKey = Constants.API_KEY,
                    page = page
                )

                if (page == 1) {
                    _movies.value = response.results
                } else {
                    val currentMovies = _movies.value ?: emptyList()
                    _movies.value = currentMovies + response.results
                }

                totalPages = response.totalPages ?: 1
                _hasMorePages.value = currentPage < totalPages
                _isLoading.value = false

            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Charger la page suivante (Load More)
     */
    fun loadNextPage() {
        val nextPage = currentPage + 1

        when (lastSearchType) {
            SearchType.POPULAR -> getPopularMovies(nextPage)
            SearchType.BY_TITLE -> searchMovies(lastQuery, nextPage)
            SearchType.BY_YEAR -> searchMoviesByYear(lastYear, nextPage)
            SearchType.BY_GENRE -> searchMoviesByGenre(lastGenreId, nextPage)
            SearchType.BY_RATING -> searchMoviesByRating(lastMinRating, nextPage)
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}