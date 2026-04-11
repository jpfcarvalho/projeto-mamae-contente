package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.ui.components.AppLogo
import com.projeto.mamaecontente.ui.components.CustomTextField
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.PrimaryButton
import com.projeto.mamaecontente.ui.viewmodel.VendaUiState
import com.projeto.mamaecontente.ui.viewmodel.VendaViewModel

@Composable
fun VendaPDVScreen(
    navController: NavController,
    eventoId: Long,
    viewModel: VendaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val carrinho by viewModel.carrinho.collectAsState()
    val estoque by viewModel.estoque.collectAsState()

    var showPaymentDialog by remember { mutableStateOf(false) }
    var selectedPayment by remember { mutableStateOf(FormaPagamento.PIX) }
    var nomeCliente by remember { mutableStateOf("") }
    var statusPagamento by remember { mutableStateOf(StatusPagamento.PAGO) }

    LaunchedEffect(Unit) {
        viewModel.carregarEstoque()
    }

    LaunchedEffect(uiState) {
        if (uiState is VendaUiState.Success) {
            navController.popBackStack()
            viewModel.resetState()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(title = "Frente de Caixa", navController = navController)
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            AppLogo(
                modifier = Modifier.height(60.dp).padding(16.dp).align(Alignment.CenterHorizontally)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                // LADO ESQUERDO: ESTOQUE
                Column(modifier = Modifier.weight(1f).padding(16.dp)) {
                    Text("Estoque Disponível", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(estoque) { item ->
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
                                        Text("R$ ${item.preco}", fontSize = 12.sp)
                                    }
                                    Text(
                                        "Qtd: ${item.quantidade}",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }

                // LADO DIREITO: CARRINHO
                Surface(
                    modifier = Modifier.fillMaxHeight().width(320.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Carrinho", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(carrinho) { cartItem ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(cartItem.artesanato.nome, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("${cartItem.quantidade}x ", fontSize = 12.sp)
                                                OutlinedTextField(
                                                    value = cartItem.precoPraticado.toString(),
                                                    onValueChange = { 
                                                        val p = it.toDoubleOrNull() ?: 0.0
                                                        viewModel.atualizarPrecoItem(cartItem.artesanato.id!!, p)
                                                    },
                                                    modifier = Modifier.width(100.dp).height(50.dp),
                                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true,
                                                    label = { Text("Preço", fontSize = 10.sp) }
                                                )
                                            }
                                        }
                                        IconButton(onClick = { viewModel.removerDoCarrinho(cartItem.artesanato.id!!) }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = null,
                                                tint = Color.Red,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Divider()
                        Spacer(modifier = Modifier.height(16.dp))

                        val total = viewModel.calcularTotal()
                        Text(
                            "Total: R$ ${String.format("%.2f", total)}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        PrimaryButton(
                            text = "Finalizar",
                            onClick = { showPaymentDialog = true },
                            enabled = carrinho.isNotEmpty() && uiState !is VendaUiState.Loading
                        )
                    }
                }
            }
        }

        if (showPaymentDialog) {
            AlertDialog(
                onDismissRequest = { showPaymentDialog = false },
                title = { Text("Finalizar Venda") },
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
                                    Text(forma.name, modifier = Modifier.padding(start = 8.dp))
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.finalizarVenda(eventoId, selectedPayment, nomeCliente, statusPagamento)
                        showPaymentDialog = false
                    }) {
                        Text("Confirmar")
                    }
                }
            )
        }
    }
}
