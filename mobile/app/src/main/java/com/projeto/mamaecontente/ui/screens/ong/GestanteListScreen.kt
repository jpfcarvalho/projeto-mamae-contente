package com.projeto.mamaecontente.ui.screens.ong

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.SearchBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.TopActionPill
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.components.WarmFilterChip
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SuccessContainer
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.GestanteListUiState
import com.projeto.mamaecontente.ui.viewmodel.GestanteListViewModel
import com.projeto.mamaecontente.util.FormatUtils
import kotlinx.coroutines.delay

private enum class GestanteFiltro(val label: String) {
    TODAS("Todas"),
    COM_KIT("Com kit"),
    SEM_KIT("Sem kit")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestanteListScreen(
    navController: NavController,
    viewModel: GestanteListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val kitsPorGestante by viewModel.kitsPorGestante.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = "Gestantes",
                navController = navController,
                actions = {
                    TopActionPill(
                        label = "Nova",
                        icon = Icons.Default.Add,
                        onClick = { navController.navigate(Screen.GestanteForm.route) }
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            var searchQuery by remember { mutableStateOf("") }
            var debouncedQuery by remember { mutableStateOf("") }
            var selectedFilter by remember { mutableStateOf(GestanteFiltro.TODAS) }

            LaunchedEffect(searchQuery) {
                delay(300)
                debouncedQuery = searchQuery
            }

            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar gestante..."
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(GestanteFiltro.entries, key = { it.name }) { filtro ->
                    WarmFilterChip(
                        label = filtro.label,
                        selected = selectedFilter == filtro,
                        onClick = { selectedFilter = filtro }
                    )
                }
            }

            val filteredList = remember(uiState, debouncedQuery, selectedFilter, kitsPorGestante) {
                val state = uiState
                if (state is GestanteListUiState.Success) {
                    state.list.filter { gestante ->
                        val matchQuery = debouncedQuery.isBlank() ||
                            gestante.nome.contains(debouncedQuery, ignoreCase = true) ||
                            (gestante.contato?.contains(debouncedQuery, ignoreCase = true) == true)
                        val kits = kitsPorGestante[gestante.id].orEmpty()
                        val matchFilter = when (selectedFilter) {
                            GestanteFiltro.TODAS -> true
                            GestanteFiltro.COM_KIT -> kits.isNotEmpty()
                            GestanteFiltro.SEM_KIT -> kits.isEmpty()
                        }
                        matchQuery && matchFilter
                    }
                } else emptyList()
            }

            val pullToRefreshState = rememberPullToRefreshState()

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .nestedScroll(pullToRefreshState.nestedScrollConnection)
            ) {
                when (uiState) {
                    is GestanteListUiState.Loading -> {
                        if (!pullToRefreshState.isRefreshing) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is GestanteListUiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            WarmEmptyState(
                                icon = Icons.Default.Favorite,
                                title = "Erro ao carregar gestantes",
                                message = (uiState as GestanteListUiState.Error).message,
                                actionLabel = "Tentar novamente",
                                onAction = { viewModel.load() }
                            )
                        }
                    }
                    else -> {
                        if (filteredList.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                WarmEmptyState(
                                    icon = Icons.Default.Favorite,
                                    title = "Nenhuma gestante encontrada",
                                    message = if (selectedFilter != GestanteFiltro.TODAS || debouncedQuery.isNotBlank()) {
                                        "Ajuste os filtros para ver outras gestantes."
                                    } else {
                                        "Cadastre gestantes atendidas pela ONG."
                                    },
                                    actionLabel = if (selectedFilter != GestanteFiltro.TODAS || debouncedQuery.isNotBlank()) "Limpar filtros" else null,
                                    onAction = if (selectedFilter != GestanteFiltro.TODAS || debouncedQuery.isNotBlank()) {
                                        {
                                            searchQuery = ""
                                            debouncedQuery = ""
                                            selectedFilter = GestanteFiltro.TODAS
                                        }
                                    } else null
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredList, key = { it.id }) { gestante ->
                                    val kits = kitsPorGestante[gestante.id].orEmpty()
                                    val kitsLabel = when (kits.size) {
                                        0 -> "Sem kits"
                                        1 -> "1 kit (${kits.first().status})"
                                        else -> "${kits.size} kits"
                                    }
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { navController.navigate("${Screen.GestanteEdicao.route}/${gestante.id}") },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = White),
                                        border = BorderStroke(1.dp, WarmOutline)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = gestante.nome,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                StatusPill(
                                                    text = kitsLabel,
                                                    containerColor = if (kits.isEmpty()) PrimaryContainerWarm else SuccessContainer,
                                                    contentColor = if (kits.isEmpty()) TextMutedBrown else SuccessGreen
                                                )
                                            }
                                            Text(
                                                text = "Parto previsto: ${FormatUtils.formatarDataSimples(gestante.dataPrevistaParto)}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextMutedBrown
                                            )
                                            if (!gestante.contato.isNullOrBlank()) {
                                                Text(
                                                    text = "Contato: ${gestante.contato}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextMutedBrown
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (pullToRefreshState.isRefreshing) {
                    PullToRefreshContainer(
                        state = pullToRefreshState,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }

            LaunchedEffect(pullToRefreshState.isRefreshing) {
                if (pullToRefreshState.isRefreshing) {
                    viewModel.load()
                }
            }

            LaunchedEffect(uiState) {
                if (uiState !is GestanteListUiState.Loading) {
                    pullToRefreshState.endRefresh()
                }
            }
        }
    }
}
