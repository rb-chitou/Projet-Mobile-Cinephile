package com.example.cinephile.ui.search

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cinephile.R
import com.example.cinephile.data.api.models.Movie
import com.example.cinephile.utils.Constants

/**
 * MovieAdapter avec support du footer Load More
 */
class MovieAdapter(
    private val onItemClick: (Movie) -> Unit,
    private val onItemLongClick: (Movie) -> Unit,
    private val onLoadMoreClick: () -> Unit
) : ListAdapter<Movie, RecyclerView.ViewHolder>(MovieDiffCallback()) {

    private var showLoadMore = false

    companion object {
        private const val VIEW_TYPE_MOVIE = 0
        private const val VIEW_TYPE_LOAD_MORE = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (showLoadMore && position == itemCount - 1) {
            VIEW_TYPE_LOAD_MORE
        } else {
            VIEW_TYPE_MOVIE
        }
    }

    override fun getItemCount(): Int {
        val movieCount = super.getItemCount()
        return if (showLoadMore) movieCount + 1 else movieCount
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_LOAD_MORE -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_load_more, parent, false)
                LoadMoreViewHolder(view, onLoadMoreClick)
            }
            else -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_movie_grid, parent, false)
                MovieViewHolder(view, onItemClick, onItemLongClick)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is MovieViewHolder -> {
                val movie = getItem(position)
                holder.bind(movie)
            }
            is LoadMoreViewHolder -> {
                // Le bouton Load More, rien à bind
            }
        }
    }

    /**
     * Afficher/masquer le bouton Load More
     */
    fun setShowLoadMore(show: Boolean) {
        if (showLoadMore != show) {
            showLoadMore = show
            if (show) {
                notifyItemInserted(itemCount)
            } else {
                notifyItemRemoved(itemCount)
            }
        }
    }

    // ViewHolder pour les films
    class MovieViewHolder(
        itemView: View,
        private val onItemClick: (Movie) -> Unit,
        private val onItemLongClick: (Movie) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val posterImageView: ImageView = itemView.findViewById(R.id.posterImageView)
        private val titleTextView: TextView = itemView.findViewById(R.id.titleTextView)
        private val releaseDateTextView: TextView = itemView.findViewById(R.id.releaseDateTextView)

        fun bind(movie: Movie) {
            titleTextView.text = movie.title
            releaseDateTextView.text = movie.releaseDate ?: "Unknown"

            val posterUrl = if (movie.posterPath != null) {
                Constants.IMAGE_BASE_URL + movie.posterPath
            } else {
                null
            }

            Glide.with(itemView.context)
                .load(posterUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(posterImageView)

            itemView.setOnClickListener {
                onItemClick(movie)
            }

            itemView.setOnLongClickListener {
                onItemLongClick(movie)
                true
            }
        }
    }

    // ViewHolder pour le bouton Load More
    class LoadMoreViewHolder(
        itemView: View,
        onLoadMoreClick: () -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        init {
            val loadMoreButton: Button = itemView.findViewById(R.id.loadMoreButton)
            loadMoreButton.setOnClickListener {
                onLoadMoreClick()
            }
        }
    }

    // DiffUtil pour optimiser les mises à jour
    class MovieDiffCallback : DiffUtil.ItemCallback<Movie>() {
        override fun areItemsTheSame(oldItem: Movie, newItem: Movie): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Movie, newItem: Movie): Boolean {
            return oldItem == newItem
        }
    }
}