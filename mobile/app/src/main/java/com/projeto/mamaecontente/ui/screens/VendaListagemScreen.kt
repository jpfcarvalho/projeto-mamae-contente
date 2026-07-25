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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.util.FormatUtils
import com.projeto.mamaecontente.ui.viewmodel.VendaUiState
import com.projeto.mamaecontente.ui.viewmodel.VendaViewModel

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
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.ShoppingCart,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("Nenhuma venda realizada neste evento.",
                                     color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                            }
                        }
                    } else {
                        val totalArrecadado = vendas.filter { it.statusPagamento == StatusPagamento.PAGO }
                            .sumOf { it.valorTotal ?: 0.0 }
                        val totalPendente = vendas.filter { it.statusPagamento == StatusPagamento.PENDENTE }
                            .sumOf { it.valorTotal ?: 0.0 }

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Arrecadado: ${FormatUtils.formatarMoeda(totalArrecadado)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text("Pendente (Fiado): ${FormatUtils.formatarMoeda(totalPendente)}", color = Color.Red, fontSize = 12.sp)
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(vendas) { venda ->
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
                is VendaUiState.Error -> {
                    Text(text = (uiState as VendaUiState.Error).message, color = Color.Red, modifier = Modifier.padding(16.dp))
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
                    Text(FormatUtils.formatarMoeda(selectedVenda?.valorTotal ?: 0.0), 
                        fontWeight = FontWeight.ExtraBold, 
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Divider()
                    Text("Selecione a Forma de Pagamento:", fontWeight = FontWeight.Bold)
                    FormaPagamento.entries.forEach { forma ->
                        Row(
                            modifier = Modifier.fillMaxWidth().height(40.dp).clickable { selectedPayment = forma },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedPayment == forma, onClick = { selectedPayment = forma })
                            Text(forma.displayName, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    selectedVenda?.id?.let { vendaId ->
                        viewModel.quitarVenda(eventoId, vendaId, selectedPayment)
                    }
                    showQuitarDialog = false
                }) {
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Venda #${venda.id}", fontWeight = FontWeight.Bold)
                StatusPagamentoChip(status = venda.statusPagamento)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Cliente: ${venda.nomeCliente ?: "Consumidor Final"}", fontSize = 14.sp)
            Text(text = "Pagamento: ${venda.formaPagamento.displayName}", fontSize = 14.sp)
            Text(text = "Total: ${FormatUtils.formatarMoeda(venda.valorTotal ?: 0.0)}", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            
            if (venda.statusPagamento == StatusPagamento.PENDENTE) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onQuitarClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Confirmar Pagamento (Quitar)")
                }
            }
        }
    }
}

@Composable
fun StatusPagamentoChip(status: StatusPagamento) {
    val color = if (status == StatusPagamento.PAGO) MaterialTheme.colorScheme.primary else Color.Red
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.small,
        border = androidx.compose.foundation.BorderStroke(1.dp, color)
    ) {
        Text(
            text = status.name,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            fontSize = 10.sp,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}
