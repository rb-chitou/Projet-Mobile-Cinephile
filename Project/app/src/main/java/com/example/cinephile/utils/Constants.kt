package com.example.cinephile.utils

/**
 * Constants - Configuration de l'application
 *
 * IMPORTANT : Obtenir une clé API TMDB gratuite sur https://www.themoviedb.org/signup
 */
object Constants {

    // API TMDB
    const val BASE_URL = "https://api.themoviedb.org/3/"
    const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"


    // Pour obtenir une clé : https://www.themoviedb.org/settings/api
    const val API_KEY = "4c6eebf8d8dfbff5ab54f0dc1be9a1ce"

    // Filtres de recherche
    object SearchFilters {
        const val BY_TITLE = "title"
        const val BY_YEAR = "year"
        const val BY_DIRECTOR = "director"
        const val BY_GENRE = "genre"
        const val BY_ACTOR = "actor"
    }
}