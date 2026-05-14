package com.example.cinephile.ui.watchlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

/**
 * WatchlistFragment - Liste des watchlists de l'utilisateur
 * TODO: RecyclerView des watchlists, bouton créer nouvelle watchlist
 */
class WatchlistFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val textView = TextView(requireContext())
        textView.text = "📋 Watchlist Fragment\n\nTODO: Afficher les watchlists"
        textView.textSize = 20f
        textView.setPadding(32, 32, 32, 32)
        return textView
    }
}