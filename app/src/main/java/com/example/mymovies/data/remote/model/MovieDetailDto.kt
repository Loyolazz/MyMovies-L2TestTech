package com.example.mymovies.data.remote.model

import com.squareup.moshi.Json

data class MovieDetailDto(
    val id: Long,
    val title: String?,
    val overview: String?,
    @Json(name = "poster_path")
    val posterPath: String?,
    @Json(name = "backdrop_path")
    val backdropPath: String?,
    val genres: List<MovieGenreDto>?,
    val runtime: Int?,
    @Json(name = "vote_average")
    val voteAverage: Double?,
    @Json(name = "release_date")
    val releaseDate: String?
)

data class MovieGenreDto(
    val id: Long?,
    val name: String?
)

