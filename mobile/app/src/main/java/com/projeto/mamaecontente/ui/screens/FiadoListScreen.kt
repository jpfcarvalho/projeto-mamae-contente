package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.FiadoItem
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.domain.model.Venda
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.VendaDetalheContent
import com.projeto.mamaecontente.ui.theme.OnWarningContainer
import com.projeto.mamaecontente.ui.theme.WarningAmber
import com.projeto.mamaecontente.ui.theme.WarningContainer
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.CaixaUiState
import com.projeto.mamaecontente.ui.viewmodel.CaixaViewModel
import com.projeto.mamaecontente.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiadoListScreen(
    navController: NavController,
    viewModel: CaixaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val vendaDetalhe by viewModel.vendaDetalhe.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.carregarDados()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showQuitarDialog by remember { mutableStateOf(false) }
    var quitarFiadoItem by remember { mutableStateOf<FiadoItem?>(null) }
    var quitarForma by remember { mutableStateOf(FormaPagamento.PIX) }
    var quitarValorText by remember { mutableStateOf("") }
    var deleteFiadoId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(title = "Fiados", navController = navController)
        }
    ) { padding ->
        when (val state = uiState) {
            is CaixaUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is CaixaUiState.Success -> {
                val fiados = state.fiados
                if (fiados.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "Nenhum fiado pendente",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    val totalFiado = remember(fiados) { fiados.sumOf { it.valorOriginal } }
                    LazyColumn(
                        modifier = Modifier
                            .padding(padding)
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "fiado_summary") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = WarningContainer),
                                border = BorderStroke(1.dp, WarningAmber)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Total a receber",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = FormatUtils.formatarMoeda(totalFiado),
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = OnWarningContainer
                                        )
                                    }
                                    StatusPill(
                                        text = "${fiados.size} em aberto",
                                        containerColor = White,
                                        contentColor = OnWarningContainer
                                    )
                                }
                            }
                        }
                        items(fiados, key = { it.vendaId }) { fiado ->
                            FiadoCard(
                                fiado = fiado,
                                onClick = { viewModel.carregarVenda(fiado.vendaId) },
                                onQuitarClick = {
                                    quitarFiadoItem = fiado
                                    quitarValorText = (fiado.valorOriginal * 100).toLong().toString()
                                    quitarForma = FormaPagamento.PIX
                                    showQuitarDialog = true
                                },
                                onDeleteClick = { deleteFiadoId = fiado.vendaId }
                            )
                        }
                    }
                }
            }
            is CaixaUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (state).message,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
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

    if (deleteFiadoId != null) {
        AlertDialog(
            onDismissRequest = { deleteFiadoId = null },
            title = { Text("Excluir Fiado") },
            text = { Text("Tem certeza que deseja excluir este fiado? Esta ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteFiadoId?.let { viewModel.deletarFiado(it) }
                    deleteFiadoId = null
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteFiadoId = null }) { Text("Cancelar") }
            }
        )
    }

    if (showQuitarDialog && quitarFiadoItem != null) {
        val fiado = quitarFiadoItem!!
        AlertDialog(
            onDismissRequest = { showQuitarDialog = false },
            title = { Text("Quitar Fiado") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Cliente: ${fiado.nomeCliente ?: "Não informado"}", fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = quitarValorText,
                        onValueChange = { quitarValorText = it.filter { c -> c.isDigit() } },
                        label = { Text("Valor (juros/desconto)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = com.projeto.mamaecontente.ui.components.CurrencyVisualTransformation()
                    )
                    Divider()
                    Text("Forma de Pagamento", fontWeight = FontWeight.Bold)
                    FormaPagamento.entries.forEach { forma ->
                        Row(
                            modifier = Modifier.fillMaxWidth().height(40.dp).clickable { quitarForma = forma },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = quitarForma == forma, onClick = { quitarForma = forma })
                                Text(forma.displayName, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val valorPago = (quitarValorText.toDoubleOrNull() ?: 0.0) / 100.0
                    viewModel.quitarFiado(fiado.vendaId, quitarForma, valorPago)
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
private fun FiadoCard(fiado: FiadoItem, onClick: () -> Unit, onQuitarClick: () -> Unit, onDeleteClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    fiado.nomeCliente ?: "Cliente não informado",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Deletar",
                        tint = MaterialTheme.colorScheme.error)
                }
                Text(
                    FormatUtils.formatarMoeda(fiado.valorOriginal),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            fiado.eventoNome?.let { nome ->
                Text(
                    "Evento: $nome",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            fiado.data?.let { data ->
                Text(
                    "Data: ${FormatUtils.formatarDataISO(data)}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onQuitarClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Confirmar Pagamento (Quitar)")
            }
        }
    }
}


