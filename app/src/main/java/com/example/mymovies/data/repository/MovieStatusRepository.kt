package com.example.mymovies.data.repository

import com.example.mymovies.data.local.MovieStatusDao
import com.example.mymovies.data.local.MovieStatusEntity
import com.example.mymovies.model.MovieStatus
import java.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class MovieStatusRepository(
    private val dao: MovieStatusDao,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    private val statusList: Flow<List<MovieStatus>> = dao.observeStatuses().map { entities ->
        entities.map { it.toDomain() }
    }

    val statuses: Flow<Map<Long, MovieStatus>> = statusList.map { list ->
        list.associateBy { it.movieId }
    }

    val watchedGroup: Flow<List<MovieStatus>> = statusList.map { list ->
        list.filter { it.watched }
    }

    val wishGroup: Flow<List<MovieStatus>> = statusList.map { list ->
        list.filter { it.wantToWatch }
    }

    val scheduledGroup: Flow<List<MovieStatus>> = statusList.map { list ->
        list.filter { it.scheduledAt != null }
    }

    suspend fun toggleWatched(movieId: Long, titulo: String?, posterUrl: String?) {
        update(movieId, titulo, posterUrl) { current ->
            val novoAssistido = !current.watched
            current.copy(
                watched = novoAssistido,
                wantToWatch = if (novoAssistido) false else current.wantToWatch,
                scheduledAt = if (novoAssistido) null else current.scheduledAt
            )
        }
    }

    suspend fun toggleWantToWatch(movieId: Long, titulo: String?, posterUrl: String?) {
        update(movieId, titulo, posterUrl) { current ->
            val novoWishlist = !current.wantToWatch
            current.copy(
                wantToWatch = novoWishlist,
                watched = if (novoWishlist) false else current.watched,
                scheduledAt = current.scheduledAt
            )
        }
    }

    suspend fun updateSchedule(movieId: Long, instant: Instant?, titulo: String?, posterUrl: String?) {
        update(movieId, titulo, posterUrl) { current ->
            current.copy(
                wantToWatch = instant?.let { true } ?: current.wantToWatch,
                scheduledAt = instant
            )
        }
    }

    private suspend fun update(
        movieId: Long,
        titulo: String?,
        posterUrl: String?,
        transform: (MovieStatus) -> MovieStatus
    ) {
        withContext(dispatcher) {
            val atual = dao.getStatus(movieId)?.toDomain() ?: MovieStatus(movieId)
            val atualizado = transform(atual).withHints(titulo, posterUrl)
            if (atualizado.isEmpty()) {
                dao.delete(movieId)
            } else {
                dao.upsert(atualizado.toEntity())
            }
        }
    }

    private fun MovieStatus.withHints(titulo: String?, posterUrl: String?) = copy(
        tituloSalvo = titulo ?: tituloSalvo,
        posterUrl = posterUrl ?: this.posterUrl
    )

    private fun MovieStatusEntity.toDomain(): MovieStatus = MovieStatus(
        movieId = movieId,
        watched = watched,
        wantToWatch = wantToWatch,
        scheduledAt = scheduledAt?.let(Instant::ofEpochMilli),
        tituloSalvo = titleHint,
        posterUrl = posterUrl

    )

    private fun MovieStatus.toEntity(): MovieStatusEntity = MovieStatusEntity(
        movieId = movieId,
        watched = watched,
        wantToWatch = wantToWatch,
        scheduledAt = scheduledAt?.toEpochMilli(),
        titleHint = tituloSalvo,
        posterUrl = posterUrl
    )
}


