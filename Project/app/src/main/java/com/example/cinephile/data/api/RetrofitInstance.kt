package com.example.cinephile.data.api

import com.example.cinephile.utils.Constants
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Instance Retrofit pour l'API TMDB
 * Singleton pattern
 */
object RetrofitInstance {

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: TmdbApi by lazy {
        retrofit.create(TmdbApi::class.java)
    }
}