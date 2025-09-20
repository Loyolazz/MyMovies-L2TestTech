package com.example.mymovies.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.mymovies.R
import com.example.mymovies.ui.home.HomeMovieUi
import java.util.Locale

@Composable
fun MovieListItem(
    filme: HomeMovieUi,
    onAssistidoClick: () -> Unit,
    onQueroVerClick: () -> Unit,
    onAgendarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ratingText = remember(filme.nota) {
        String.format(Locale.getDefault(), "%.1f", filme.nota)
    }
    val agendado = filme.agenda != null

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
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
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 112.dp, height = 168.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(width = 112.dp, height = 168.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Filled.Movie, contentDescription = null)
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = filme.titulo,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            WatchedToggleIcon(
                                watched = filme.assistido,
                                onToggle = onAssistidoClick
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(id = R.string.watched_label_short),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.rating_label_simple, ratingText),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    filme.lancamento?.let { data ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(id = R.string.release_date_label_simple, data),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = filme.descricao.ifBlank { stringResource(id = R.string.overview_unavailable) },
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )

                }
            }

            MovieActionButton(
                text = stringResource(id = R.string.want_to_watch_label_short),
                icon = Icons.Outlined.BookmarkAdd,
                isActive = filme.queroAssistir,
                onClick = onQueroVerClick,
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedVisibility(visible = filme.queroAssistir) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MovieActionButton(
                        text = stringResource(
                            id = if (agendado) {
                                R.string.schedule_label_done
                            } else {
                                R.string.schedule_label_short
                            }
                        ),
                        icon = Icons.Filled.Schedule,
                        isActive = agendado,
                        onClick = onAgendarClick,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = filme.queroAssistir
                    )
                }
            }
        }
    }
}
