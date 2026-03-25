package com.example.musicaltracksapp

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicaltracksapp.adapter.TrackAdapter
import com.example.musicaltracksapp.network.DeezerApiInterface
import com.example.musicaltracksapp.network.RetrofitInstance
import com.example.musicaltracksapp.viewmodel.TracksViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var recyclerView: RecyclerView

    private lateinit var apiInterface: DeezerApiInterface

    private val viewModel: TracksViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etSearch = findViewById(R.id.etSearch)
        btnSearch = findViewById(R.id.btnSearch)
        recyclerView = findViewById(R.id.recyclerView)

        recyclerView.layoutManager = GridLayoutManager(this, 2)

        apiInterface = RetrofitInstance.getInstance().create(DeezerApiInterface::class.java)

        // Observer sur le LiveData
        val observer = Observer<com.example.musicaltracksapp.model.DeezerSearchResponse> { response ->
            recyclerView.adapter = TrackAdapter(response.data)
        }
        viewModel.data.observe(this, observer)

        btnSearch.setOnClickListener {
            val searchText = etSearch.text.toString()
            if (searchText.isEmpty()) return@setOnClickListener

            CoroutineScope(Dispatchers.IO).launch {
                val response = apiInterface.searchTracks(searchText)
                Log.d("DEEZER", "First track: ${response.data[0].title}")
                // On met à jour le ViewModel, l'observer se charge du reste
                viewModel.data.postValue(response)
            }
        }
    }
}