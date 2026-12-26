package com.projeto.mamaecontente.ui.screens.ong

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
import com.projeto.mamaecontente.util.FormatUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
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

    var showItemSheet by remember { mutableStateOf(false) }
    var showDeliverDialog by remember { mutableStateOf(false) }
    var showDeleteKitDialog by remember { mutableStateOf(false) }

    val loadedKit = (uiState as? KitDetailUiState.Loaded)?.kit
    val loadedSaving = (uiState as? KitDetailUiState.Loaded)?.saving == true
    val isEntregue = loadedKit?.status == "ENTREGUE"

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = loadedKit?.let { "Kit Enxoval #${it.id}" } ?: "Detalhes do Kit",
                navController = navController,
                actions = {
                    if (loadedKit != null) {
                        StatusPill(
                            text = if (isEntregue) "Entregue" else "Em montagem",
                            containerColor = if (isEntregue) SuccessContainer else InfoBlueContainer,
                            contentColor = if (isEntregue) SuccessGreen else OnInfoBlueContainer,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (loadedKit != null && loadedKit.status == "MONTAGEM") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showItemSheet = true },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WarmOutline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PrimaryContainerWarm,
                                contentColor = TextPrimary
                            ),
                            enabled = !loadedSaving
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Adicionar Item", fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = { showDeliverDialog = true },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            enabled = !loadedSaving && loadedKit.itens.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary, contentColor = White)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Entregar Kit", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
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
                val totalUnidades = remember(kit.itens) { kit.itens.sumOf { it.quantidade } }
                Column(
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryContainerWarm),
                        border = BorderStroke(1.dp, WarmOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Gestante: ${kit.gestanteNome}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "${kit.itens.size} tipo(s) de item • $totalUnidades un. no kit",
                                fontSize = 13.sp,
                                color = TextMutedBrown
                            )
                            if (!kit.nomeBebe.isNullOrBlank()) {
                                Text("Bebê: ${kit.nomeBebe}", fontSize = 13.sp, color = TextMutedBrown)
                            }
                            if (!kit.dataEntrega.isNullOrBlank()) {
                                Text(
                                    "Entregue em: ${FormatUtils.formatarDataSimples(kit.dataEntrega)}",
                                    fontSize = 13.sp,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Itens no Kit",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        if (kit.status == "MONTAGEM") {
                            TextButton(
                                onClick = { showDeleteKitDialog = true },
                                enabled = !state.saving
                            ) {
                                Text("Excluir Kit", color = ErrorTerracotta, fontSize = 13.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    if (kit.itens.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            WarmEmptyState(
                                icon = Icons.Default.CardGiftcard,
                                title = "Kit ainda vazio",
                                message = "Toque em \"+ Adicionar Item\" para incluir itens do estoque de doações."
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(kit.itens, key = { it.id }) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = White),
                                    border = BorderStroke(1.dp, WarmOutline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.itemDoacaoNome,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatusPill(
                                            text = "${item.quantidade} un.",
                                            containerColor = PrimaryContainerWarm,
                                            contentColor = BrownPrimary
                                        )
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
                    }
                }

                if (showItemSheet) {
                    AdicionarItemBottomSheet(
                        kitId = kit.id,
                        itensDisponiveis = itensDisponiveis,
                        erroItensDisponiveis = erroItensDisponiveis,
                        saving = state.saving,
                        onRetryLoad = { viewModel.recarregarItensDisponiveis() },
                        onDismiss = { if (!state.saving) showItemSheet = false },
                        onConfirm = { itemDoacaoId, quantidade ->
                            viewModel.adicionarItem(kit.id, itemDoacaoId, quantidade) {
                                showItemSheet = false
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdicionarItemBottomSheet(
    kitId: Long,
    itensDisponiveis: List<ItemDoacao>,
    erroItensDisponiveis: String?,
    saving: Boolean,
    onRetryLoad: () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (Long, Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedItem by remember { mutableStateOf<ItemDoacao?>(null) }
    var quantidade by remember { mutableIntStateOf(1) }
    val currentSaving by rememberUpdatedState(saving)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !currentSaving }
    )

    val filteredItems = remember(itensDisponiveis, query) {
        if (query.isBlank()) itensDisponiveis
        else itensDisponiveis.filter {
            it.nome.contains(query, ignoreCase = true) ||
                it.categoria.contains(query, ignoreCase = true)
        }
    }

    val isSelectedVisible = selectedItem != null && filteredItems.any { it.id == selectedItem?.id }
    val maxQtd = selectedItem?.quantidadeEstoque ?: 0
    val canConfirm = !saving && isSelectedVisible && selectedItem?.id != null && quantidade in 1..maxQtd

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Adicionar Item ao Kit #$kitId",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            if (saving) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar item no estoque ONG...", color = TextMutedBrown) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMutedBrown) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = White,
                    unfocusedContainerColor = White,
                    focusedBorderColor = BrownPrimary,
                    unfocusedBorderColor = WarmOutline
                ),
                enabled = !saving,
                modifier = Modifier.fillMaxWidth()
            )

            if (erroItensDisponiveis != null) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(erroItensDisponiveis, style = MaterialTheme.typography.bodySmall, color = ErrorTerracotta)
                    TextButton(onClick = onRetryLoad, enabled = !saving) { Text("Tentar novamente") }
                }
            } else if (filteredItems.isEmpty()) {
                Text(
                    text = "Nenhum item disponível no estoque de doações.",
                    fontSize = 13.sp,
                    color = TextMutedBrown
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(filteredItems, key = { idx, it -> it.id ?: "idx_$idx" }) { _, item ->
                        val isSelected = selectedItem?.id == item.id
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .selectable(
                                    selected = isSelected,
                                    enabled = !saving,
                                    role = androidx.compose.ui.semantics.Role.RadioButton,
                                    onClick = {
                                        selectedItem = item
                                        quantidade = quantidade.coerceIn(1, item.quantidadeEstoque.coerceAtLeast(1))
                                    }
                                ),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) PrimaryContainerWarm else White,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) BrownPrimary else WarmOutline
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.nome, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(
                                        text = "${item.quantidadeEstoque} un. disponíveis • ${item.categoria}",
                                        fontSize = 12.sp,
                                        color = TextMutedBrown
                                    )
                                }
                                RadioButton(
                                    selected = isSelected,
                                    onClick = null,
                                    enabled = !saving
                                )
                            }
                        }
                    }
                }
            }

            if (selectedItem != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quantidade para este kit",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(
                            onClick = { if (quantidade > 1) quantidade-- },
                            enabled = !saving && quantidade > 1,
                            modifier = Modifier.size(36.dp),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = PrimaryContainerWarm,
                                contentColor = BrownPrimary
                            )
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Diminuir", modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = "$quantidade",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        FilledTonalIconButton(
                            onClick = { if (quantidade < maxQtd) quantidade++ },
                            enabled = !saving && quantidade < maxQtd,
                            modifier = Modifier.size(36.dp),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = PrimaryContainerWarm,
                                contentColor = BrownPrimary
                            )
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Aumentar", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !saving,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, WarmOutline),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = White),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Cancelar", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        val id = selectedItem?.id
                        if (id != null && quantidade in 1..maxQtd) {
                            onConfirm(id, quantidade)
                        }
                    },
                    enabled = canConfirm,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary, contentColor = White),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(if (saving) "Salvando..." else "Adicionar ao Kit", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
