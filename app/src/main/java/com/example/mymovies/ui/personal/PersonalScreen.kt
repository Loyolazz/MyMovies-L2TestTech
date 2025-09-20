package com.example.mymovies.ui.personal

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.mymovies.R
import com.example.mymovies.ui.components.MovieActionButton
import com.example.mymovies.ui.components.ScheduleDialog
import com.example.mymovies.ui.components.WatchedToggleIcon
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.min

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PersonalScreen(
    state: PersonalUiState,
    onAssistidoToggle: (PersonalMovieUi) -> Unit,
    onQueroToggle: (PersonalMovieUi) -> Unit,
    onAgendar: (PersonalMovieUi, Instant?) -> Unit,
    onAddCalendar: (PersonalMovieUi, Instant) -> Unit,
    onRemoveCalendar: (PersonalMovieUi, Instant) -> Unit,
    modifier: Modifier = Modifier
) {
    var selecionado by remember { mutableStateOf<PersonalMovieUi?>(null) }

    val headerTitle = stringResource(id = R.string.personal_title)
    val headerSubtitle = stringResource(id = R.string.personal_overview_description)

    val watchedCount = state.assistidos.size
    val wishlistCount = state.queroAssistir.size
    val scheduledCount = state.agendados.size

    val sections = listOf(
        PersonalSectionDefinition(
            type = PersonalSectionType.WATCHED,
            title = stringResource(id = R.string.personal_watched_title),
            emptyText = stringResource(id = R.string.personal_empty_watched),
            movies = state.assistidos
        ),
        PersonalSectionDefinition(
            type = PersonalSectionType.WISHLIST,
            title = stringResource(id = R.string.personal_wishlist_title),
            emptyText = stringResource(id = R.string.personal_empty_wishlist),
            movies = state.queroAssistir
        ),
        PersonalSectionDefinition(
            type = PersonalSectionType.SCHEDULED,
            title = stringResource(id = R.string.personal_schedule_title),
            emptyText = stringResource(id = R.string.personal_empty_schedule),
            movies = state.agendados
        )
    )

    val items = buildList {
        sections.forEach { section ->
            add(PersonalListItem.Header(section.type, section.title))
            if (section.movies.isEmpty()) {
                add(PersonalListItem.Empty(section.type, section.emptyText))
            } else {
                section.movies.forEach { movie ->
                    add(PersonalListItem.Movie(section.type, movie))
                }
            }
        }
    }

    val totalItems = items.size
    val listState = rememberLazyListState()
    val pageSize = 9
    var itemsToShow by remember(totalItems) { mutableIntStateOf(min(pageSize, totalItems)) }

    LaunchedEffect(totalItems) {
        itemsToShow = min(pageSize, totalItems)
    }

    LaunchedEffect(listState, itemsToShow, totalItems) {
        if (totalItems == 0) return@LaunchedEffect
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisible ->
                if (lastVisible != null && lastVisible >= itemsToShow - 2 && itemsToShow < totalItems) {
                    itemsToShow = min(itemsToShow + pageSize, totalItems)
                }
            }
    }

    selecionado?.let { filme ->
        ScheduleDialog(
            tituloFilme = filme.titulo,
            onDismiss = { selecionado = null },
            onConfirm = { instante ->
                onAgendar(filme, instante)
                onAddCalendar(filme, instante)
                selecionado = null
            }
        )
    }

    val gradientBackground = Brush.verticalGradient(
        listOf(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.background
        )
    )

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(gradientBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = headerSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "summary") {
            PersonalSummaryCard(
                watchedCount = watchedCount,
                wishlistCount = wishlistCount,
                scheduledCount = scheduledCount
            )
        }

        items(items.take(itemsToShow), key = { it.key }) { item ->
            when (item) {
                is PersonalListItem.Header -> SectionHeader(item.title)
                is PersonalListItem.Empty -> EmptySection(text = item.message)
                is PersonalListItem.Movie -> PersonalMovieCard(
                    filme = item.movie,
                    destaqueAgendado = item.section == PersonalSectionType.SCHEDULED,
                    onAssistidoToggle = { onAssistidoToggle(item.movie) },
                    onQueroToggle = { onQueroToggle(item.movie) },
                    onAbrirAgenda = { selecionado = item.movie },
                    onRemoverAgendamento = {
                        item.movie.agendamento?.let { instante ->
                            onRemoveCalendar(item.movie, instante)
                        }
                        onAgendar(item.movie, null)
                    }
                )
            }
        }

        if (itemsToShow < totalItems) {
            item("loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

private enum class PersonalSectionType { WATCHED, WISHLIST, SCHEDULED }

private data class PersonalSectionDefinition(
    val type: PersonalSectionType,
    val title: String,
    val emptyText: String,
    val movies: List<PersonalMovieUi>
)

private sealed interface PersonalListItem {
    val key: String

    data class Header(val section: PersonalSectionType, val title: String) : PersonalListItem {
        override val key: String = "header_${section.name}"
    }

    data class Empty(val section: PersonalSectionType, val message: String) : PersonalListItem {
        override val key: String = "empty_${section.name}"
    }

    data class Movie(val section: PersonalSectionType, val movie: PersonalMovieUi) : PersonalListItem {
        override val key: String = "movie_${section.name}_${movie.movieId}"
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun EmptySection(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(18.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun PersonalSummaryCard(
    watchedCount: Int,
    wishlistCount: Int,
    scheduledCount: Int
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.personal_summary_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(id = R.string.personal_summary_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryChip(
                    icon = Icons.Filled.CheckCircle,
                    label = stringResource(id = R.string.personal_summary_watched),
                    count = watchedCount,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                SummaryChip(
                    icon = Icons.Outlined.BookmarkAdd,
                    label = stringResource(id = R.string.personal_summary_wishlist),
                    count = wishlistCount,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                SummaryChip(
                    icon = Icons.Filled.Schedule,
                    label = stringResource(id = R.string.personal_summary_scheduled),
                    count = scheduledCount,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SummaryChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    count: Int,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color)
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


@Composable
private fun PersonalMovieCard(
    filme: PersonalMovieUi,
    destaqueAgendado: Boolean,
    onAssistidoToggle: () -> Unit,
    onQueroToggle: () -> Unit,
    onAbrirAgenda: () -> Unit,
    onRemoverAgendamento: () -> Unit
) {
    val context = LocalContext.current
    val scheduleInstant = filme.agendamento
    val scheduleText = remember(scheduleInstant) {
        scheduleInstant?.let { instante ->
            DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)
                .withLocale(Locale.getDefault())
                .format(instante.atZone(ZoneId.systemDefault()))
        }
    }
    val agendado = scheduleInstant != null

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (filme.posterUrl != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(filme.posterUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = filme.titulo,
                        modifier = Modifier
                            .size(width = 92.dp, height = 140.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(width = 92.dp, height = 140.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Outlined.BookmarkAdd, contentDescription = null)
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = filme.titulo,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            WatchedToggleIcon(
                                watched = filme.assistido,
                                onToggle = onAssistidoToggle
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(id = R.string.watched_label_short),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    if (destaqueAgendado) {
                        scheduleText?.let { texto ->
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = stringResource(id = R.string.scheduled_for, texto),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!destaqueAgendado) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MovieActionButton(
                        text = stringResource(id = R.string.want_to_watch_label_short),
                        icon = Icons.Outlined.BookmarkAdd,
                        isActive = filme.queroAssistir,
                        onClick = onQueroToggle,
                        modifier = Modifier.weight(1f)
                    )
                    AnimatedVisibility(
                        visible = filme.queroAssistir,
                        modifier = Modifier.weight(1f)
                    ) {
                        MovieActionButton(
                            text = stringResource(id = R.string.schedule_label_short),
                            icon = Icons.Filled.Schedule,
                            isActive = false,
                            onClick = onAbrirAgenda,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = filme.queroAssistir
                        )
                    }
                }

                if (!agendado) {
                    val hintText = if (filme.queroAssistir) {
                        stringResource(id = R.string.schedule_hint_ready)
                    } else {
                        stringResource(id = R.string.schedule_hint_after_wishlist)
                    }
                    Text(
                        text = hintText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (destaqueAgendado && agendado) {
                TextButton(onClick = onRemoverAgendamento) {
                    Text(text = stringResource(id = R.string.remove_schedule))
                }
            }
        }
    }
}

