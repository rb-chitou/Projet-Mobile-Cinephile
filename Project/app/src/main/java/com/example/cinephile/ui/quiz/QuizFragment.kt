package com.example.cinephile.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

/**
 * QuizFragment - Quiz sur les films
 * TODO: Liste quiz, créer quiz, lancer quiz, afficher questions
 */
class QuizFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val textView = TextView(requireContext())
        textView.text = "❓ Quiz Fragment\n\nTODO: Créer et jouer quiz"
        textView.textSize = 20f
        textView.setPadding(32, 32, 32, 32)
        return textView
    }
}