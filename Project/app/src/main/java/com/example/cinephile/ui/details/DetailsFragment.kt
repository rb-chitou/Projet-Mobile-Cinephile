package com.example.cinephile.ui.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.cinephile.R
import com.example.cinephile.utils.Constants

/**
 * DetailsFragment - Affiche les détails complets d'un film
 * avec étoile favoris en haut à droite
 */
class DetailsFragment : Fragment() {

    private val viewModel: DetailsViewModel by viewModels()

    // Views
    private lateinit var backButton: ImageButton
    private lateinit var favoriteButton: ImageButton
    private lateinit var posterImageView: ImageView
    private lateinit var titleTextView: TextView
    private lateinit var releaseDateTextView: TextView
    private lateinit var runtimeTextView: TextView
    private lateinit var directorTextView: TextView
    private lateinit var overviewTextView: TextView
    private lateinit var castTextView: TextView
    private lateinit var genresTextView: TextView
    private lateinit var tmdbRatingTextView: TextView
    private lateinit var ratingBar: RatingBar
    private lateinit var ratingTextView: TextView
    private lateinit var watchlistButton: Button

    private var movieId: Int = -1
    private var isFavorite: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Récupérer l'ID du film
        movieId = arguments?.getInt("movieId", -1) ?: -1

        if (movieId == -1) {
            Toast.makeText(requireContext(), "Error: No movie ID", Toast.LENGTH_SHORT).show()
            return
        }

        // Initialiser les views
        setupViews(view)

        // Observer le ViewModel
        observeViewModel()

        // Charger les détails
        viewModel.loadMovieDetails(movieId)
    }

    private fun setupViews(view: View) {
        backButton = view.findViewById(R.id.backButton)
        favoriteButton = view.findViewById(R.id.favoriteButton)
        posterImageView = view.findViewById(R.id.posterImageView)
        titleTextView = view.findViewById(R.id.titleTextView)
        releaseDateTextView = view.findViewById(R.id.releaseDateTextView)
        runtimeTextView = view.findViewById(R.id.runtimeTextView)
        directorTextView = view.findViewById(R.id.directorTextView)
        overviewTextView = view.findViewById(R.id.overviewTextView)
        castTextView = view.findViewById(R.id.castTextView)
        genresTextView = view.findViewById(R.id.genresTextView)
        tmdbRatingTextView = view.findViewById(R.id.tmdbRatingTextView)
        ratingBar = view.findViewById(R.id.ratingBar)
        ratingTextView = view.findViewById(R.id.ratingTextView)
        watchlistButton = view.findViewById(R.id.watchlistButton)

        // Bouton retour
        backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        // Bouton Favoris (étoile)
        favoriteButton.setOnClickListener {
            viewModel.toggleFavorite(movieId)
        }

        // RatingBar
        ratingBar.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser) {
                viewModel.updateRating(movieId, rating)
                ratingTextView.text = "Your rating: $rating / 5.0"
            }
        }

        // Bouton Watchlist
        watchlistButton.setOnClickListener {
            showWatchlistDialog()
        }
    }

    private fun observeViewModel() {
        // Observer les détails du film
        viewModel.movieDetails.observe(viewLifecycleOwner) { details ->
            titleTextView.text = details.title
            releaseDateTextView.text = "Release Date: ${details.releaseDate ?: "Unknown"}"

            if (details.runtime != null) {
                runtimeTextView.text = "Runtime: ${details.runtime} min"
                runtimeTextView.visibility = View.VISIBLE
            } else {
                runtimeTextView.visibility = View.GONE
            }

            overviewTextView.text = details.overview ?: "No synopsis available"

            val director = details.credits?.crew?.firstOrNull { it.job == "Director" }
            directorTextView.text = if (director != null) {
                "Directed by ${director.name}"
            } else {
                "Director unknown"
            }

            val cast = details.credits?.cast?.take(3)?.joinToString(", ") { it.name }
            castTextView.text = cast ?: "Cast unknown"

            val genres = details.genres?.joinToString(", ") { it.name }
            genresTextView.text = genres ?: "No genres"

            if (details.voteAverage != null) {
                tmdbRatingTextView.text = "TMDB Rating: %.1f/10".format(details.voteAverage)
            }

            val posterUrl = if (details.posterPath != null) {
                Constants.IMAGE_BASE_URL + details.posterPath
            } else {
                null
            }

            Glide.with(this)
                .load(posterUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(posterImageView)
        }

        // Observer le film local
        viewModel.localMovie.observe(viewLifecycleOwner) { movie ->
            if (movie != null) {
                // Mettre à jour la RatingBar
                if (movie.rating > 0) {
                    ratingBar.rating = movie.rating
                    ratingTextView.text = "Your rating: ${movie.rating} / 5.0"
                }

                // Mettre à jour l'étoile de favoris
                isFavorite = movie.isFavorite
                updateFavoriteStar(isFavorite)

                // Mettre à jour le bouton Watchlist
                watchlistButton.text = if (movie.watchlistId != null) {
                    "Remove from Watchlist"
                } else {
                    "Add to Watchlist"
                }
            } else {
                // Pas encore en BDD → étoile vide
                updateFavoriteStar(false)
            }
        }

        // Observer les erreurs
        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearMessages()
            }
        }

        // Observer les succès
        viewModel.successMessage.observe(viewLifecycleOwner) { success ->
            success?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearMessages()
            }
        }
    }

    private fun showWatchlistDialog() {
        val watchlists = viewModel.watchlists.value
        if (watchlists.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Créez d'abord une watchlist", Toast.LENGTH_SHORT).show()
            return
        }

        val names = watchlists.map { it.name }.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle("Ajouter à une watchlist")
            .setItems(names) { _, index ->
                val selected = watchlists[index]
                viewModel.addToWatchlist(movieId, selected.id, selected.name)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    /**
     * Mettre à jour l'icône de l'étoile
     * @param isFavorite true = étoile pleine, false = étoile vide
     */
    private fun updateFavoriteStar(isFavorite: Boolean) {
        if (isFavorite) {
            // Étoile pleine (jaune)
            favoriteButton.setImageResource(android.R.drawable.star_big_on)
        } else {
            // Étoile vide (contour)
            favoriteButton.setImageResource(android.R.drawable.star_big_off)
        }
    }
}