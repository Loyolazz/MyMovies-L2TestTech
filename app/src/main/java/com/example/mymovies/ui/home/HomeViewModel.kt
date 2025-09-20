package com.example.mymovies.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mymovies.MyMoviesApplication
import com.example.mymovies.data.repository.MovieRepository
import com.example.mymovies.data.repository.MovieStatusRepository
import com.example.mymovies.model.Movie
import com.example.mymovies.model.MovieStatus
import kotlinx.coroutines.FlowPreview
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException

@OptIn(FlowPreview::class)
class HomeViewModel(
    private val movieRepository: MovieRepository,
    private val statusRepository: MovieStatusRepository
) : ViewModel() {

    private val buscaTexto = MutableStateFlow("")
    private val filmesRaw = MutableStateFlow<List<Movie>>(emptyList())
    private val isLoading = MutableStateFlow(false)
    private val isLoadingMore = MutableStateFlow(false)
    private val temMaisInterno = MutableStateFlow(true)
    private val erroAtual = MutableStateFlow<String?>(null)

    private var paginaAtual = 0
    private var ultimaQuery = ""

    private val statusFlow = statusRepository.statuses

    val uiState: StateFlow<HomeUiState> = combine(
        filmesRaw,
        statusFlow,
        isLoading,
        isLoadingMore,
        temMaisInterno,
        erroAtual,
        buscaTexto
    ) { values: Array<Any?> ->
        val filmes = values[0] as List<Movie>
        @Suppress("UNCHECKED_CAST")
        val statusMap = values[1] as Map<Long, MovieStatus>
        val carregando = values[2] as Boolean
        val carregandoMais = values[3] as Boolean
        val temMais = values[4] as Boolean
        val erro = values[5] as String?
        val busca = values[6] as String

        HomeUiState(
            buscaTexto = busca,
            filmes = filmes.map { movie -> movie.toUi(statusMap[movie.id]) },
            estaCarregando = carregando,
            carregandoMais = carregandoMais,
            terminouLista = !temMais,
            erro = erro
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(estaCarregando = true)
    )

    init {
        viewModelScope.launch {
            buscaTexto
                .debounce(400)
                .distinctUntilChanged()
                .collect { texto ->
                    paginaAtual = 0
                    ultimaQuery = texto
                    carregarPrimeiraPagina()
                }
        }
        carregarPrimeiraPagina()
    }

    fun atualizarBusca(novoTexto: String) {
        buscaTexto.value = novoTexto
    }

    fun limparErro() {
        erroAtual.value = null
    }

    fun carregarMaisSePreciso() {
        if (isLoading.value || isLoadingMore.value || !temMaisInterno.value) return
        viewModelScope.launch {
            carregarPagina(paginaAtual + 1, append = true)
        }
    }

    fun alternarAssistido(item: HomeMovieUi) {
        viewModelScope.launch {
            statusRepository.toggleWatched(item.id, item.titulo, item.posterUrl)
        }
    }

    fun alternarQueroVer(item: HomeMovieUi) {
        viewModelScope.launch {
            statusRepository.toggleWantToWatch(item.id, item.titulo, item.posterUrl)
        }
    }

    fun atualizarAgenda(movie: HomeMovieUi, novoHorario: Instant?) {
        viewModelScope.launch {
            statusRepository.updateSchedule(movie.id, novoHorario, movie.titulo, movie.posterUrl)
        }
    }

    private fun carregarPrimeiraPagina() {
        viewModelScope.launch {
            paginaAtual = 0
            temMaisInterno.value = true
            carregarPagina(1, append = false)
        }
    }

    private suspend fun carregarPagina(pagina: Int, append: Boolean) {
        if (append) {
            isLoadingMore.value = true
        } else {
            isLoading.value = true
        }
        try {
            val resposta = if (ultimaQuery.isBlank()) {
                movieRepository.getPopularMovies(pagina)
            } else {
                movieRepository.searchMovies(ultimaQuery, pagina)
            }
            paginaAtual = resposta.paginaAtual
            temMaisInterno.value = resposta.temMais
            filmesRaw.value = if (append) {
                filmesRaw.value + resposta.filmes
            } else {
                resposta.filmes
            }
            erroAtual.value = null
        } catch (erro: Exception) {
            erroAtual.value = erro.toFriendlyMessage()
        } finally {
            isLoading.value = false
            isLoadingMore.value = false
        }
    }

    private fun Movie.toUi(status: MovieStatus?): HomeMovieUi = HomeMovieUi(
        id = id,
        titulo = title,
        descricao = overview,
        posterUrl = posterUrl,
        nota = rating,
        lancamento = releaseDate,
        assistido = status?.watched ?: false,
        queroAssistir = status?.wantToWatch ?: false,
        agenda = status?.scheduledAt
    )

    private fun Throwable.toFriendlyMessage(): String = when (this) {
        is IOException -> "Sem internet agora."
        is HttpException -> if (code() == 401) {
            "Configura a chave da API do TMDb para listar os filmes."
        } else {
            "Não rolou carregar os filmes. Tenta mais tarde."
        }
        else -> "Algo inesperado aconteceu."
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app =
                    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyMoviesApplication)
                HomeViewModel(
                    movieRepository = app.appContainer.movieRepository,
                    statusRepository = app.appContainer.movieStatusRepository
                )
            }
        }
    }
}

data class HomeUiState(
    val buscaTexto: String = "",
    val filmes: List<HomeMovieUi> = emptyList(),
    val estaCarregando: Boolean = false,
    val carregandoMais: Boolean = false,
    val terminouLista: Boolean = false,
    val erro: String? = null
)

data class HomeMovieUi(
    val id: Long,
    val titulo: String,
    val descricao: String,
    val posterUrl: String?,
    val nota: Double,
    val lancamento: String?,
    val assistido: Boolean,
    val queroAssistir: Boolean,
    val agenda: Instant?
)
