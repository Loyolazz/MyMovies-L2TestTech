package com.example.mymovies.data.remote.model

import com.squareup.moshi.Json

data class MovieResponse(
    val page: Int?,
    @Json(name = "total_pages")
    val totalPages: Int?,
    val results: List<MovieDto> = emptyList()
)
