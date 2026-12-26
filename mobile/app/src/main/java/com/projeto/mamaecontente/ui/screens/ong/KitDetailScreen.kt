package com.projeto.mamaecontente.ui.screens.ong

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.ItemDoacao
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.InfoBlueContainer
import com.projeto.mamaecontente.ui.theme.OnInfoBlueContainer
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SuccessContainer
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.KitDetailUiState
import com.projeto.mamaecontente.ui.viewmodel.KitDetailViewModel
import kotlinx.coroutines.launch

@Composable
fun KitDetailScreen(
    navController: NavController,
    kitId: Long,
    viewModel: KitDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val itensDisponiveis by viewModel.itensDisponiveis.collectAsState()
    val erroItensDisponiveis by viewModel.erroItensDisponiveis.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(kitId) { viewModel.load(kitId) }

    LaunchedEffect(uiState) {
        if (uiState is KitDetailUiState.Loaded) {
            val error = (uiState as KitDetailUiState.Loaded).error
            if (error != null) {
                scope.launch { snackbarHostState.showSnackbar(error) }
                viewModel.clearError()
            }
        }
    }

    var showItemDialog by remember { mutableStateOf(false) }
    var showDeliverDialog by remember { mutableStateOf(false) }
    var showDeleteKitDialog by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = "Detalhes do Kit",
                navController = navController
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is KitDetailUiState.Idle -> {}
            is KitDetailUiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is KitDetailUiState.Error -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    WarmEmptyState(
                        icon = Icons.Default.CardGiftcard,
                        title = "Erro ao carregar kit",
                        message = state.message,
                        actionLabel = "Tentar novamente",
                        onAction = { viewModel.load(kitId) }
                    )
                }
            }
            is KitDetailUiState.Loaded -> {
                val kit = state.kit
                val isEntregue = kit.status == "ENTREGUE"
                Column(
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        border = BorderStroke(1.dp, WarmOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = kit.gestanteNome,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(
                                    text = if (isEntregue) "Entregue" else "Em montagem",
                                    containerColor = if (isEntregue) SuccessContainer else InfoBlueContainer,
                                    contentColor = if (isEntregue) SuccessGreen else OnInfoBlueContainer
                                )
                            }
                            if (kit.nomeBebe != null) {
                                Text("Bebê: ${kit.nomeBebe}", fontSize = 13.sp, color = TextMutedBrown)
                            }
                            if (kit.dataEntrega != null) {
                                Text("Entrega: ${kit.dataEntrega}", fontSize = 13.sp, color = TextMutedBrown)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Itens do Kit (${kit.itens.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(8.dp))

                    if (kit.itens.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            WarmEmptyState(
                                icon = Icons.Default.CardGiftcard,
                                title = "Kit ainda vazio",
                                message = "Adicione itens do estoque de doações para montar o enxoval."
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(kit.itens, key = { it.id }) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = White),
                                    border = BorderStroke(1.dp, WarmOutline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.itemDoacaoNome,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = "Quantidade: ${item.quantidade}",
                                                fontSize = 12.sp,
                                                color = TextMutedBrown
                                            )
                                        }
                                        if (kit.status == "MONTAGEM") {
                                            IconButton(
                                                enabled = !state.saving,
                                                onClick = { viewModel.removerItem(kit.id, item.id) }
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Remover item",
                                                    tint = ErrorTerracotta
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (state.saving) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                    }

                    if (kit.status == "MONTAGEM") {
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showItemDialog = true },
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BrownPrimary),
                                enabled = !state.saving
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = BrownPrimary)
                                Spacer(Modifier.width(4.dp))
                                Text("Adicionar", color = BrownPrimary, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = { showDeliverDialog = true },
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(14.dp),
                                enabled = !state.saving && kit.itens.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary)
                            ) {
                                Text("Entregar Kit", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showDeleteKitDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ErrorTerracotta),
                            enabled = !state.saving
                        ) {
                            Text("Excluir Kit", color = ErrorTerracotta, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (showItemDialog) {
                    AdicionarItemDialog(
                        itensDisponiveis = itensDisponiveis,
                        erroItensDisponiveis = erroItensDisponiveis,
                        saving = state.saving,
                        onRetryLoad = { viewModel.recarregarItensDisponiveis() },
                        onDismiss = { if (!state.saving) showItemDialog = false },
                        onConfirm = { itemDoacaoId, quantidade ->
                            viewModel.adicionarItem(kit.id, itemDoacaoId, quantidade) {
                                showItemDialog = false
                            }
                        }
                    )
                }

                if (showDeliverDialog) {
                    AlertDialog(
                        onDismissRequest = { showDeliverDialog = false },
                        title = { Text("Confirmar Entrega do Kit") },
                        text = { Text("Deseja marcar este kit como ENTREGUE para ${kit.gestanteNome}? Esta ação não pode ser desfeita.") },
                        confirmButton = {
                            TextButton(onClick = {
                                showDeliverDialog = false
                                viewModel.entregar(kit.id) { navController.popBackStack() }
                            }) { Text("Confirmar Entrega", fontWeight = FontWeight.Bold) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeliverDialog = false }) { Text("Cancelar") }
                        }
                    )
                }
            }
        }
    }

    if (showDeleteKitDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteKitDialog = false },
            title = { Text("Excluir Kit") },
            text = { Text("Tem certeza que deseja excluir este kit? Os itens alocados serão devolvidos ao estoque.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletarKit(kitId) { navController.popBackStack() }
                    showDeleteKitDialog = false
                }) { Text("Excluir", color = ErrorTerracotta) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteKitDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun AdicionarItemDialog(
    itensDisponiveis: List<ItemDoacao>,
    erroItensDisponiveis: String?,
    saving: Boolean,
    onRetryLoad: () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (Long, Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedItem by remember { mutableStateOf<ItemDoacao?>(null) }
    var quantidadeText by remember { mutableStateOf("1") }

    val filteredItems = remember(itensDisponiveis, query) {
        if (query.isBlank()) itensDisponiveis
        else itensDisponiveis.filter {
            it.nome.contains(query, ignoreCase = true) ||
                it.categoria.contains(query, ignoreCase = true)
        }
    }

    val isSelectedVisible = selectedItem != null && filteredItems.any { it.id == selectedItem?.id }
    val qtdInt = quantidadeText.toIntOrNull()
    val maxQtd = selectedItem?.quantidadeEstoque ?: 0
    val isQtdError = selectedItem != null && (qtdInt == null || qtdInt !in 1..maxQtd)
    val canConfirm = !saving && isSelectedVisible && selectedItem?.id != null && !isQtdError

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar Item ao Kit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (saving) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Buscar item de doação") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    enabled = !saving,
                    modifier = Modifier.fillMaxWidth()
                )

                if (erroItensDisponiveis != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            erroItensDisponiveis,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorTerracotta
                        )
                        TextButton(onClick = onRetryLoad, enabled = !saving) {
                            Text("Tentar novamente")
                        }
                    }
                } else if (filteredItems.isEmpty()) {
                    Text(
                        "Nenhum item disponível no estoque de doações.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedBrown
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(filteredItems, key = { idx, it -> it.id ?: "idx_$idx" }) { _, item ->
                            val isSelected = selectedItem?.id == item.id
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable(enabled = !saving) {
                                        selectedItem = item
                                        if ((quantidadeText.toIntOrNull() ?: 1) > item.quantidadeEstoque) {
                                            quantidadeText = item.quantidadeEstoque.toString()
                                        }
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) PrimaryContainerWarm else White,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) BrownPrimary else WarmOutline
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.nome, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                        val detalhe = buildString {
                                            append(item.categoria)
                                            item.tamanho?.let { append(" • ${it.descricao}") }
                                            append(" • ${item.genero.descricao}")
                                        }
                                        Text(detalhe, fontSize = 12.sp, color = TextMutedBrown)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            "Disp: ${item.quantidadeEstoque}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrownPrimary
                                        )
                                        if (isSelected) {
                                            Spacer(Modifier.width(4.dp))
                                            Icon(Icons.Default.Check, contentDescription = "Selecionado", tint = BrownPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (selectedItem != null) {
                    OutlinedTextField(
                        value = quantidadeText,
                        onValueChange = { quantidadeText = it.filter { c -> c.isDigit() } },
                        label = { Text("Quantidade (máx. $maxQtd)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        enabled = !saving,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = isQtdError,
                        supportingText = if (isQtdError) {
                            { Text("Informe um valor entre 1 e $maxQtd") }
                        } else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canConfirm,
                onClick = {
                    val id = selectedItem?.id
                    if (id != null && qtdInt != null && qtdInt in 1..maxQtd) {
                        onConfirm(id, qtdInt)
                    }
                }
            ) { Text(if (saving) "Salvando..." else "Adicionar") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text("Cancelar") } }
    )
}
