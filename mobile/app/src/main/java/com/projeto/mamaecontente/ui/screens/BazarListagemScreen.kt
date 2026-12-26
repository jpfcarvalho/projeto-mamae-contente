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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.SearchBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.TopActionPill
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.components.WarmFilterChip
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.InfoBlueContainer
import com.projeto.mamaecontente.ui.theme.OnInfoBlueContainer
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SuccessContainer
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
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
            var selectedStatus by remember { mutableStateOf<StatusEventoBazar?>(null) }

            LaunchedEffect(searchQuery) {
                delay(300)
                debouncedQuery = searchQuery
            }

            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar bazar por nome ou local..."
            )

            var lastEventos by remember { mutableStateOf<List<EventoBazar>>(emptyList()) }
            LaunchedEffect(uiState) {
                if (uiState is BazarUiState.Success) {
                    lastEventos = (uiState as BazarUiState.Success).eventos
                }
            }
            val currentEventos = (uiState as? BazarUiState.Success)?.eventos ?: lastEventos
            val ativosCount = remember(currentEventos) { currentEventos.count { it.status == StatusEventoBazar.OCORRENDO } }
            val agendadosCount = remember(currentEventos) { currentEventos.count { it.status == StatusEventoBazar.AGENDADO } }
            val encerradosCount = remember(currentEventos) { currentEventos.count { it.status == StatusEventoBazar.FINALIZADO } }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "status_all") {
                    WarmFilterChip(
                        label = "Todos (${currentEventos.size})",
                        selected = selectedStatus == null,
                        onClick = { selectedStatus = null }
                    )
                }
                item(key = "status_ocorrendo") {
                    WarmFilterChip(
                        label = "Ativos ($ativosCount)",
                        selected = selectedStatus == StatusEventoBazar.OCORRENDO,
                        onClick = {
                            selectedStatus = if (selectedStatus == StatusEventoBazar.OCORRENDO) null else StatusEventoBazar.OCORRENDO
                        }
                    )
                }
                item(key = "status_agendado") {
                    WarmFilterChip(
                        label = "Agendados ($agendadosCount)",
                        selected = selectedStatus == StatusEventoBazar.AGENDADO,
                        onClick = {
                            selectedStatus = if (selectedStatus == StatusEventoBazar.AGENDADO) null else StatusEventoBazar.AGENDADO
                        }
                    )
                }
                item(key = "status_finalizado") {
                    WarmFilterChip(
                        label = "Encerrados ($encerradosCount)",
                        selected = selectedStatus == StatusEventoBazar.FINALIZADO,
                        onClick = {
                            selectedStatus = if (selectedStatus == StatusEventoBazar.FINALIZADO) null else StatusEventoBazar.FINALIZADO
                        }
                    )
                }
            }

            val filteredEventos = remember(currentEventos, debouncedQuery, selectedStatus) {
                currentEventos.filter { evento ->
                    val matchQuery = debouncedQuery.isBlank() ||
                        evento.nome.contains(debouncedQuery, ignoreCase = true) ||
                        (evento.local?.contains(debouncedQuery, ignoreCase = true) == true)
                    val matchStatus = selectedStatus == null || evento.status == selectedStatus
                    matchQuery && matchStatus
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
                            WarmEmptyState(
                                icon = Icons.Default.Storefront,
                                title = "Não foi possível carregar",
                                message = (uiState as BazarUiState.Error).message,
                                actionLabel = "Tentar novamente",
                                onAction = { viewModel.getEventos() }
                            )
                        }
                    }
                    else -> {
                        if (filteredEventos.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                WarmEmptyState(
                                    icon = Icons.Default.Storefront,
                                    title = "Nenhum bazar encontrado",
                                    message = if (selectedStatus != null || debouncedQuery.isNotBlank()) {
                                        "Tente ajustar os filtros ou limpar a busca."
                                    } else {
                                        "Crie um novo bazar para iniciar as vendas no PDV."
                                    },
                                    actionLabel = if (selectedStatus != null || debouncedQuery.isNotBlank()) "Limpar filtros" else null,
                                    onAction = if (selectedStatus != null || debouncedQuery.isNotBlank()) {
                                        {
                                            searchQuery = ""
                                            debouncedQuery = ""
                                            selectedStatus = null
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
    val displayFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy • HH:mm") }
    val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    val dataFormatada = remember(evento.dataInicio) {
        try {
            LocalDateTime.parse(evento.dataInicio, isoFormatter).format(displayFormatter)
        } catch (_: Exception) {
            evento.dataInicio.replace("T", " ")
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(1.dp, WarmOutline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = evento.nome,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    IconButton(onClick = onEditClick) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar bazar",
                            tint = TextMutedBrown,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusChip(status = evento.status)
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Local: ${evento.local ?: "Não informado"}",
                fontSize = 13.sp,
                color = TextMutedBrown
            )
            Text(
                text = "Início: $dataFormatada",
                fontSize = 13.sp,
                color = TextMutedBrown
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (evento.status) {
                        StatusEventoBazar.AGENDADO -> {
                            Button(
                                onClick = onStartClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Iniciar Bazar")
                            }
                        }
                        StatusEventoBazar.OCORRENDO -> {
                            Button(
                                onClick = onVendaClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary)
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Abrir PDV")
                            }
                            OutlinedButton(
                                onClick = onFinishClick,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, WarmOutline)
                            ) {
                                Text("Encerrar", color = TextPrimary)
                            }
                        }
                        StatusEventoBazar.FINALIZADO -> {
                            OutlinedButton(
                                onClick = onStartClick,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, WarmOutline)
                            ) {
                                Text("Reabrir", color = TextPrimary)
                            }
                        }
                    }
                }

                IconButton(onClick = onHistoryClick) {
                    Icon(
                        Icons.AutoMirrored.Filled.List,
                        contentDescription = "Histórico de Vendas",
                        tint = BrownPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun StatusChip(status: StatusEventoBazar) {
    val (label, bg, fg) = when (status) {
        StatusEventoBazar.OCORRENDO -> Triple("Ocorrendo", SuccessContainer, SuccessGreen)
        StatusEventoBazar.AGENDADO -> Triple("Agendado", InfoBlueContainer, OnInfoBlueContainer)
        StatusEventoBazar.FINALIZADO -> Triple("Finalizado", PrimaryContainerWarm, TextMutedBrown)
    }
    StatusPill(text = label, containerColor = bg, contentColor = fg)
}
