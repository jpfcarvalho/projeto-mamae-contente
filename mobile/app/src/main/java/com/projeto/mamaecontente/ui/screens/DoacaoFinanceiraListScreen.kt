package com.projeto.mamaecontente.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.derivedStateOf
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
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.SearchBar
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

            LaunchedEffect(searchQuery) {
                delay(300)
                debouncedQuery = searchQuery
            }

            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar doação..."
            )

            Spacer(modifier = Modifier.height(8.dp))

            var lastDoacoes by remember { mutableStateOf<List<DoacaoFinanceira>>(emptyList()) }
            if (uiState is DoacaoFinanceiraListUiState.Success) {
                lastDoacoes = (uiState as DoacaoFinanceiraListUiState.Success).doacoes
            }

            val filteredDoacoes = remember(lastDoacoes, debouncedQuery) {
                if (debouncedQuery.isBlank()) lastDoacoes
                else lastDoacoes.filter { d ->
                    d.nomeDoador?.contains(debouncedQuery, ignoreCase = true) == true ||
                    d.formaPagamento.displayName.contains(debouncedQuery, ignoreCase = true)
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
                            Text((uiState as DoacaoFinanceiraListUiState.Error).message, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    else -> {
                        if (filteredDoacoes.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.VolunteerActivism, contentDescription = null,
                                        modifier = Modifier.size(64.dp),
                                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f))
                                    Spacer(Modifier.height(16.dp))
                                    Text("Nenhuma doação financeira encontrada.",
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredDoacoes, key = { it.id ?: 0 }) { doacao ->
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
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    FormatUtils.formatarMoeda(doacao.valor),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Row {
                    Text(doacao.formaPagamento.displayName, fontSize = 13.sp)
                    doacao.nomeDoador?.let {
                        Text(" • $it", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                doacao.dataHora?.let {
                    Text(FormatUtils.formatarDataISO(it), fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Default.Delete, contentDescription = "Deletar",
                    tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
