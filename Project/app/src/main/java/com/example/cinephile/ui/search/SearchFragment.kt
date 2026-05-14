package com.example.cinephile.ui.search

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.cinephile.data.database.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * SearchFragment - Écran de recherche de films
 * Pour l'instant : affiche les films pré-enregistrés dans la BDD
 */
class SearchFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val textView = TextView(requireContext())
        textView.text = "🔍 Search Fragment\n\nChargement des films..."
        textView.textSize = 16f
        textView.setPadding(32, 32, 32, 32)

        // Afficher les films de la BDD
        loadMoviesFromDatabase(textView)

        return textView
    }

    private fun loadMoviesFromDatabase(textView: TextView) {
        lifecycleScope.launch {
            try {
                val database = AppDatabase.getDatabase(requireContext())
                val movieDao = database.movieDao()

                // Récupérer TOUS les films (pas seulement les notés)
                val movies = movieDao.getAllMovies().first()

                // Construire le texte à afficher
                val movieList = StringBuilder()
                movieList.append("🎬 Films dans la base de données\n\n")
                movieList.append("Total : ${movies.size} films\n\n")

                movies.forEachIndexed { index, movie ->
                    movieList.append("${index + 1}. ${movie.title}\n")
                    movieList.append("   📅 ${movie.releaseDate}\n")
                    movieList.append("   🎬 ${movie.director}\n\n")
                }

                // Mettre à jour le TextView
                textView.text = movieList.toString()

                // Log pour vérifier
                Log.d("SearchFragment", "✅ ${movies.size} films chargés depuis la BDD")

            } catch (e: Exception) {
                textView.text = "❌ Erreur : ${e.message}\n\n${e.stackTraceToString()}"
                Log.e("SearchFragment", "Erreur chargement BDD", e)
            }
        }
    }
}