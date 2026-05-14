package com.example.cinephile.ui.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

/**
 * DetailsFragment - Détails d'un film
 * TODO: Afficher infos film, poster, RatingBar, boutons favoris/watchlist
 */
class DetailsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val textView = TextView(requireContext())
        textView.text = "📄 Details Fragment\n\nTODO: Afficher détails du film"
        textView.textSize = 20f
        textView.setPadding(32, 32, 32, 32)
        return textView
    }
}