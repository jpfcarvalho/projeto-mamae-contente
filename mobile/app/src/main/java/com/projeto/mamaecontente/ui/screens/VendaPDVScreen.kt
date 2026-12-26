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
import com.projeto.mamaecontente.util.CurrencyUtils
import com.projeto.mamaecontente.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendaPDVScreen(
    navController: NavController,
    eventoId: Long,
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
            DefaultTopAppBar(title = "Frente de Caixa", navController = navController)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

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
                    viewModel.finalizarVenda(eventoId, selectedPayment, nomeCliente, statusPagamento)
                    showPaymentDialog = false
                }) {
                    Text("Confirmar")
                }
            }
        )
    }
}

@Composable
internal fun CartSheetContent(
    carrinho: List<CartItem>,
    total: Double,
    onUpdatePrice: (Long, Double) -> Unit,
    onIncrement: (Long) -> Unit,
    onDecrement: (Long) -> Unit,
    onRemoveItem: (Long) -> Unit,
    onFinalizar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 32.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ShoppingCart, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Carrinho", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "${carrinho.size} ${if (carrinho.size == 1) "item" else "itens"}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.heightIn(max = 400.dp)
        ) {
            items(carrinho, key = { it.artesanato.id ?: 0 }) { cartItem ->
                CartItemCard(
                    cartItem = cartItem,
                    onUpdatePrice = { onUpdatePrice(cartItem.artesanato.id!!, it) },
                    onIncrement = { onIncrement(cartItem.artesanato.id!!) },
                    onDecrement = { onDecrement(cartItem.artesanato.id!!) },
                    onRemove = { onRemoveItem(cartItem.artesanato.id!!) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider()
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Total", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text(
                    FormatUtils.formatarMoeda(total),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Button(
                onClick = onFinalizar,
                modifier = Modifier.height(50.dp)
            ) {
                Text("Finalizar Venda", fontSize = 16.sp)
            }
        }
    }
}

@Composable
internal fun CartItemCard(
    cartItem: CartItem,
    onUpdatePrice: (Double) -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    var priceText by remember(cartItem.artesanato.id) { mutableStateOf(FormatUtils.formatarMoeda(cartItem.precoPraticado)) }

    LaunchedEffect(cartItem.precoPraticado) {
        val current = CurrencyUtils.parseMoeda(priceText)
        if (current == null || kotlin.math.abs(current - cartItem.precoPraticado) > 0.001) {
            priceText = FormatUtils.formatarMoeda(cartItem.precoPraticado)
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, end = 4.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    cartItem.artesanato.nome,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = onDecrement,
                        enabled = cartItem.quantidade > 1,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Diminuir", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        "${cartItem.quantidade}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                    FilledTonalIconButton(
                        onClick = onIncrement,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Aumentar", modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { raw ->
                            val filtered = buildString {
                                var commaSeen = false
                                var decimals = 0
                                for (c in raw) {
                                    when {
                                        c.isDigit() -> { append(c); if (commaSeen) decimals++ }
                                        (c == ',' || c == '.') && !commaSeen -> { append(','); commaSeen = true }
                                    }
                                    if (decimals == 2) break
                                }
                            }
                            priceText = filtered
                            CurrencyUtils.parseMoeda(filtered)?.let { onUpdatePrice(it) }
                        },
                        modifier = Modifier.width(140.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        label = { Text("Preço unit.", fontSize = 11.sp) },
                        prefix = { Text("R$ ", fontSize = 14.sp) }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        FormatUtils.formatarMoeda(cartItem.precoPraticado * cartItem.quantidade),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remover item",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
