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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.FiadoItem
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.ui.components.CurrencyVisualTransformation
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.SearchBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.VendaDetalheContent
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.OnWarningContainer
import com.projeto.mamaecontente.ui.theme.SuccessContainer
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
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

    var searchQuery by remember { mutableStateOf("") }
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
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val state = uiState) {
                is CaixaUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is CaixaUiState.Success -> {
                    val fiados = state.fiados
                    if (fiados.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            WarmEmptyState(
                                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                title = "Nenhum fiado pendente",
                                message = "Todas as vendas fiado foram quitadas."
                            )
                        }
                    } else {
                        SearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Buscar por cliente ou bazar..."
                        )

                        val filteredFiados = remember(fiados, searchQuery) {
                            val q = searchQuery.trim()
                            if (q.isBlank()) fiados
                            else fiados.filter {
                                (it.nomeCliente?.contains(q, ignoreCase = true) == true) ||
                                    (it.eventoNome?.contains(q, ignoreCase = true) == true)
                            }
                        }

                        val totalFiado = remember(filteredFiados) { filteredFiados.sumOf { it.valorOriginal } }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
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
                                                color = TextMutedBrown
                                            )
                                            Text(
                                                text = FormatUtils.formatarMoeda(totalFiado),
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = OnWarningContainer
                                            )
                                        }
                                        StatusPill(
                                            text = "${filteredFiados.size} em aberto",
                                            containerColor = White,
                                            contentColor = OnWarningContainer
                                        )
                                    }
                                }
                            }
                            if (filteredFiados.isEmpty()) {
                                item(key = "empty_search") {
                                    WarmEmptyState(
                                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                        title = "Nenhum fiado encontrado",
                                        message = "Nenhum cliente corresponde à busca informada.",
                                        actionLabel = "Limpar busca",
                                        onAction = { searchQuery = "" }
                                    )
                                }
                            } else {
                                items(filteredFiados, key = { it.vendaId }) { fiado ->
                                    FiadoCard(
                                        fiado = fiado,
                                        onClick = { viewModel.carregarVenda(fiado.vendaId) },
                                        onQuitarClick = {
                                            quitarFiadoItem = fiado
                                            quitarValorText = Math.round(fiado.valorOriginal * 100.0).toString()
                                            quitarForma = FormaPagamento.PIX
                                            showQuitarDialog = true
                                        },
                                        onDeleteClick = { deleteFiadoId = fiado.vendaId }
                                    )
                                }
                            }
                        }
                    }
                }
                is CaixaUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        WarmEmptyState(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            title = "Erro ao carregar fiados",
                            message = state.message,
                            actionLabel = "Tentar novamente",
                            onAction = { viewModel.carregarDados() }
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

    if (deleteFiadoId != null) {
        AlertDialog(
            onDismissRequest = { deleteFiadoId = null },
            title = { Text("Excluir Fiado") },
            text = { Text("Tem certeza que deseja excluir este fiado? Esta ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteFiadoId?.let { viewModel.deletarFiado(it) }
                    deleteFiadoId = null
                }) { Text("Excluir", color = ErrorTerracotta) }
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
                        onValueChange = { quitarValorText = it.filter { c -> c.isDigit() }.take(CurrencyVisualTransformation.MAX_DIGITS) },
                        label = { Text("Valor recebido (com desconto/acréscimo)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = CurrencyVisualTransformation()
                    )
                    HorizontalDivider()
                    Text("Forma de Pagamento", fontWeight = FontWeight.Bold)
                    FormaPagamento.entries.forEach { forma ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { quitarForma = forma },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = quitarForma == forma, onClick = { quitarForma = forma })
                            Text(forma.displayName, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val valorPago = (quitarValorText.toDoubleOrNull() ?: 0.0) / 100.0
                        viewModel.quitarFiado(fiado.vendaId, quitarForma, valorPago)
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
private fun FiadoCard(
    fiado: FiadoItem,
    onClick: () -> Unit,
    onQuitarClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                    text = fiado.nomeCliente ?: "Cliente não informado",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = FormatUtils.formatarMoeda(fiado.valorOriginal),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = OnWarningContainer
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Excluir fiado",
                        tint = ErrorTerracotta
                    )
                }
            }
            val subtitulo = listOfNotNull(
                fiado.data?.let { FormatUtils.formatarDataISO(it) },
                fiado.eventoNome
            ).joinToString(" • ")
            if (subtitulo.isNotBlank()) {
                Text(
                    text = subtitulo,
                    fontSize = 13.sp,
                    color = TextMutedBrown
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onQuitarClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SuccessGreen),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SuccessContainer,
                    contentColor = SuccessGreen
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Marcar como pago", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
