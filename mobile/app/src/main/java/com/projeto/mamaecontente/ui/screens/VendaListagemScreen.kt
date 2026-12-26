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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.components.WarmFilterChip
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.OnWarningContainer
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SuccessContainer
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.WarningContainer
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.VendaUiState
import com.projeto.mamaecontente.ui.viewmodel.VendaViewModel
import com.projeto.mamaecontente.util.FormatUtils

@Composable
fun VendaListagemScreen(
    navController: NavController,
    eventoId: Long,
    viewModel: VendaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var showQuitarDialog by remember { mutableStateOf(false) }
    var selectedVenda by remember { mutableStateOf<Venda?>(null) }
    var selectedPayment by remember { mutableStateOf(FormaPagamento.PIX) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<StatusPagamento?>(null) }
    var selectedForma by remember { mutableStateOf<FormaPagamento?>(null) }

    LaunchedEffect(Unit) {
        viewModel.getVendasEvento(eventoId)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(title = "Histórico de Vendas", navController = navController)
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (uiState) {
                is VendaUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is VendaUiState.SuccessList -> {
                    val vendas = (uiState as VendaUiState.SuccessList).vendas
                    if (vendas.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            WarmEmptyState(
                                icon = Icons.Default.ShoppingCart,
                                title = "Nenhuma venda neste evento",
                                message = "As vendas registradas no PDV deste bazar aparecerão aqui."
                            )
                        }
                    } else {
                        val totalArrecadado = remember(vendas) {
                            vendas.filter { it.statusPagamento == StatusPagamento.PAGO }
                                .sumOf { it.valorPago ?: it.valorTotal ?: 0.0 }
                        }
                        val totalPendente = remember(vendas) {
                            vendas.filter { it.statusPagamento == StatusPagamento.PENDENTE }
                                .sumOf { it.valorTotal ?: 0.0 }
                        }

                        val filteredVendas = remember(vendas, searchQuery, selectedStatus, selectedForma) {
                            val q = searchQuery.trim()
                            vendas.filter { v ->
                                val matchQ = q.isBlank() ||
                                    (v.nomeCliente?.contains(q, ignoreCase = true) == true) ||
                                    (v.id?.toString()?.contains(q) == true)
                                val matchStatus = selectedStatus == null || v.statusPagamento == selectedStatus
                                val matchForma = selectedForma == null || v.formaPagamento == selectedForma
                                matchQ && matchStatus && matchForma
                            }
                        }

                        SearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Buscar por cliente ou #venda..."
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

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            border = BorderStroke(1.dp, WarmOutline)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Arrecadado", fontSize = 12.sp, color = TextMutedBrown)
                                    Text(
                                        FormatUtils.formatarMoeda(totalArrecadado),
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Pendente (Fiado)", fontSize = 12.sp, color = TextMutedBrown)
                                    Text(
                                        FormatUtils.formatarMoeda(totalPendente),
                                        color = OnWarningContainer,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }

                        if (filteredVendas.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                WarmEmptyState(
                                    icon = Icons.Default.ShoppingCart,
                                    title = "Nenhuma venda encontrada",
                                    message = "Ajuste os filtros para ver outras vendas.",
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
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredVendas, key = { it.id ?: it.hashCode() }) { venda ->
                                    VendaCard(
                                        venda = venda,
                                        onQuitarClick = {
                                            selectedVenda = venda
                                            showQuitarDialog = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                is VendaUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        WarmEmptyState(
                            icon = Icons.Default.ShoppingCart,
                            title = "Erro ao carregar vendas",
                            message = (uiState as VendaUiState.Error).message,
                            actionLabel = "Tentar novamente",
                            onAction = { viewModel.getVendasEvento(eventoId) }
                        )
                    }
                }
                else -> {}
            }
        }
    }

    if (showQuitarDialog && selectedVenda != null) {
        AlertDialog(
            onDismissRequest = { showQuitarDialog = false },
            title = { Text("Quitar Venda #${selectedVenda?.id}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Confirmar recebimento de:", fontSize = 14.sp)
                    Text(
                        FormatUtils.formatarMoeda(selectedVenda?.valorTotal ?: 0.0),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = BrownPrimary
                    )
                    HorizontalDivider()
                    Text("Selecione a Forma de Pagamento:", fontWeight = FontWeight.Bold)
                    FormaPagamento.entries.forEach { forma ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { selectedPayment = forma },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedPayment == forma, onClick = { selectedPayment = forma })
                            Text(forma.displayName, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedVenda?.id?.let { vendaId ->
                            viewModel.quitarVenda(eventoId, vendaId, selectedPayment)
                        }
                        showQuitarDialog = false
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Confirmar Quitação")
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitarDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun VendaCard(venda: Venda, onQuitarClick: () -> Unit) {
    val isPago = venda.statusPagamento == StatusPagamento.PAGO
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
                Text(
                    text = "Venda #${venda.id}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                StatusPill(
                    text = if (isPago) "Pago" else "Fiado",
                    containerColor = if (isPago) SuccessContainer else WarningContainer,
                    contentColor = if (isPago) SuccessGreen else OnWarningContainer
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Cliente: ${venda.nomeCliente ?: "Consumidor Final"}",
                fontSize = 13.sp,
                color = TextMutedBrown
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = venda.formaPagamento.displayName,
                    containerColor = PrimaryContainerWarm,
                    contentColor = BrownPrimary
                )
                Text(
                    text = FormatUtils.formatarMoeda(venda.valorPago ?: venda.valorTotal ?: 0.0),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = BrownPrimary
                )
            }

            if (venda.statusPagamento == StatusPagamento.PENDENTE) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onQuitarClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Confirmar Pagamento (Quitar)")
                }
            }
        }
    }
}
