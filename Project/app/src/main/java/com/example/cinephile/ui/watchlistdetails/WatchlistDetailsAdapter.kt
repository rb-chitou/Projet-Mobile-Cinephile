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

class WatchlistDetailsAdapter(
    private var movies: List<MovieEntity>,
    private val onDelete: (MovieEntity) -> Unit
) : RecyclerView.Adapter<WatchlistDetailsAdapter.MovieViewHolder>() {

    inner class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val posterIv: ImageView = itemView.findViewById(R.id.movie_poster_iv)
        val titleTv: TextView = itemView.findViewById(R.id.movie_title_tv)
        val dateTv: TextView = itemView.findViewById(R.id.movie_date_tv)
        val deleteBtn: ImageButton = itemView.findViewById(R.id.movie_delete_btn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.movie_item, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.titleTv.text = movie.title
        holder.dateTv.text = movie.releaseDate ?: ""

        Glide.with(holder.itemView.context)
            .load("https://image.tmdb.org/t/p/w185${movie.posterPath}")
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(holder.posterIv)

        holder.deleteBtn.setOnClickListener { onDelete(movie) }
    }

    override fun getItemCount() = movies.size

    fun updateList(newList: List<MovieEntity>) {
        movies = newList
        notifyDataSetChanged()
    }
}
