package com.example.cinephile.ui.recommendation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cinephile.R

class RecommendationFragment : Fragment() {

    private val viewModel: RecommendationViewModel by viewModels()
    private lateinit var adapter: RecommendationAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_recommendation, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = RecommendationAdapter(emptyList()) { movie ->
            findNavController().navigate(
                R.id.action_recommendation_to_details,
                bundleOf("movieId" to movie.id)
            )
        }

        val recyclerView = view.findViewById<RecyclerView>(R.id.recommendation_rv)
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        recyclerView.adapter = adapter

        val loadingPb = view.findViewById<ProgressBar>(R.id.loading_pb)
        val emptyTv = view.findViewById<TextView>(R.id.empty_tv)

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            loadingPb.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.isEmpty.observe(viewLifecycleOwner) { empty ->
            emptyTv.visibility = if (empty) View.VISIBLE else View.GONE
            recyclerView.visibility = if (empty) View.GONE else View.VISIBLE
        }

        viewModel.recommendations.observe(viewLifecycleOwner) { movies ->
            adapter.updateList(movies)
        }

        viewModel.loadRecommendations()
    }
}
