package com.example.mymovies.model

data class MoviePage(
    val paginaAtual: Int,
    val totalPaginas: Int,
    val filmes: List<Movie>
) {
    val temMais: Boolean get() = paginaAtual < totalPaginas
}

