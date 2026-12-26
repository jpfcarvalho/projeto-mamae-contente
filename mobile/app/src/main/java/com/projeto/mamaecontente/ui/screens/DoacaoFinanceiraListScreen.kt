package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.DoacaoFinanceira
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.SearchBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.components.WarmFilterChip
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.DoacaoFinanceiraListUiState
import com.projeto.mamaecontente.ui.viewmodel.DoacaoFinanceiraListViewModel
import com.projeto.mamaecontente.util.FormatUtils
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoacaoFinanceiraListScreen(
    navController: NavController,
    viewModel: DoacaoFinanceiraListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var deleteId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) { viewModel.carregarDoacoes() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { DefaultTopAppBar(title = "Doações Financeiras", navController = navController) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            var searchQuery by remember { mutableStateOf("") }
            var debouncedQuery by remember { mutableStateOf("") }
            var selectedForma by remember { mutableStateOf<FormaPagamento?>(null) }

            LaunchedEffect(searchQuery) {
                delay(300)
                debouncedQuery = searchQuery
            }

            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar por doador..."
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "all") {
                    WarmFilterChip(
                        label = "Todas",
                        selected = selectedForma == null,
                        onClick = { selectedForma = null }
                    )
                }
                items(FormaPagamento.entries, key = { it.name }) { forma ->
                    WarmFilterChip(
                        label = forma.displayName,
                        selected = selectedForma == forma,
                        onClick = { selectedForma = if (selectedForma == forma) null else forma }
                    )
                }
            }

            var lastDoacoes by remember { mutableStateOf<List<DoacaoFinanceira>>(emptyList()) }
            LaunchedEffect(uiState) {
                if (uiState is DoacaoFinanceiraListUiState.Success) {
                    lastDoacoes = (uiState as DoacaoFinanceiraListUiState.Success).doacoes
                }
            }

            val filteredDoacoes = remember(lastDoacoes, debouncedQuery, selectedForma) {
                lastDoacoes.filter { d ->
                    val matchQuery = debouncedQuery.isBlank() ||
                        d.nomeDoador?.contains(debouncedQuery, ignoreCase = true) == true ||
                        d.formaPagamento.displayName.contains(debouncedQuery, ignoreCase = true)
                    val matchForma = selectedForma == null || d.formaPagamento == selectedForma
                    matchQuery && matchForma
                }
            }

            val pullToRefreshState = rememberPullToRefreshState()

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .nestedScroll(pullToRefreshState.nestedScrollConnection)
            ) {
                when {
                    uiState is DoacaoFinanceiraListUiState.Loading && !pullToRefreshState.isRefreshing -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    uiState is DoacaoFinanceiraListUiState.Error -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            WarmEmptyState(
                                icon = Icons.Default.VolunteerActivism,
                                title = "Erro ao carregar doações",
                                message = (uiState as DoacaoFinanceiraListUiState.Error).message,
                                actionLabel = "Tentar novamente",
                                onAction = { viewModel.carregarDoacoes() }
                            )
                        }
                    }
                    else -> {
                        if (filteredDoacoes.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                WarmEmptyState(
                                    icon = Icons.Default.VolunteerActivism,
                                    title = "Nenhuma doação encontrada",
                                    message = if (selectedForma != null || debouncedQuery.isNotBlank()) {
                                        "Ajuste os filtros para ver outras doações."
                                    } else {
                                        "As doações financeiras registradas aparecerão aqui."
                                    },
                                    actionLabel = if (selectedForma != null || debouncedQuery.isNotBlank()) "Limpar filtros" else null,
                                    onAction = if (selectedForma != null || debouncedQuery.isNotBlank()) {
                                        {
                                            searchQuery = ""
                                            debouncedQuery = ""
                                            selectedForma = null
                                        }
                                    } else null
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredDoacoes, key = { it.id ?: it.hashCode() }) { doacao ->
                                    DoacaoFinanceiraCard(
                                        doacao = doacao,
                                        onDeleteClick = { deleteId = doacao.id }
                                    )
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
                    viewModel.carregarDoacoes()
                }
            }

            LaunchedEffect(uiState) {
                if (uiState !is DoacaoFinanceiraListUiState.Loading) {
                    pullToRefreshState.endRefresh()
                }
            }
        }
    }

    if (deleteId != null) {
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("Excluir Doação") },
            text = { Text("Tem certeza que deseja excluir esta doação? Esta ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteId?.let { viewModel.deletarDoacao(it) }
                    deleteId = null
                }) { Text("Excluir", color = ErrorTerracotta) }
            },
            dismissButton = {
                TextButton(onClick = { deleteId = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun DoacaoFinanceiraCard(doacao: DoacaoFinanceira, onDeleteClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(1.dp, WarmOutline)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = FormatUtils.formatarMoeda(doacao.valor),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = SuccessGreen
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = doacao.formaPagamento.displayName,
                        containerColor = PrimaryContainerWarm,
                        contentColor = BrownPrimary
                    )
                    Text(
                        text = doacao.nomeDoador?.takeIf { it.isNotBlank() } ?: "Doador anônimo",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }
                doacao.dataHora?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = FormatUtils.formatarDataISO(it),
                        fontSize = 12.sp,
                        color = TextMutedBrown
                    )
                }
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Excluir doação",
                    tint = ErrorTerracotta
                )
            }
        }
    }
}
