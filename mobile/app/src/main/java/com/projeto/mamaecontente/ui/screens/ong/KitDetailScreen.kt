package com.projeto.mamaecontente.ui.screens.ong

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.PrimaryButton
import com.projeto.mamaecontente.ui.viewmodel.KitDetailUiState
import com.projeto.mamaecontente.ui.viewmodel.KitDetailViewModel
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun KitDetailScreen(
    navController: NavController,
    kitId: Long,
    viewModel: KitDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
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
    var showDeleteKitDialog by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = "Kit",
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
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is KitDetailUiState.Loaded -> {
                val kit = state.kit
                Column(
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Gestante: ${kit.gestanteNome}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Status: ${kit.status}",
                                color = if (kit.status == "ENTREGUE") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                            )
                            if (kit.nomeBebe != null) {
                                Text("Bebê: ${kit.nomeBebe}")
                            }
                            if (kit.dataEntrega != null) {
                                Text("Entrega: ${kit.dataEntrega}")
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Text("Itens do Kit:", style = MaterialTheme.typography.titleSmall)

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(kit.itens) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.small,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(item.itemDoacaoNome, style = MaterialTheme.typography.bodyMedium)
                                        Text("Qtd: ${item.quantidade}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (kit.status == "MONTAGEM") {
                                        IconButton(onClick = { viewModel.removerItem(kit.id, item.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remover")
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
                        Spacer(Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { showItemDialog = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Adicionar Item")
                            }
                            PrimaryButton(
                                text = "Entregar Kit",
                                onClick = { viewModel.entregar(kit.id) { navController.popBackStack() } }
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { showDeleteKitDialog = true },
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Excluir Kit", color = MaterialTheme.colorScheme.error)
                    }
                }

                if (showItemDialog) {
                    AdicionarItemDialog(
                        onDismiss = { showItemDialog = false },
                        onConfirm = { itemDoacaoId, quantidade ->
                            viewModel.adicionarItem(kit.id, itemDoacaoId, quantidade) {
                                showItemDialog = false
                            }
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
            text = { Text("Tem certeza que deseja excluir este kit? Esta ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletarKit(kitId) { navController.popBackStack() }
                    showDeleteKitDialog = false
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteKitDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun AdicionarItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (Long, Int) -> Unit
) {
    var itemDoacaoId by remember { mutableStateOf("") }
    var quantidade by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar Item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = itemDoacaoId,
                    onValueChange = { itemDoacaoId = it },
                    label = { Text("ID do Item de Doação") }
                )
                OutlinedTextField(
                    value = quantidade,
                    onValueChange = { quantidade = it },
                    label = { Text("Quantidade") }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val id = itemDoacaoId.toLongOrNull()
                    val qtd = quantidade.toIntOrNull()
                    if (id != null && qtd != null && qtd > 0) {
                        onConfirm(id, qtd)
                    }
                }
            ) { Text("Adicionar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
