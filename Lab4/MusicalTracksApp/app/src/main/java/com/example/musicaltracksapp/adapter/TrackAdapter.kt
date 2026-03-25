package com.example.musicaltracksapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.musicaltracksapp.R
import com.example.musicaltracksapp.model.Track

class TrackAdapter(private val tracks: List<Track>) :
    RecyclerView.Adapter<TrackAdapter.TrackViewHolder>() {

    inner class TrackViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivCover: ImageView = itemView.findViewById(R.id.ivCover)
        val tvAlbumTitle: TextView = itemView.findViewById(R.id.tvAlbumTitle)
        val tvTrackTitle: TextView = itemView.findViewById(R.id.tvTrackTitle)
        val tvArtist: TextView = itemView.findViewById(R.id.tvArtist)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.track_item, parent, false)
        return TrackViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        val track = tracks[position]
        holder.tvAlbumTitle.text = track.album.title
        holder.tvTrackTitle.text = track.title
        holder.tvArtist.text = track.artist.name

        Glide.with(holder.itemView.context)
            .load(track.album.cover)
            .into(holder.ivCover)
    }

    override fun getItemCount() = tracks.size
}