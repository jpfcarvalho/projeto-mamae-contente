package com.projeto.mamaecontente.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.StatusPagamentoChip
import com.projeto.mamaecontente.ui.components.VendaDetalheContent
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

    val titulo = if (tipo == "bazar") "Vendas de Bazar" else "Vendas Avulsas"

    LaunchedEffect(Unit) {
        viewModel.carregarVendas(tipo)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { DefaultTopAppBar(title = titulo, navController = navController) }
    ) { padding ->
        when (val state = uiState) {
            is VendaListaUiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is VendaListaUiState.Success -> {
                val vendas = state.vendas
                if (vendas.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f))
                            Spacer(Modifier.height(16.dp))
                            Text("Nenhuma venda encontrada.",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(vendas, key = { it.id ?: 0 }) { venda ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(Modifier.weight(1f)) {
                                            VendaTitulo(venda = venda, onClick = { viewModel.carregarVendaDetalhe(venda.id!!) })
                                        }
                                        IconButton(onClick = { deleteVendaId = venda.id }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Deletar",
                                                tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    VendaInfo(venda = venda)
                                }
                            }
                        }
                    }
                }
            }
            is VendaListaUiState.Error -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
            else -> {}
        }
    }

    vendaDetalhe?.let { venda ->
        ModalBottomSheet(
            onDismissRequest = { viewModel.limparVendaDetalhe() },
            sheetState = sheetState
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
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteVendaId = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun VendaTitulo(venda: Venda, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .let { if (venda.id != null) it.clickable(onClick = onClick) else it }
    ) {
        Text(
            text = "Venda #${venda.id}",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.primary
        )
        venda.eventoNome?.let { nome ->
            Text("Bazar: $nome", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("${venda.itens.size} item(ns)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun VendaInfo(venda: Venda) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("Cliente: ${venda.nomeCliente ?: "Consumidor Final"}", fontSize = 14.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPagamentoChip(status = venda.statusPagamento)
                Spacer(Modifier.width(8.dp))
                Text(venda.formaPagamento.displayName, fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                FormatUtils.formatarMoeda(venda.valorPago ?: venda.valorTotal ?: 0.0),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )

        }
    }
}
