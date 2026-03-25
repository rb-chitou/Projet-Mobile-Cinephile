package com.example.musicaltracksapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.musicaltracksapp.model.DeezerSearchResponse

class TracksViewModel : ViewModel() {
    val data: MutableLiveData<DeezerSearchResponse> = MutableLiveData()
}