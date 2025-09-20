package com.example.mymovies.ui

import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mymovies.R
import com.example.mymovies.ui.home.HomeScreen
import com.example.mymovies.ui.home.HomeViewModel
import com.example.mymovies.ui.personal.PersonalScreen
import com.example.mymovies.ui.personal.PersonalViewModel
import java.time.Instant
import com.example.mymovies.util.CalendarScheduler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyMoviesApp(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStack?.destination
    val context = LocalContext.current

    val calendarScheduler = remember(context) { CalendarScheduler(context) }

    val addReminder: (String, String, Instant) -> Unit = { titulo, descricao, horario ->
        val event = CalendarScheduler.CalendarEvent(
            title = titulo,
            description = descricao,
            start = horario
        )
        val opened = calendarScheduler.open(event)
        if (!opened) {
            Toast.makeText(context, context.getString(R.string.calendar_not_found), Toast.LENGTH_SHORT).show()
        }
    }

    val removeReminder: (String, String, Instant) -> Unit = { titulo, descricao, horario ->
        val event = CalendarScheduler.CalendarEvent(
            title = titulo,
            description = descricao,
            start = horario
        )
        val opened = calendarScheduler.remove(event)
        if (!opened) {
            Toast.makeText(context, context.getString(R.string.calendar_not_found), Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        if (isDarkMode) {
                            Icon(
                                imageVector = Icons.Filled.LightMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.DarkMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val items = listOf(
                    BottomItem(route = Routes.HOME, icon = Icons.Filled.Home, label = stringResource(id = R.string.bottom_home)),
                    BottomItem(route = Routes.PERSONAL, icon = Icons.AutoMirrored.Filled.List, label = stringResource(id = R.string.bottom_personal))
                )
                val selectedRoute = currentDestination?.route
                items.forEach { item ->
                    NavigationBarItem(
                        selected = selectedRoute == item.route,
                        onClick = {
                            if (selectedRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        },
                        icon = { Icon(imageVector = item.icon, contentDescription = null) },
                        label = { Text(text = item.label) }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Routes.HOME) {
                val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                    state = state,
                    onBuscarTexto = viewModel::atualizarBusca,
                    onAssistidoToggle = viewModel::alternarAssistido,
                    onQueroVerToggle = viewModel::alternarQueroVer,
                    onAgendar = viewModel::atualizarAgenda,
                    onAddCalendar = { filme, instante ->
                        addReminder(filme.titulo, "", instante)
                    },
                    onLoadMore = viewModel::carregarMaisSePreciso,
                    onClearErro = viewModel::limparErro
                )
            }

            composable(Routes.PERSONAL) {
                val viewModel: PersonalViewModel = viewModel(factory = PersonalViewModel.Factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                PersonalScreen(
                    state = state,
                    onAssistidoToggle = viewModel::alternarAssistido,
                    onQueroToggle = viewModel::alternarQueroVer,
                    onAgendar = viewModel::atualizarAgenda,
                    onAddCalendar = { filme, instante ->
                        addReminder(filme.titulo, "", instante)
                    },
                    onRemoveCalendar = { filme, instante ->
                        removeReminder(filme.titulo, "", instante)
                    }
                )
            }
        }
    }
}

private data class BottomItem(val route: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val label: String)

private object Routes {
    const val HOME = "home"
    const val PERSONAL = "personal"
}

