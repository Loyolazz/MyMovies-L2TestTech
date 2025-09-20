package com.example.mymovies.model

import java.time.Instant

data class MovieStatus(
    val movieId: Long,
    val watched: Boolean = false,
    val wantToWatch: Boolean = false,
    val scheduledAt: Instant? = null,
    val tituloSalvo: String? = null,
    val posterUrl: String? = null

) {
    fun isEmpty(): Boolean = !watched && !wantToWatch && scheduledAt == null
}
