package com.example.musicaltracksapp

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicaltracksapp.network.DeezerApiInterface
import com.example.musicaltracksapp.network.RetrofitInstance
import com.example.musicaltracksapp.adapter.TrackAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var recyclerView: RecyclerView

    private lateinit var apiInterface: DeezerApiInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etSearch = findViewById(R.id.etSearch)
        btnSearch = findViewById(R.id.btnSearch)
        recyclerView = findViewById(R.id.recyclerView)

        recyclerView.layoutManager = GridLayoutManager(this, 2)

        // Instanciation de l'interface Retrofit
        apiInterface = RetrofitInstance.getInstance().create(DeezerApiInterface::class.java)

        btnSearch.setOnClickListener {
            val searchText = etSearch.text.toString()

            CoroutineScope(Dispatchers.IO).launch {
                val response = apiInterface.searchTracks(searchText)
                Log.d("DEEZER", "First track: ${response.data[0].title}")

                withContext(Dispatchers.Main) {
                    recyclerView.adapter = TrackAdapter(response.data)
                }
            }
        }
    }
}