package com.example.cinephile.ui.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.cinephile.R
import com.example.cinephile.ui.dialogs.AddToWatchlistDialog
import com.example.cinephile.utils.Constants

class DetailsFragment : Fragment() {

    private val viewModel: DetailsViewModel by viewModels()
    private var movieId: Int = -1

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
    private lateinit var favoriteButton: ImageButton
    private lateinit var backButton: ImageButton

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
        movieId = arguments?.getInt("movieId") ?: -1

        setupViews(view)
        observeViewModel()

        if (movieId != -1) {
            viewModel.loadMovieDetails(movieId)
        }
    }

    private fun setupViews(view: View) {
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
        favoriteButton = view.findViewById(R.id.favoriteButton)
        backButton = view.findViewById(R.id.backButton)

        // Bouton retour
        backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        // Bouton favoris
        favoriteButton.setOnClickListener {
            viewModel.toggleFavorite(movieId)
        }

        // RatingBar
        ratingBar.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser) {
                viewModel.updateRating(movieId, rating)
                updateRatingText(rating)
            }
        }

        // Bouton Watchlist - Afficher dialog de sélection
        watchlistButton.setOnClickListener {
            viewModel.loadAllWatchlists()
        }
    }

    private fun observeViewModel() {
        // Observer les détails du film
        viewModel.movieDetails.observe(viewLifecycleOwner) { details ->
            details?.let {
                displayMovieDetails(it)
            }
        }

        // Observer les erreurs
        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
            }
        }

        // Observer l'état favori
        viewModel.isFavorite.observe(viewLifecycleOwner) { isFavorite ->
            updateFavoriteStar(isFavorite)
        }

        // Observer la note
        viewModel.userRating.observe(viewLifecycleOwner) { rating ->
            ratingBar.rating = rating
            updateRatingText(rating)
        }

        // Observer les watchlists pour afficher le dialog
        viewModel.allWatchlists.observe(viewLifecycleOwner) { watchlists ->
            if (watchlists.isNotEmpty()) {
                showWatchlistDialog(watchlists)
            } else {
                Toast.makeText(
                    requireContext(),
                    "No watchlists found. Create one first!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /**
     * Afficher le dialog de sélection de watchlist
     */
    private fun showWatchlistDialog(watchlists: List<com.example.cinephile.data.database.entities.WatchlistEntity>) {
        val dialog = AddToWatchlistDialog(watchlists) { selectedWatchlist ->
            viewModel.addToWatchlist(movieId, selectedWatchlist.id)
            Toast.makeText(
                requireContext(),
                "Added to ${selectedWatchlist.name}",
                Toast.LENGTH_SHORT
            ).show()
        }
        dialog.show(parentFragmentManager, "AddToWatchlistDialog")
    }

    private fun displayMovieDetails(details: com.example.cinephile.data.api.models.MovieDetails) {
        titleTextView.text = details.title
        releaseDateTextView.text = "Release Date: ${details.releaseDate ?: "Unknown"}"
        runtimeTextView.text = "Runtime: ${details.runtime ?: 0} min"
        overviewTextView.text = details.overview ?: "No synopsis available"

        // Genres
        val genres = details.genres?.joinToString(", ") { it.name } ?: "Unknown"
        genresTextView.text = "Genres: $genres"

        // TMDB Rating
        val rating = details.voteAverage ?: 0.0
        tmdbRatingTextView.text = "TMDB Rating: %.1f/10".format(rating)

        // Director
        val director = details.credits?.crew?.firstOrNull { it.job == "Director" }
        directorTextView.text = if (director != null) {
            "Directed by ${director.name}"
        } else {
            "Director unknown"
        }

        // Cast (top 3)
        val cast = details.credits?.cast?.take(3)?.joinToString(", ") { it.name } ?: "Unknown"
        castTextView.text = "Cast: $cast"

        // Poster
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

    private fun updateFavoriteStar(isFavorite: Boolean) {
        favoriteButton.setImageResource(
            if (isFavorite) android.R.drawable.star_big_on
            else android.R.drawable.star_big_off
        )
    }

    private fun updateRatingText(rating: Float) {
        ratingTextView.text = if (rating > 0) {
            "Your rating: %.1f/5".format(rating)
        } else {
            "Not rated yet"
        }
    }
}