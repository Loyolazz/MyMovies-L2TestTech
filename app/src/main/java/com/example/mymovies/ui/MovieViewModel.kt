package com.example.mymovies.ui

import java.time.Instant
import java.time.format.DateTimeFormatter

private val DISPLAY_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

data class MovieUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val movies: List<MovieUiModel> = emptyList(),
    val errorMessage: String? = null
)

data class MovieUiModel(
    val id: Long,
    val title: String,
    val overview: String,
    val posterUrl: String?,
    val releaseDate: String?,
    val rating: Double,
    val watched: Boolean,
    val wantToWatch: Boolean,
    val scheduledAt: Instant?
)
