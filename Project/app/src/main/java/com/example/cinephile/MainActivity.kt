package com.example.cinephile

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.cinephile.data.database.AppDatabase
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // TEST : Vérifier que les films sont bien dans la BDD
        lifecycleScope.launch {
            val database = AppDatabase.getDatabase(this@MainActivity)
            val movies = database.movieDao().getRatedMovies().first()
            Log.d("Cinephile", "✅ Nombre de films dans la BDD : ${movies.size}")

            // Afficher les 5 premiers films
            movies.take(5).forEach { movie ->
                Log.d("Cinephile", "📽️ ${movie.title} (${movie.releaseDate})")
            }
        }

        // Setup Navigation
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setupWithNavController(navController)
    }
}