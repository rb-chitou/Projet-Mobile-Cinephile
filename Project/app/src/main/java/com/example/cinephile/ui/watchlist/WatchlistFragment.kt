package com.example.cinephile.ui.watchlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cinephile.R
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class WatchlistFragment : Fragment() {

    private val viewModel: WatchlistViewModel by viewModels()
    private lateinit var adapter: WatchlistAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_watchlist, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = WatchlistAdapter(
            watchlists = emptyList(),
            onClick = { watchlist ->
                findNavController().navigate(
                    R.id.action_watchlistFragment_to_watchlistDetailsFragment,
                    bundleOf("watchlistId" to watchlist.id, "watchlistName" to watchlist.name)
                )
            },
            onDelete = { watchlist ->
                viewModel.deleteWatchlist(watchlist)
            }
        )

        val recyclerView = view.findViewById<RecyclerView>(R.id.watchlist_rv)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        viewModel.watchlists.observe(viewLifecycleOwner) { list ->
            adapter.updateList(list)
        }

        view.findViewById<FloatingActionButton>(R.id.fab_add_watchlist).setOnClickListener {
            showCreateWatchlistDialog()
        }
    }

    private fun showCreateWatchlistDialog() {
        val input = TextInputEditText(requireContext())
        input.hint = "Nom de la watchlist"

        AlertDialog.Builder(requireContext())
            .setTitle("Nouvelle watchlist")
            .setView(input)
            .setPositiveButton("Créer") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    viewModel.addWatchlist(name)
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}
