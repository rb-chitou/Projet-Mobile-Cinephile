package com.example.cinephile.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cinephile.R
import com.example.cinephile.data.api.models.Movie

/**
 * SearchFragment - Recherche de films via l'API TMDB
 *
 * Fonctionnalités :
 * - Recherche par titre
 * - Filtres (titre, année)
 * - Affichage en grille (2 colonnes)
 * - Clic → Navigation vers Details
 * - Long clic → Ajout à watchlist
 */
class SearchFragment : Fragment() {

    private val viewModel: SearchViewModel by viewModels()

    // Views
    private lateinit var searchEditText: EditText
    private lateinit var filterSpinner: Spinner
    private lateinit var searchButton: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialiser les views
        setupViews(view)

        // Setup RecyclerView
        setupRecyclerView()

        // Setup filtres
        setupFilters()

        // Observers
        observeViewModel()

        // Charger les films populaires au démarrage
        viewModel.getPopularMovies()
    }

    private fun setupViews(view: View) {
        searchEditText = view.findViewById(R.id.searchEditText)
        filterSpinner = view.findViewById(R.id.filterSpinner)
        searchButton = view.findViewById(R.id.searchButton)
        recyclerView = view.findViewById(R.id.moviesRecyclerView)

        // Bouton recherche
        searchButton.setOnClickListener {
            val query = searchEditText.text.toString()
            val filterType = filterSpinner.selectedItem.toString()

            when (filterType) {
                "By Title" -> viewModel.searchMovies(query)
                "By Year" -> {
                    val year = query.toIntOrNull()
                    if (year != null) {
                        viewModel.searchMoviesByYear(year)
                    } else {
                        Toast.makeText(requireContext(), "Please enter a valid year", Toast.LENGTH_SHORT).show()
                    }
                }
                else -> viewModel.searchMovies(query)
            }
        }
    }

    private fun setupRecyclerView() {
        // Adapter avec callbacks pour clic et long-clic
        adapter = MovieAdapter(
            movies = emptyList(),
            onItemClick = { movie ->
                // Navigation vers DetailsFragment
                navigateToDetails(movie)
            },
            onItemLongClick = { movie ->
                // Ajouter à la watchlist actuelle
                addToWatchlist(movie)
            }
        )

        // GridLayoutManager avec 2 colonnes
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        recyclerView.adapter = adapter
    }

    private fun setupFilters() {
        // Options de filtres
        val filters = arrayOf("By Title", "By Year")

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            filters
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        filterSpinner.adapter = spinnerAdapter
    }

    private fun observeViewModel() {
        // Observer la liste de films
        viewModel.movies.observe(viewLifecycleOwner) { movies ->
            adapter.submitList(movies)

            // Message si aucun résultat
            if (movies.isEmpty()) {
                Toast.makeText(requireContext(), "No movies found", Toast.LENGTH_SHORT).show()
            }
        }

        // Observer les erreurs
        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        // Observer l'état de chargement (optionnel : ajouter ProgressBar)
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            // Tu peux afficher/masquer une ProgressBar ici
            // progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    /**
     * Navigation vers DetailsFragment avec l'ID du film
     */
    private fun navigateToDetails(movie: Movie) {
        try {
            // Bundle pour passer l'ID du film
            val bundle = Bundle().apply {
                putInt("movieId", movie.id)
            }
            findNavController().navigate(R.id.detailsFragment, bundle)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Navigation error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Ajouter un film à la watchlist actuelle
     */
    private fun addToWatchlist(movie: Movie) {
        // Pour l'instant, juste un Toast de confirmation
        Toast.makeText(
            requireContext(),
            "Long press: ${movie.title}\n(Will add to watchlist)",
            Toast.LENGTH_SHORT
        ).show()

    }
}