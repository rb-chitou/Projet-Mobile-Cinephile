package com.example.cinephile.ui.watchlistdetails

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

/**
 * WatchlistDetailsFragment - Films d'une watchlist spécifique
 * TODO: RecyclerView des films, bouton supprimer
 */
class WatchlistDetailsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val textView = TextView(requireContext())
        textView.text = "📋 Watchlist Details\n\nTODO: Afficher films de la watchlist"
        textView.textSize = 20f
        textView.setPadding(32, 32, 32, 32)
        return textView
    }
}