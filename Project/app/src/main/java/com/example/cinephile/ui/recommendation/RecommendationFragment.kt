package com.example.cinephile.ui.recommendation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

/**
 * RecommendationFragment - Recommandations de films personnalisées
 * TODO: Algorithme de recommandation, RecyclerView des films recommandés
 */
class RecommendationFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val textView = TextView(requireContext())
        textView.text = "⭐ Recommendation Fragment\n\nTODO: Afficher recommandations"
        textView.textSize = 20f
        textView.setPadding(32, 32, 32, 32)
        return textView
    }
}