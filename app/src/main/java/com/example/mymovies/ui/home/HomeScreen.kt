package com.example.mymovies.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mymovies.R
import com.example.mymovies.ui.components.MovieListItem
import com.example.mymovies.ui.components.ScheduleDialog
import java.time.Instant
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    state: HomeUiState,
    onBuscarTexto: (String) -> Unit,
    onAssistidoToggle: (HomeMovieUi) -> Unit,
    onQueroVerToggle: (HomeMovieUi) -> Unit,
    onAgendar: (HomeMovieUi, Instant?) -> Unit,
    onAddCalendar: (HomeMovieUi, Instant) -> Unit,
    onLoadMore: () -> Unit,
    onClearErro: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var selecionado by remember { mutableStateOf<HomeMovieUi?>(null) }

    LaunchedEffect(state.erro) {
        state.erro?.let { texto ->
            scope.launch { snackbarHostState.showSnackbar(texto) }
            onClearErro()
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

    val gradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.background
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(gradient)
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = state.buscaTexto,
                onValueChange = onBuscarTexto,
                leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(text = stringResource(id = R.string.search_hint)) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (state.filmes.isEmpty() && state.estaCarregando) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (state.filmes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(id = R.string.empty_state),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    itemsIndexed(state.filmes, key = { _, filme -> filme.id }) { index, filme ->
                        MovieListItem(
                            filme = filme,
                            onAssistidoClick = { onAssistidoToggle(filme) },
                            onQueroVerClick = { onQueroVerToggle(filme) },
                            onAgendarClick = { selecionado = filme }
                        )

                        if (index == state.filmes.lastIndex && !state.carregandoMais && !state.terminouLista) {
                            LaunchedEffect(state.filmes.size) {
                                onLoadMore()
                            }
                        }
                    }

                    if (state.carregandoMais) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }
}

