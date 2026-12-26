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
import androidx.compose.material.icons.filled.CardGiftcard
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
import com.projeto.mamaecontente.ui.theme.InfoBlueContainer
import com.projeto.mamaecontente.ui.theme.OnInfoBlueContainer
import com.projeto.mamaecontente.ui.theme.SuccessContainer
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.KitListUiState
import com.projeto.mamaecontente.ui.viewmodel.KitListViewModel
import com.projeto.mamaecontente.util.FormatUtils
import kotlinx.coroutines.delay

private enum class KitFiltro(val label: String) {
    TODOS("Todos"),
    MONTAGEM("Em montagem"),
    ENTREGUES("Entregues")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitListScreen(
    navController: NavController,
    viewModel: KitListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = "Kits Enxoval",
                navController = navController,
                actions = {
                    TopActionPill(
                        label = "Novo Kit",
                        icon = Icons.Default.Add,
                        onClick = { navController.navigate(Screen.KitForm.route) }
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
            var selectedFilter by remember { mutableStateOf(KitFiltro.TODOS) }

            LaunchedEffect(searchQuery) {
                delay(300)
                debouncedQuery = searchQuery
            }

            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar kit por gestante..."
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(KitFiltro.entries, key = { it.name }) { filtro ->
                    WarmFilterChip(
                        label = filtro.label,
                        selected = selectedFilter == filtro,
                        onClick = { selectedFilter = filtro }
                    )
                }
            }

            val filteredList = remember(uiState, debouncedQuery, selectedFilter) {
                val state = uiState
                if (state is KitListUiState.Success) {
                    state.list.filter { kit ->
                        val matchQuery = debouncedQuery.isBlank() ||
                            kit.gestanteNome.contains(debouncedQuery, ignoreCase = true)
                        val matchFilter = when (selectedFilter) {
                            KitFiltro.TODOS -> true
                            KitFiltro.MONTAGEM -> kit.status != "ENTREGUE"
                            KitFiltro.ENTREGUES -> kit.status == "ENTREGUE"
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
                    is KitListUiState.Loading -> {
                        if (!pullToRefreshState.isRefreshing) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is KitListUiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            WarmEmptyState(
                                icon = Icons.Default.CardGiftcard,
                                title = "Erro ao carregar kits",
                                message = (uiState as KitListUiState.Error).message,
                                actionLabel = "Tentar novamente",
                                onAction = { viewModel.load() }
                            )
                        }
                    }
                    else -> {
                        if (filteredList.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                WarmEmptyState(
                                    icon = Icons.Default.CardGiftcard,
                                    title = "Nenhum kit encontrado",
                                    message = if (selectedFilter != KitFiltro.TODOS || debouncedQuery.isNotBlank()) {
                                        "Ajuste os filtros para ver outros kits."
                                    } else {
                                        "Monte um novo kit enxoval para uma gestante cadastrada."
                                    },
                                    actionLabel = if (selectedFilter != KitFiltro.TODOS || debouncedQuery.isNotBlank()) "Limpar filtros" else null,
                                    onAction = if (selectedFilter != KitFiltro.TODOS || debouncedQuery.isNotBlank()) {
                                        {
                                            searchQuery = ""
                                            debouncedQuery = ""
                                            selectedFilter = KitFiltro.TODOS
                                        }
                                    } else null
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredList, key = { it.id }) { kit ->
                                    val isEntregue = kit.status == "ENTREGUE"
                                    val itensText = if (kit.itens.size == 1) "1 item adicionado" else "${kit.itens.size} itens adicionados"
                                    val rodapeText = if (isEntregue && !kit.dataEntrega.isNullOrBlank()) {
                                        "$itensText • Entregue ${FormatUtils.formatarDataSimples(kit.dataEntrega)}"
                                    } else {
                                        itensText
                                    }
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { navController.navigate("${Screen.KitDetail.route}/${kit.id}") },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = White),
                                        border = BorderStroke(1.dp, WarmOutline)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Kit Enxoval #${kit.id}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                StatusPill(
                                                    text = if (isEntregue) "Entregue" else "Em montagem",
                                                    containerColor = if (isEntregue) SuccessContainer else InfoBlueContainer,
                                                    contentColor = if (isEntregue) SuccessGreen else OnInfoBlueContainer
                                                )
                                            }
                                            Text(
                                                text = "Gestante: ${kit.gestanteNome}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = rodapeText,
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
                if (uiState !is KitListUiState.Loading) {
                    pullToRefreshState.endRefresh()
                }
            }
        }
    }
}
