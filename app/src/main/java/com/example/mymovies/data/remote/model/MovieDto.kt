package com.example.mymovies.data.remote.model

import com.squareup.moshi.Json

data class MovieDto(
    val id: Long,
    @Json(name = "title")
    val title: String?,
    @Json(name = "overview")
    val overview: String?,
    @Json(name = "poster_path")
    val posterPath: String?,
    @Json(name = "release_date")
    val releaseDate: String?,
    @Json(name = "vote_average")
    val voteAverage: Double?
)
