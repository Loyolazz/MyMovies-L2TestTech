package com.example.mymovies.ui.personal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mymovies.MyMoviesApplication
import com.example.mymovies.data.repository.MovieStatusRepository
import com.example.mymovies.model.MovieStatus
import java.time.Instant
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PersonalViewModel(
    private val statusRepository: MovieStatusRepository
) : ViewModel() {

    val uiState: StateFlow<PersonalUiState> = combine(
        statusRepository.watchedGroup,
        statusRepository.wishGroup,
        statusRepository.scheduledGroup
    ) { assistidos, wishlist, agendados ->
        PersonalUiState(
            assistidos = assistidos.map { it.toUi() },
            queroAssistir = wishlist.map { it.toUi() },
            agendados = agendados
                .sortedBy { it.scheduledAt }
                .map { it.toUi() }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PersonalUiState()
    )

    fun alternarAssistido(item: PersonalMovieUi) {
        viewModelScope.launch {
            statusRepository.toggleWatched(item.movieId, item.titulo, item.posterUrl)
        }
    }

    fun alternarQueroVer(item: PersonalMovieUi) {
        viewModelScope.launch {
            statusRepository.toggleWantToWatch(item.movieId, item.titulo, item.posterUrl)
        }
    }

    fun atualizarAgenda(item: PersonalMovieUi, instante: Instant?) {
        viewModelScope.launch {
            statusRepository.updateSchedule(item.movieId, instante, item.titulo, item.posterUrl)
        }
    }

    private fun MovieStatus.toUi(): PersonalMovieUi = PersonalMovieUi(
        movieId = movieId,
        titulo = tituloSalvo ?: "Filme #$movieId",
        posterUrl = posterUrl,
        assistido = watched,
        queroAssistir = wantToWatch,
        agendamento = scheduledAt
    )

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app =
                    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyMoviesApplication)
                PersonalViewModel(app.appContainer.movieStatusRepository)
            }
        }
    }
}

data class PersonalUiState(
    val assistidos: List<PersonalMovieUi> = emptyList(),
    val queroAssistir: List<PersonalMovieUi> = emptyList(),
    val agendados: List<PersonalMovieUi> = emptyList()
)

data class PersonalMovieUi(
    val movieId: Long,
    val titulo: String,
    val posterUrl: String?,
    val assistido: Boolean,
    val queroAssistir: Boolean,
    val agendamento: Instant?
)

