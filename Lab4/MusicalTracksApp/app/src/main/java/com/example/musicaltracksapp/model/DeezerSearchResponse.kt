package com.example.musicaltracksapp.model

data class DeezerSearchResponse(
    val data : List<Track>
)

data class Track(
    val id:String,
    val title: String,
    val duration:String,
    val artist:Artist,
    val album: Album
)

data class Album(
    val id:String,
    val title:String,
    val cover:String,
    val tracks:List<Track>
)

data class Artist(
    val id:String,
    val name:String,
    val picture:String
)
