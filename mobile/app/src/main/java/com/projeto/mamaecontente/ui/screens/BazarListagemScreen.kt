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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.SearchBar
import com.projeto.mamaecontente.ui.components.TopActionPill
import com.projeto.mamaecontente.ui.viewmodel.BazarUiState
import com.projeto.mamaecontente.ui.viewmodel.BazarViewModel
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BazarListagemScreen(
    navController: NavController,
    viewModel: BazarViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getEventos()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = "Bazares",
                navController = navController,
                actions = {
                    TopActionPill(
                        label = "Novo",
                        icon = Icons.Default.Add,
                        onClick = { navController.navigate(Screen.BazarCadastro.route) }
                    )
                }
            )
        }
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
                placeholder = "Buscar evento..."
            )

            Spacer(modifier = Modifier.height(8.dp))

            var lastEventos by remember { mutableStateOf<List<EventoBazar>>(emptyList()) }
            if (uiState is BazarUiState.Success) {
                lastEventos = (uiState as BazarUiState.Success).eventos
            }

            val filteredEventos = remember(lastEventos, debouncedQuery) {
                if (debouncedQuery.isBlank()) lastEventos
                else lastEventos.filter { evento ->
                    evento.nome.contains(debouncedQuery, ignoreCase = true)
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
                    uiState is BazarUiState.Loading && !pullToRefreshState.isRefreshing -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    uiState is BazarUiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = (uiState as BazarUiState.Error).message,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    else -> {
                        if (filteredEventos.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Nenhum evento encontrado.")
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredEventos, key = { it.id ?: it.hashCode() }) { evento ->
                                    EventoCard(
                                        evento = evento,
                                        onEditClick = { navController.navigate("${Screen.BazarEdicao.route}/${evento.id}") },
                                        onHistoryClick = { navController.navigate("${Screen.VendaListagem.route}/${evento.id}") },
                                        onStartClick = { viewModel.updateStatus(evento.id!!, StatusEventoBazar.OCORRENDO) },
                                        onVendaClick = { navController.navigate("${Screen.VendaPDV.route}/${evento.id}") },
                                        onFinishClick = { viewModel.updateStatus(evento.id!!, StatusEventoBazar.FINALIZADO) }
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
                    viewModel.getEventos()
                }
            }

            LaunchedEffect(uiState) {
                if (uiState !is BazarUiState.Loading) {
                    pullToRefreshState.endRefresh()
                }
            }
        }
    }
}

@Composable
fun EventoCard(
    evento: EventoBazar,
    onEditClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onStartClick: () -> Unit,
    onVendaClick: () -> Unit,
    onFinishClick: () -> Unit
) {

    val displayFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm") }
    val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = evento.nome,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar", modifier = Modifier.size(18.dp))
                    }
                }
                StatusChip(status = evento.status)
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Local: ${evento.local ?: "Não informado"}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            val dataFormatada = remember(evento.dataInicio) {
                try {
                    LocalDateTime.parse(evento.dataInicio, isoFormatter).format(displayFormatter)
                } catch (e: Exception) {
                    evento.dataInicio.replace("T", " ")
                }
            }
            Text(text = "Início: $dataFormatada", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (evento.status) {
                        StatusEventoBazar.AGENDADO -> {
                            Button(onClick = onStartClick) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Iniciar Bazar")
                            }
                        }
                        StatusEventoBazar.OCORRENDO -> {
                            Button(
                                onClick = onVendaClick,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("PDV")
                            }
                            OutlinedButton(onClick = onFinishClick) {
                                Text("Encerrar")
                            }
                        }
                        StatusEventoBazar.FINALIZADO -> {
                            OutlinedButton(onClick = onStartClick) {
                                Text("Reabrir")
                            }
                        }
                    }
                }
                
                IconButton(onClick = onHistoryClick) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Histórico de Vendas", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun StatusChip(status: StatusEventoBazar) {
    val color = when (status) {
        StatusEventoBazar.AGENDADO -> MaterialTheme.colorScheme.tertiary
        StatusEventoBazar.OCORRENDO -> MaterialTheme.colorScheme.primary
        StatusEventoBazar.FINALIZADO -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.small,
        border = androidx.compose.foundation.BorderStroke(1.dp, color)
    ) {
        Text(
            text = status.name,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            fontSize = 12.sp,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}
