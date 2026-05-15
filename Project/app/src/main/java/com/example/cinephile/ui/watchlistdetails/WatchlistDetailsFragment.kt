package com.example.cinephile.ui.watchlistdetails

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cinephile.R

/**
 * WatchlistDetailsFragment - Version ULTRA SIMPLE avec LiveData
 */
class WatchlistDetailsFragment : Fragment() {

    private val viewModel: WatchlistDetailsViewModel by viewModels()
    private lateinit var adapter: WatchlistDetailsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_watchlist_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val watchlistId = arguments?.getInt("watchlistId") ?: return
        val watchlistName = arguments?.getString("watchlistName") ?: ""

        view.findViewById<TextView>(R.id.watchlist_title_tv).text = watchlistName
        view.findViewById<ImageButton>(R.id.back_btn).setOnClickListener {
            findNavController().navigateUp()
        }

        adapter = WatchlistDetailsAdapter(
            movies = emptyList(),
            onClick = { movie ->
                findNavController().navigate(
                    R.id.action_watchlistDetails_to_details,
                    androidx.core.os.bundleOf("movieId" to movie.id)
                )
            },
            onDelete = { movie -> viewModel.removeMovie(watchlistId, movie.id) }
        )

        val recyclerView = view.findViewById<RecyclerView>(R.id.movies_rv)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Observer le LiveData - SUPER SIMPLE !
        viewModel.getMoviesInWatchlist(watchlistId).observe(viewLifecycleOwner) { movies ->
            adapter.updateList(movies)
        }
    }
}