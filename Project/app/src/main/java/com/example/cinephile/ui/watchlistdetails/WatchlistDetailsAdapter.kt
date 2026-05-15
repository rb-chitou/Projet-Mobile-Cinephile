package com.example.cinephile.ui.watchlistdetails

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cinephile.R
import com.example.cinephile.data.database.entities.MovieEntity
import com.example.cinephile.utils.Constants

class WatchlistDetailsAdapter(
    private var movies: List<MovieEntity>,
    private val onClick: (MovieEntity) -> Unit,
    private val onDelete: (MovieEntity) -> Unit
) : RecyclerView.Adapter<WatchlistDetailsAdapter.MovieViewHolder>() {

    inner class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val posterIv: ImageView = itemView.findViewById(R.id.movie_poster_iv)
        val titleTv: TextView = itemView.findViewById(R.id.movie_title_tv)
        val yearTv: TextView = itemView.findViewById(R.id.movie_year_tv)
        val deleteBtn: ImageButton = itemView.findViewById(R.id.delete_btn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_watchlist_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]

        holder.titleTv.text = movie.title
        holder.yearTv.text = movie.releaseDate?.take(4) ?: "Unknown"

        val posterUrl = if (movie.posterPath != null) {
            Constants.IMAGE_BASE_URL + movie.posterPath
        } else {
            null
        }

        Glide.with(holder.itemView.context)
            .load(posterUrl)
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .into(holder.posterIv)

        holder.itemView.setOnClickListener { onClick(movie) }
        holder.deleteBtn.setOnClickListener { onDelete(movie) }
    }

    override fun getItemCount() = movies.size

    fun updateList(newList: List<MovieEntity>) {
        movies = newList
        notifyDataSetChanged()
    }
}