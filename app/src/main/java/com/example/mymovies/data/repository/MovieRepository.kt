package com.example.mymovies.data.repository

import com.example.mymovies.data.remote.TmdbApiService
import com.example.mymovies.data.remote.model.MovieDto
import com.example.mymovies.data.remote.model.MovieResponse
import com.example.mymovies.model.Movie
import com.example.mymovies.model.MoviePage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val POSTER_BASE_URL = "https://image.tmdb.org/t/p/w500"

class MovieRepository(
    private val apiService: TmdbApiService
) {

    suspend fun getPopularMovies(page: Int): MoviePage = fetchPage {
        apiService.getPopularMovies(page = page)
    }

    suspend fun searchMovies(query: String, page: Int): MoviePage = fetchPage {
        apiService.searchMovies(query = query, page = page)
    }


    private suspend fun fetchPage(block: suspend () -> MovieResponse): MoviePage = withContext(Dispatchers.IO) {
        val response = block()
        val pageAtual = response.page ?: 1
        val totalPaginas = response.totalPages ?: pageAtual
        MoviePage(
            paginaAtual = pageAtual,
            totalPaginas = totalPaginas,
            filmes = response.results.map { it.toDomainMovie() }
        )
    }

    private fun MovieDto.toDomainMovie(): Movie {
        val posterUrl = posterPath.toImageUrl(POSTER_BASE_URL)
        return Movie(
            id = id,
            title = title?.takeIf { it.isNotBlank() } ?: "Título desconhecido",
            overview = overview.orEmpty(),
            posterUrl = posterUrl,
            releaseDate = releaseDate?.takeIf { it.isNotBlank() },
            rating = voteAverage ?: 0.0
        )
    }
    private fun String?.toImageUrl(base: String): String? = this?.takeIf { it.isNotBlank() }?.let { path ->
        "$base$path"
    }
}

