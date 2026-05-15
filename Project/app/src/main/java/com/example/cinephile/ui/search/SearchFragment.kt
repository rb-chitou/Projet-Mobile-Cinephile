package com.example.cinephile.ui.search

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.RotateAnimation
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cinephile.R
import com.example.cinephile.data.api.models.Movie

/**
 * SearchFragment avec tri ET filtre combinés
 */
class SearchFragment : Fragment() {

    private val viewModel: SearchViewModel by viewModels()

    private lateinit var searchEditText: EditText
    private lateinit var advancedFiltersButton: ImageButton
    private lateinit var advancedFiltersLayout: LinearLayout
    private lateinit var sortBySpinner: Spinner
    private lateinit var filterTypeSpinner: Spinner
    private lateinit var filterValueSpinner: Spinner
    private lateinit var applyFiltersButton: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MovieAdapter

    private var isFiltersExpanded = false
    private var currentMovies: List<Movie> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViews(view)
        setupRecyclerView()
        setupFilters()
        observeViewModel()

        viewModel.getPopularMovies()
    }

    private fun setupViews(view: View) {
        searchEditText = view.findViewById(R.id.searchEditText)
        advancedFiltersButton = view.findViewById(R.id.advancedFiltersButton)
        advancedFiltersLayout = view.findViewById(R.id.advancedFiltersLayout)
        sortBySpinner = view.findViewById(R.id.sortBySpinner)
        filterTypeSpinner = view.findViewById(R.id.filterTypeSpinner)
        filterValueSpinner = view.findViewById(R.id.filterValueSpinner)
        applyFiltersButton = view.findViewById(R.id.applyFiltersButton)
        recyclerView = view.findViewById(R.id.moviesRecyclerView)

        // Fermer le clavier quand on clique en dehors de l'EditText
        view.setOnTouchListener { _, _ ->
            hideKeyboard()
            false
        }

        advancedFiltersButton.setOnClickListener {
            toggleAdvancedFilters()
        }

        searchEditText.setOnEditorActionListener { _, _, _ ->
            val query = searchEditText.text.toString()
            if (query.isNotBlank()) {
                viewModel.searchMovies(query)
                recyclerView.smoothScrollToPosition(0)  // Smooth scroll en haut
                hideKeyboard()  // Fermer le clavier après la recherche
            }
            true
        }

        applyFiltersButton.setOnClickListener {
            applyAdvancedFilters()
            hideKeyboard()  // Fermer le clavier après application des filtres
        }
    }

    /**
     * Fermer le clavier et retirer le focus
     */
    private fun hideKeyboard() {
        searchEditText.clearFocus()
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
    }

    private fun setupRecyclerView() {
        adapter = MovieAdapter(
            onItemClick = { movie -> navigateToDetails(movie) },
            onItemLongClick = { movie -> showAddToWatchlistDialog(movie) },
            onLoadMoreClick = { viewModel.loadNextPage() }
        )

        val gridLayoutManager = GridLayoutManager(requireContext(), 2)

        // Le footer (Load More) doit prendre 2 colonnes
        gridLayoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return if (adapter.getItemViewType(position) == 1) {
                    2  // Load More button prend toute la largeur
                } else {
                    1  // Films normaux prennent 1 colonne
                }
            }
        }

        recyclerView.layoutManager = gridLayoutManager
        recyclerView.adapter = adapter

        // Fermer le clavier quand on scroll
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    hideKeyboard()
                }
            }
        })
    }

    /**
     * Afficher le dialog pour sélectionner une watchlist
     */
    private fun showAddToWatchlistDialog(movie: Movie) {
        viewModel.loadAllWatchlists(movie)
    }

    private fun setupFilters() {
        val sortOptions = arrayOf("Popular Movies", "By Title (A-Z)", "By Year (Newest)", "By Rating (Highest)")
        sortBySpinner.adapter = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item,
            sortOptions
        ).apply {
            setDropDownViewResource(R.layout.spinner_dropdown_item)
        }

        val filterTypes = arrayOf("None", "Minimum Rating", "Year", "Genre")
        filterTypeSpinner.adapter = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item,
            filterTypes
        ).apply {
            setDropDownViewResource(R.layout.spinner_dropdown_item)
        }

        filterTypeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateFilterValues(filterTypes[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        updateFilterValues("None")
    }

    private fun updateFilterValues(filterType: String) {
        val values = when (filterType) {
            "Minimum Rating" -> arrayOf("1+ stars", "2+ stars", "3+ stars", "4+ stars", "5 stars")
            "Year" -> (2026 downTo 1990).map { it.toString() }.toTypedArray()
            "Genre" -> arrayOf("Action", "Comedy", "Drama", "Horror", "Romance", "Sci-Fi", "Thriller", "Animation", "Adventure", "Crime")
            else -> arrayOf("No filter")
        }

        filterValueSpinner.adapter = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item,
            values
        ).apply {
            setDropDownViewResource(R.layout.spinner_dropdown_item)
        }

        filterValueSpinner.isEnabled = filterType != "None"
    }

    private fun toggleAdvancedFilters() {
        isFiltersExpanded = !isFiltersExpanded

        val rotate = RotateAnimation(
            if (isFiltersExpanded) 0f else 180f,
            if (isFiltersExpanded) 180f else 0f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 200
            fillAfter = true
        }
        advancedFiltersButton.startAnimation(rotate)

        advancedFiltersLayout.visibility = if (isFiltersExpanded) View.VISIBLE else View.GONE
    }

    /**
     * Appliquer les filtres avancés
     * 1. Récupérer les films selon le filtre
     * 2. Les trier localement selon le tri choisi
     * 3. Scroll automatiquement en haut
     */
    private fun applyAdvancedFilters() {
        val sortBy = sortBySpinner.selectedItem.toString()
        val filterType = filterTypeSpinner.selectedItem.toString()
        val filterValue = filterValueSpinner.selectedItem.toString()

        // ÉTAPE 1 : Récupérer les films selon le FILTRE
        when (filterType) {
            "Minimum Rating" -> {
                val minRating = filterValue.substringBefore("+").trim().toDoubleOrNull() ?: 0.0
                val tmdbRating = minRating * 2.0
                viewModel.searchMoviesByRating(tmdbRating)
            }
            "Year" -> {
                val year = filterValue.toIntOrNull()
                if (year != null) {
                    viewModel.searchMoviesByYear(year)
                }
            }
            "Genre" -> {
                val genreId = getGenreId(filterValue)
                viewModel.searchMoviesByGenre(genreId)
            }
            "None" -> {
                // Pas de filtre : recherche textuelle ou films populaires
                val query = searchEditText.text.toString()
                if (query.isNotBlank()) {
                    viewModel.searchMovies(query)
                } else {
                    viewModel.getPopularMovies()
                }
            }
        }

        // ÉTAPE 2 : Scroll en haut de la liste
        recyclerView.smoothScrollToPosition(0)

        Toast.makeText(requireContext(), "Applying filters...", Toast.LENGTH_SHORT).show()
    }

    private fun getGenreId(genreName: String): Int {
        return when (genreName) {
            "Action" -> 28
            "Comedy" -> 35
            "Drama" -> 18
            "Horror" -> 27
            "Romance" -> 10749
            "Sci-Fi" -> 878
            "Thriller" -> 53
            "Animation" -> 16
            "Adventure" -> 12
            "Crime" -> 80
            else -> 28
        }
    }

    private fun observeViewModel() {
        viewModel.movies.observe(viewLifecycleOwner) { movies ->
            currentMovies = movies

            // Appliquer le TRI localement
            val sortedMovies = applySorting(movies)
            adapter.submitList(sortedMovies)

            if (movies.isEmpty()) {
                Toast.makeText(requireContext(), "No movies found", Toast.LENGTH_SHORT).show()
            } else {
                val sortBy = sortBySpinner.selectedItem.toString()
                Toast.makeText(requireContext(), "Found ${movies.size} movies • Sorted by: $sortBy", Toast.LENGTH_SHORT).show()
            }
        }

        // Observer hasMorePages pour afficher/masquer le footer Load More
        viewModel.hasMorePages.observe(viewLifecycleOwner) { hasMore ->
            adapter.setShowLoadMore(hasMore)
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        // Observer watchlists pour afficher le dialog
        viewModel.allWatchlists.observe(viewLifecycleOwner) { (watchlists, movie) ->
            if (watchlists.isNotEmpty() && movie != null) {
                val dialog = com.example.cinephile.ui.dialogs.AddToWatchlistDialog(watchlists) { selectedWatchlist ->
                    viewModel.addMovieToWatchlist(movie, selectedWatchlist.id)
                }
                dialog.show(parentFragmentManager, "AddToWatchlistDialog")
                viewModel.clearWatchlists() // ← ajouter cette ligne
            } else if (watchlists.isEmpty() && movie != null) { // ← vérifier aussi que movie != null
                Toast.makeText(requireContext(), "No watchlists found. Create one first!", Toast.LENGTH_SHORT).show()
                viewModel.clearWatchlists() // ← et ici aussi
            }
        }

        // Observer watchlist message
        viewModel.watchlistMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearWatchlistMessage()
            }
        }
    }

    /**
     * Trier les films localement selon le tri sélectionné
     */
    private fun applySorting(movies: List<Movie>): List<Movie> {
        val sortBy = sortBySpinner.selectedItem.toString()

        return when (sortBy) {
            "By Title (A-Z)" -> {
                movies.sortedBy { it.title.lowercase() }
            }
            "By Year (Newest)" -> {
                movies.sortedByDescending { it.releaseDate }
            }
            "By Rating (Highest)" -> {
                movies.sortedByDescending { it.voteAverage ?: 0.0 }
            }
            else -> {
                // "Popular Movies" : garde l'ordre de l'API (déjà trié par popularité)
                movies
            }
        }
    }

    private fun navigateToDetails(movie: Movie) {
        try {
            val bundle = Bundle().apply { putInt("movieId", movie.id) }
            findNavController().navigate(R.id.detailsFragment, bundle)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Navigation error", Toast.LENGTH_SHORT).show()
        }
    }
}