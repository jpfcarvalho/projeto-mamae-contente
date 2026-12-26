package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.domain.model.CartItem
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.domain.model.StatusPagamento
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.SearchBar
import com.projeto.mamaecontente.ui.components.StatusPill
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
import com.projeto.mamaecontente.ui.viewmodel.VendaUiState
import com.projeto.mamaecontente.ui.viewmodel.VendaViewModel
import com.projeto.mamaecontente.util.CurrencyUtils
import com.projeto.mamaecontente.util.FormatUtils

@Composable
fun VendaPDVScreen(
    navController: NavController,
    eventoId: Long,
    viewModel: VendaViewModel = hiltViewModel()
) {
    PdvVendaScreenContent(
        title = "Frente de Caixa (PDV)",
        checkoutTitle = "Finalizar Venda",
        navController = navController,
        viewModel = viewModel,
        onConfirmVenda = { forma, nomeCliente, status ->
            viewModel.finalizarVenda(eventoId, forma, nomeCliente, status)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun PdvVendaScreenContent(
    title: String,
    checkoutTitle: String,
    navController: NavController,
    viewModel: VendaViewModel,
    onConfirmVenda: (FormaPagamento, String, StatusPagamento) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val carrinho by viewModel.carrinho.collectAsState()
    val estoque by viewModel.estoque.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var showCheckoutSheet by remember { mutableStateOf(false) }
    var showCartSheet by remember { mutableStateOf(false) }
    var selectedPayment by remember { mutableStateOf(FormaPagamento.PIX) }
    var nomeCliente by remember { mutableStateOf("") }
    var statusPagamento by remember { mutableStateOf(StatusPagamento.PAGO) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val cartSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val checkoutSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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

    val qtdPorItem = remember(carrinho) {
        carrinho.associate { it.artesanato.id to it.quantidade }
    }
    val estoqueVisivel = remember(estoque, searchQuery, qtdPorItem) {
        val q = searchQuery.trim()
        estoque.filter { item ->
            val hasStockOrInCart = item.quantidade > 0 || (qtdPorItem[item.id] ?: 0) > 0
            hasStockOrInCart && (q.isBlank() || item.nome.contains(q, ignoreCase = true))
        }
    }
    val totalItensCarrinho = remember(carrinho) { carrinho.sumOf { it.quantidade } }
    val totalCarrinho = remember(carrinho) { viewModel.calcularTotal() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(title = title, navController = navController)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar peça no estoque..."
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Catálogo disponível",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Text(
                    text = "${estoqueVisivel.size} peça(s)",
                    fontSize = 12.sp,
                    color = TextMutedBrown
                )
            }

            if (estoqueVisivel.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    WarmEmptyState(
                        icon = Icons.Default.Inventory2,
                        title = "Nenhuma peça disponível",
                        message = if (searchQuery.isNotBlank()) {
                            "Nenhum item corresponde à busca."
                        } else {
                            "Não há peças com estoque disponível para venda."
                        },
                        actionLabel = if (searchQuery.isNotBlank()) "Limpar busca" else null,
                        onAction = if (searchQuery.isNotBlank()) { { searchQuery = "" } } else null
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(estoqueVisivel, key = { it.id ?: it.hashCode() }) { item ->
                        val noCarrinho = qtdPorItem[item.id] ?: 0
                        PdvCatalogoCard(
                            item = item,
                            qtdNoCarrinho = noCarrinho,
                            onAddClick = { viewModel.adicionarAoCarrinho(item) }
                        )
                    }
                }
            }

            if (carrinho.isNotEmpty()) {
                Surface(
                    color = White,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, WarmOutline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Total ($totalItensCarrinho ${if (totalItensCarrinho == 1) "item" else "itens"})",
                                fontSize = 12.sp,
                                color = TextMutedBrown
                            )
                            Text(
                                text = FormatUtils.formatarMoeda(totalCarrinho),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = BrownPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        OutlinedButton(
                            onClick = { showCartSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BrownPrimary)
                        ) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = BrownPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Ver (${carrinho.size})", color = BrownPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { showCheckoutSheet = true },
                            enabled = uiState !is VendaUiState.Loading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary)
                        ) {
                            Text("Pagar", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    if (showCartSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            sheetState = cartSheetState,
            containerColor = White
        ) {
            CartSheetContent(
                carrinho = carrinho,
                total = totalCarrinho,
                onUpdatePrice = { id, price -> viewModel.atualizarPrecoItem(id, price) },
                onIncrement = { id -> viewModel.incrementarQuantidade(id) },
                onDecrement = { id -> viewModel.decrementarQuantidade(id) },
                onRemoveItem = { id -> viewModel.removerDoCarrinho(id) },
                onFinalizar = {
                    showCartSheet = false
                    showCheckoutSheet = true
                }
            )
        }
    }

    if (showCheckoutSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCheckoutSheet = false },
            sheetState = checkoutSheetState,
            containerColor = White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = checkoutTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = FormatUtils.formatarMoeda(totalCarrinho),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrownPrimary
                    )
                }

                OutlinedTextField(
                    value = nomeCliente,
                    onValueChange = { nomeCliente = it },
                    label = { Text("Nome do cliente (opcional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (statusPagamento == StatusPagamento.PENDENTE) WarningContainer else PrimaryContainerWarm.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, WarmOutline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Registrar como Fiado",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "Ficará pendente para quitação posterior no Caixa",
                                fontSize = 12.sp,
                                color = TextMutedBrown
                            )
                        }
                        Switch(
                            checked = statusPagamento == StatusPagamento.PENDENTE,
                            onCheckedChange = { checked ->
                                statusPagamento = if (checked) StatusPagamento.PENDENTE else StatusPagamento.PAGO
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = BrownPrimary)
                        )
                    }
                }

                if (statusPagamento == StatusPagamento.PAGO) {
                    Text(
                        text = "Forma de pagamento",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FormaPagamento.entries.forEach { forma ->
                            WarmFilterChip(
                                label = forma.displayName,
                                selected = selectedPayment == forma,
                                onClick = { selectedPayment = forma }
                            )
                        }
                    }
                }

                validationError?.let {
                    Text(it, color = ErrorTerracotta, fontSize = 13.sp)
                }

                Button(
                    onClick = {
                        validationError = null
                        if (carrinho.isEmpty()) {
                            validationError = "Carrinho vazio. Adicione itens antes de finalizar."
                            return@Button
                        }
                        onConfirmVenda(selectedPayment, nomeCliente.trim(), statusPagamento)
                        showCheckoutSheet = false
                    },
                    enabled = uiState !is VendaUiState.Loading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = if (statusPagamento == StatusPagamento.PENDENTE) "Confirmar Fiado" else "Confirmar Venda",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PdvCatalogoCard(
    item: ArtesanatoItem,
    qtdNoCarrinho: Int,
    onAddClick: () -> Unit
) {
    val restante = item.quantidade.coerceAtLeast(0)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = restante > 0, onClick = onAddClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(
            width = if (qtdNoCarrinho > 0) 1.5.dp else 1.dp,
            color = if (qtdNoCarrinho > 0) BrownPrimary else WarmOutline
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryContainerWarm),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = BrownPrimary.copy(alpha = 0.6f),
                    modifier = Modifier.size(24.dp)
                )
                if (!item.urlImagem.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(item.urlImagem)
                            .crossfade(true)
                            .build(),
                        contentDescription = item.nome,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.nome,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = FormatUtils.formatarMoeda(item.preco),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = BrownPrimary
                    )
                    StatusPill(
                        text = "$restante disp.",
                        containerColor = if (restante < 3) WarningContainer else SuccessContainer,
                        contentColor = if (restante < 3) OnWarningContainer else SuccessGreen
                    )
                }
            }

            if (qtdNoCarrinho > 0) {
                StatusPill(
                    text = "${qtdNoCarrinho}x",
                    containerColor = PrimaryContainerWarm,
                    contentColor = BrownPrimary,
                    modifier = Modifier.padding(end = 6.dp)
                )
            }

            FilledTonalIconButton(
                onClick = onAddClick,
                enabled = restante > 0,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = PrimaryContainerWarm,
                    contentColor = BrownPrimary
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar ${item.nome}")
            }
        }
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
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = BrownPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Carrinho", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = TextPrimary)
            Spacer(modifier = Modifier.weight(1f))
            StatusPill(
                text = "${carrinho.sumOf { it.quantidade }} un.",
                containerColor = PrimaryContainerWarm,
                contentColor = BrownPrimary
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Toque no preço unitário para aplicar desconto ou ajuste.",
            fontSize = 12.sp,
            color = TextMutedBrown
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.heightIn(max = 380.dp)
        ) {
            items(carrinho, key = { it.artesanato.id ?: it.hashCode() }) { cartItem ->
                val itemId = cartItem.artesanato.id ?: return@items
                CartItemCard(
                    cartItem = cartItem,
                    onUpdatePrice = { onUpdatePrice(itemId, it) },
                    onIncrement = { onIncrement(itemId) },
                    onDecrement = { onDecrement(itemId) },
                    onRemove = { onRemoveItem(itemId) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = WarmOutline)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Total", fontSize = 13.sp, color = TextMutedBrown)
                Text(
                    text = FormatUtils.formatarMoeda(total),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = BrownPrimary
                )
            }
            Button(
                onClick = onFinalizar,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary),
                modifier = Modifier.height(50.dp)
            ) {
                Text("Ir para Pagamento", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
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
    var priceText by remember(cartItem.artesanato.id) {
        mutableStateOf(FormatUtils.formatarMoeda(cartItem.precoPraticado).removePrefix("R$").replace(".", "").trim())
    }

    LaunchedEffect(cartItem.precoPraticado) {
        val current = CurrencyUtils.parseMoeda(priceText)
        if (current == null || kotlin.math.abs(current - cartItem.precoPraticado) > 0.001) {
            priceText = FormatUtils.formatarMoeda(cartItem.precoPraticado).removePrefix("R$").replace(".", "").trim()
        }
    }

    val temDesconto = cartItem.precoPraticado < cartItem.artesanato.preco - 0.009

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(1.dp, WarmOutline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cartItem.artesanato.nome,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (temDesconto) {
                        Spacer(Modifier.height(2.dp))
                        StatusPill(
                            text = "Desconto (orig. ${FormatUtils.formatarMoeda(cartItem.artesanato.preco)})",
                            containerColor = SuccessContainer,
                            contentColor = SuccessGreen
                        )
                    }
                }
                IconButton(onClick = onRemove) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Remover item",
                        tint = ErrorTerracotta,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = onDecrement,
                        enabled = cartItem.quantidade > 1,
                        modifier = Modifier.size(36.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = PrimaryContainerWarm,
                            contentColor = BrownPrimary
                        )
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Diminuir", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = "${cartItem.quantidade}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    FilledTonalIconButton(
                        onClick = onIncrement,
                        modifier = Modifier.size(36.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = PrimaryContainerWarm,
                            contentColor = BrownPrimary
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Aumentar", modifier = Modifier.size(18.dp))
                    }
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { raw ->
                        val filtered = buildString {
                            var commaSeen = false
                            var decimals = 0
                            for (c in raw) {
                                when {
                                    c.isDigit() -> {
                                        append(c)
                                        if (commaSeen) decimals++
                                    }
                                    (c == ',' || c == '.') && !commaSeen -> {
                                        append(',')
                                        commaSeen = true
                                    }
                                }
                                if (decimals == 2) break
                            }
                        }
                        priceText = filtered
                        CurrencyUtils.parseMoeda(filtered)?.let { onUpdatePrice(it) }
                    },
                    modifier = Modifier.width(128.dp),
                    shape = RoundedCornerShape(10.dp),
                    textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    label = { Text("Preço unit.", fontSize = 11.sp) },
                    prefix = { Text("R$ ", fontSize = 13.sp) }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    text = "Subtotal: ${FormatUtils.formatarMoeda(cartItem.precoPraticado * cartItem.quantidade)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrownPrimary
                )
            }
        }
    }
}
