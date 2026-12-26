package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.CartItem
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.ui.components.CustomTextField
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.viewmodel.VendaUiState
import com.projeto.mamaecontente.ui.viewmodel.VendaViewModel
import com.projeto.mamaecontente.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendaAvulsaScreen(
    navController: NavController,
    viewModel: VendaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val carrinho by viewModel.carrinho.collectAsState()
    val estoque by viewModel.estoque.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showPaymentDialog by remember { mutableStateOf(false) }
    var showCartSheet by remember { mutableStateOf(false) }
    var selectedPayment by remember { mutableStateOf(FormaPagamento.PIX) }
    var nomeCliente by remember { mutableStateOf("") }
    var statusPagamento by remember { mutableStateOf(StatusPagamento.PAGO) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.carregarEstoque()
    }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is VendaUiState.Success -> {
                navController.popBackStack()
                viewModel.resetState()
            }
            is VendaUiState.SuccessOffline -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.resetState()
                navController.popBackStack()
            }
            is VendaUiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(title = "Venda Avulsa", navController = navController)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // ESTOQUE (ocupa todo o espaço disponível)
            Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Text("Estoque Disponível", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                val estoqueVisivel = estoque.filter { it.quantidade > 0 }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(estoqueVisivel) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth().height(80.dp),
                            onClick = { viewModel.adicionarAoCarrinho(item) }
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.nome, fontWeight = FontWeight.Medium)
                                    Text(
                                        FormatUtils.formatarMoeda(item.preco),
                                        fontSize = 12.sp
                                    )
                                }
                                Text(
                                    "Qtd: ${item.quantidade}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // BARRA INFERIOR com resumo do carrinho
            if (carrinho.isNotEmpty()) {
                Surface(
                    tonalElevation = 3.dp,
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val total = viewModel.calcularTotal()
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Total", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(
                                FormatUtils.formatarMoeda(total),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedButton(onClick = { showCartSheet = true }) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Carrinho (${carrinho.size})", fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { showPaymentDialog = true },
                            enabled = uiState !is VendaUiState.Loading
                        ) {
                            Text("Finalizar")
                        }
                    }
                }
            }
        }
    }

    // BOTTOM SHEET DO CARRINHO
    if (showCartSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false }
        ) {
            CartSheetContent(
                carrinho = carrinho,
                total = viewModel.calcularTotal(),
                onUpdatePrice = { id, price -> viewModel.atualizarPrecoItem(id, price) },
                onIncrement = { id -> viewModel.incrementarQuantidade(id) },
                onDecrement = { id -> viewModel.decrementarQuantidade(id) },
                onRemoveItem = { id -> viewModel.removerDoCarrinho(id) },
                onFinalizar = {
                    showCartSheet = false
                    showPaymentDialog = true
                }
            )
        }
    }

    // DIALOG DE PAGAMENTO
    if (showPaymentDialog) {
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            title = { Text("Finalizar Venda Avulsa") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CustomTextField(value = nomeCliente, onValueChange = { nomeCliente = it }, label = "Nome do Cliente (Opcional)")

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = statusPagamento == StatusPagamento.PENDENTE,
                            onCheckedChange = { checked ->
                                statusPagamento = if (checked) StatusPagamento.PENDENTE else StatusPagamento.PAGO
                            }
                        )
                        Text("Pagamento Pendente (Fiado)")
                    }

                    if (statusPagamento == StatusPagamento.PAGO) {
                        Divider()
                        Text("Forma de Pagamento", fontWeight = FontWeight.Bold)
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

                    validationError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    validationError = null
                    if (carrinho.isEmpty()) {
                        validationError = "Carrinho vazio. Adicione itens antes de finalizar."
                        return@Button
                    }
                    viewModel.finalizarVendaAvulsa(selectedPayment, nomeCliente, statusPagamento)
                    showPaymentDialog = false
                }) {
                    Text("Confirmar")
                }
            }
        )
    }
}
