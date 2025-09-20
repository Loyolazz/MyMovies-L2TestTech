package com.example.mymovies.model

data class Movie(
    val id: Long,
    val title: String,
    val overview: String,
    val posterUrl: String?,
    val releaseDate: String?,
    val rating: Double
)
