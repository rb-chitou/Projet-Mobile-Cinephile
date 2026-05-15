package com.example.cinephile.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Spinner
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cinephile.R
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class QuizFragment : Fragment() {

    private val viewModel: QuizViewModel by viewModels()
    private lateinit var adapter: QuizAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_quiz, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = QuizAdapter(
            quizzes = emptyList(),
            onClick = { quiz -> navigateToQuizPlay(quiz.id) },
            onDelete = { quiz -> viewModel.deleteQuiz(quiz) }
        )

        val recyclerView = view.findViewById<RecyclerView>(R.id.quiz_rv)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.allQuizzes.collect { quizzes ->
                adapter.updateList(quizzes)
            }
        }

        view.findViewById<FloatingActionButton>(R.id.fab_add_quiz).setOnClickListener {
            showCreateQuizDialog()
        }
    }

    private fun showCreateQuizDialog() {
        viewLifecycleOwner.lifecycleScope.launch {
            val watchlists = viewModel.getAllWatchlists()

            if (watchlists.isEmpty()) {
                AlertDialog.Builder(requireContext())
                    .setTitle("No Watchlists")
                    .setMessage("Please create a watchlist first!")
                    .setPositiveButton("OK", null)
                    .show()
                return@launch
            }

            val dialogView = layoutInflater.inflate(R.layout.dialog_create_quiz, null)
            val nameInput = dialogView.findViewById<EditText>(R.id.quiz_name_input)
            val watchlistSpinner = dialogView.findViewById<Spinner>(R.id.watchlist_spinner)

            val watchlistNames = watchlists.map { it.name }
            watchlistSpinner.adapter = ArrayAdapter(
                requireContext(),
                R.layout.spinner_item,
                watchlistNames
            ).apply {
                setDropDownViewResource(R.layout.spinner_dropdown_item)
            }

            AlertDialog.Builder(requireContext())
                .setTitle("Create Quiz")
                .setView(dialogView)
                .setPositiveButton("Create") { _, _ ->
                    val name = nameInput.text.toString().trim()
                    val selectedWatchlist = watchlists[watchlistSpinner.selectedItemPosition]

                    if (name.isNotEmpty()) {
                        viewModel.createQuiz(name, selectedWatchlist.id)
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun navigateToQuizPlay(quizId: Int) {
        findNavController().navigate(
            R.id.action_quizFragment_to_quizPlayFragment,
            bundleOf("quizId" to quizId)
        )
    }
}