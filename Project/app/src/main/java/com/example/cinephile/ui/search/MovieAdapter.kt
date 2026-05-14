package com.example.cinephile.ui.search

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cinephile.R
import com.example.cinephile.data.api.models.Movie
import com.example.cinephile.utils.Constants

/**
 * Adapter pour afficher les films dans un RecyclerView en grille
 */
class MovieAdapter(
    private var movies: List<Movie>,
    private val onItemClick: (Movie) -> Unit,
    private val onItemLongClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie_grid, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.bind(movie)
    }

    override fun getItemCount() = movies.size

    /**
     * Mettre à jour la liste de films
     */
    fun submitList(newMovies: List<Movie>) {
        movies = newMovies
        notifyDataSetChanged()
    }

    inner class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val posterImageView: ImageView = itemView.findViewById(R.id.posterImageView)
        private val titleTextView: TextView = itemView.findViewById(R.id.titleTextView)
        private val directorTextView: TextView = itemView.findViewById(R.id.directorTextView)
        private val releaseDateTextView: TextView = itemView.findViewById(R.id.releaseDateTextView)

        fun bind(movie: Movie) {
            // Titre
            titleTextView.text = movie.title

            // Date de sortie
            releaseDateTextView.text = movie.releaseDate ?: "Date inconnue"

            // Réalisateur (pas disponible dans la recherche, on le cache pour l'instant)
            directorTextView.visibility = View.GONE

            // Poster avec Glide
            val posterUrl = if (movie.posterPath != null) {
                Constants.IMAGE_BASE_URL + movie.posterPath
            } else {
                null
            }

            Glide.with(itemView.context)
                .load(posterUrl)
                .placeholder(R.mipmap.ic_launcher) // Image par défaut
                .error(R.mipmap.ic_launcher) // Image en cas d'erreur
                .into(posterImageView)

            // Clic normal → Détails
            itemView.setOnClickListener {
                onItemClick(movie)
            }

            // Long clic → Ajouter à watchlist
            itemView.setOnLongClickListener {
                onItemLongClick(movie)
                true
            }
        }
    }
}