package com.example.cinephile.ui.watchlist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cinephile.R
import com.example.cinephile.data.database.entities.WatchlistEntity

class WatchlistAdapter(
    private var watchlists: List<WatchlistEntity>,
    private val onClick: (WatchlistEntity) -> Unit,
    private val onLongClick: (WatchlistEntity) -> Unit,
    private val onDelete: (WatchlistEntity) -> Unit
) : RecyclerView.Adapter<WatchlistAdapter.WatchlistViewHolder>() {

    inner class WatchlistViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTv: TextView = itemView.findViewById(R.id.watchlist_name_tv)
        val deleteBtn: ImageButton = itemView.findViewById(R.id.delete_btn)
        val starIv: ImageView = itemView.findViewById(R.id.current_star_iv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WatchlistViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.watchlist_item, parent, false)
        return WatchlistViewHolder(view)
    }

    override fun onBindViewHolder(holder: WatchlistViewHolder, position: Int) {
        val watchlist = watchlists[position]
        holder.nameTv.text = watchlist.name
        holder.starIv.visibility = if (watchlist.isCurrent) View.VISIBLE else View.GONE
        holder.itemView.setOnClickListener { onClick(watchlist) }
        holder.itemView.setOnLongClickListener {
            onLongClick(watchlist)
            true
        }
        holder.deleteBtn.setOnClickListener { onDelete(watchlist) }
    }

    override fun getItemCount() = watchlists.size

    fun updateList(newList: List<WatchlistEntity>) {
        watchlists = newList
        notifyDataSetChanged()
    }
}
