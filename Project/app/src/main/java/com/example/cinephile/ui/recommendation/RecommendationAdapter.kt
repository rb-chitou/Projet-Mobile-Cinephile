package com.example.cinephile.ui.recommendation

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

class RecommendationAdapter(
    private var movies: List<Movie>,
    private val onClick: (Movie) -> Unit
) : RecyclerView.Adapter<RecommendationAdapter.RecommendationViewHolder>() {

    inner class RecommendationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val posterIv: ImageView = itemView.findViewById(R.id.posterImageView)
        val titleTv: TextView = itemView.findViewById(R.id.titleTextView)
        val directorTv: TextView = itemView.findViewById(R.id.directorTextView)
        val dateTv: TextView = itemView.findViewById(R.id.releaseDateTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecommendationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie_grid, parent, false)
        return RecommendationViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecommendationViewHolder, position: Int) {
        val movie = movies[position]
        holder.titleTv.text = movie.title
        holder.dateTv.text = movie.releaseDate ?: ""
        holder.directorTv.text = "%.1f/10".format(movie.voteAverage ?: 0.0)

        Glide.with(holder.itemView.context)
            .load(Constants.IMAGE_BASE_URL + movie.posterPath)
            .placeholder(R.mipmap.ic_launcher)
            .into(holder.posterIv)

        holder.itemView.setOnClickListener { onClick(movie) }
    }

    override fun getItemCount() = movies.size

    fun updateList(newList: List<Movie>) {
        movies = newList
        notifyDataSetChanged()
    }
}
