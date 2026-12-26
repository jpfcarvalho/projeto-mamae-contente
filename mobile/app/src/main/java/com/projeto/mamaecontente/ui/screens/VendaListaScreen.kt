package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.SearchBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.VendaDetalheContent
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.components.WarmFilterChip
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.OnWarningContainer
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SuccessContainer
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.WarningContainer
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.VendaListaUiState
import com.projeto.mamaecontente.ui.viewmodel.VendaListaViewModel
import com.projeto.mamaecontente.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendaListaScreen(
    navController: NavController,
    tipo: String,
    viewModel: VendaListaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val vendaDetalhe by viewModel.vendaDetalhe.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var deleteVendaId by remember { mutableStateOf<Long?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<StatusPagamento?>(null) }
    var selectedForma by remember { mutableStateOf<FormaPagamento?>(null) }

    val titulo = if (tipo == "bazar") "Vendas de Bazar" else "Vendas Avulsas"

    LaunchedEffect(Unit) {
        viewModel.carregarVendas(tipo)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { DefaultTopAppBar(title = titulo, navController = navController) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = uiState) {
                is VendaListaUiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is VendaListaUiState.Success -> {
                    val vendas = state.vendas
                    if (vendas.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            WarmEmptyState(
                                icon = Icons.Default.ShoppingCart,
                                title = "Nenhuma venda registrada",
                                message = "As vendas aparecerão aqui assim que forem lançadas."
                            )
                        }
                    } else {
                        SearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Buscar por cliente, bazar ou #venda..."
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item(key = "all") {
                                WarmFilterChip(
                                    label = "Todas",
                                    selected = selectedStatus == null && selectedForma == null,
                                    onClick = { selectedStatus = null; selectedForma = null }
                                )
                            }
                            item(key = "pago") {
                                WarmFilterChip(
                                    label = "Pagas",
                                    selected = selectedStatus == StatusPagamento.PAGO,
                                    onClick = {
                                        selectedStatus = if (selectedStatus == StatusPagamento.PAGO) null else StatusPagamento.PAGO
                                    }
                                )
                            }
                            item(key = "fiado") {
                                WarmFilterChip(
                                    label = "Fiado",
                                    selected = selectedStatus == StatusPagamento.PENDENTE,
                                    onClick = {
                                        selectedStatus = if (selectedStatus == StatusPagamento.PENDENTE) null else StatusPagamento.PENDENTE
                                    }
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

                        val filteredVendas = remember(vendas, searchQuery, selectedStatus, selectedForma) {
                            val q = searchQuery.trim()
                            vendas.filter { v ->
                                val matchQ = q.isBlank() ||
                                    (v.nomeCliente?.contains(q, ignoreCase = true) == true) ||
                                    (v.eventoNome?.contains(q, ignoreCase = true) == true) ||
                                    (v.id?.toString()?.contains(q) == true)
                                val matchStatus = selectedStatus == null || v.statusPagamento == selectedStatus
                                val matchForma = selectedForma == null || v.formaPagamento == selectedForma
                                matchQ && matchStatus && matchForma
                            }
                        }

                        if (filteredVendas.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                WarmEmptyState(
                                    icon = Icons.Default.ShoppingCart,
                                    title = "Nenhuma venda encontrada",
                                    message = "Tente alterar ou limpar os filtros selecionados.",
                                    actionLabel = "Limpar filtros",
                                    onAction = {
                                        searchQuery = ""
                                        selectedStatus = null
                                        selectedForma = null
                                    }
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredVendas, key = { it.id ?: it.hashCode() }) { venda ->
                                    VendaRecenteCard(
                                        venda = venda,
                                        onClick = { venda.id?.let { viewModel.carregarVendaDetalhe(it) } },
                                        onDeleteClick = { deleteVendaId = venda.id }
                                    )
                                }
                            }
                        }
                    }
                }
                is VendaListaUiState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        WarmEmptyState(
                            icon = Icons.Default.ShoppingCart,
                            title = "Erro ao carregar vendas",
                            message = state.message,
                            actionLabel = "Tentar novamente",
                            onAction = { viewModel.carregarVendas(tipo) }
                        )
                    }
                }
                else -> {}
            }
        }
    }

    vendaDetalhe?.let { venda ->
        ModalBottomSheet(
            onDismissRequest = { viewModel.limparVendaDetalhe() },
            sheetState = sheetState,
            containerColor = White
        ) {
            VendaDetalheContent(venda = venda)
        }
    }

    if (deleteVendaId != null) {
        AlertDialog(
            onDismissRequest = { deleteVendaId = null },
            title = { Text("Excluir Venda") },
            text = { Text("Tem certeza que deseja excluir esta venda? Esta ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteVendaId?.let { viewModel.deletarVenda(it) }
                    deleteVendaId = null
                }) { Text("Excluir", color = ErrorTerracotta) }
            },
            dismissButton = {
                TextButton(onClick = { deleteVendaId = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun VendaRecenteCard(
    venda: Venda,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isPago = venda.statusPagamento == StatusPagamento.PAGO
    val titulo = buildString {
        append("Venda #${venda.id}")
        venda.eventoNome?.takeIf { it.isNotBlank() }?.let { append(" • $it") }
            ?: append(" • Avulsa")
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = venda.id != null, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(1.dp, WarmOutline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = FormatUtils.formatarMoeda(venda.valorPago ?: venda.valorTotal ?: 0.0),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = BrownPrimary
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Excluir venda",
                        tint = ErrorTerracotta
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${venda.nomeCliente ?: "Consumidor Final"} • ${venda.itens.size} item(ns)",
                    fontSize = 12.sp,
                    color = TextMutedBrown,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isPago) {
                        StatusPill(
                            text = "Fiado",
                            containerColor = WarningContainer,
                            contentColor = OnWarningContainer
                        )
                    }
                    StatusPill(
                        text = venda.formaPagamento.displayName,
                        containerColor = PrimaryContainerWarm,
                        contentColor = BrownPrimary
                    )
                }
            }
        }
    }
}
