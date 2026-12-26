package com.projeto.mamaecontente.ui.screens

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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.data.local.PendingVendaEntity
import com.projeto.mamaecontente.data.local.PendingVendaStatus
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.viewmodel.PendingVendasViewModel
import com.projeto.mamaecontente.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PendingVendasScreen(
    navController: NavController,
    viewModel: PendingVendasViewModel = hiltViewModel()
) {
    val pendingVendas by viewModel.pendingVendas.collectAsState()
    var itemToDiscard by remember { mutableStateOf<PendingVendaEntity?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = "Vendas Pendentes",
                navController = navController
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            val syncableCount = pendingVendas.count { it.status == PendingVendaStatus.PENDENTE }
            if (pendingVendas.isNotEmpty()) {
                Button(
                    onClick = { viewModel.sincronizarAgora() },
                    enabled = syncableCount > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    val btnLabel = if (syncableCount > 0) {
                        "Sincronizar agora ($syncableCount)"
                    } else {
                        "Revise os conflitos abaixo"
                    }
                    Text(btnLabel, fontWeight = FontWeight.Bold)
                }
            }

            if (pendingVendas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "Todas as vendas estão sincronizadas!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Quando uma venda for feita sem internet, ela aparecerá aqui até ser enviada ao servidor.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(pendingVendas, key = { it.clientRequestId }) { pending ->
                        PendingVendaCard(
                            pending = pending,
                            onRetry = { viewModel.reenviarConflito(pending.clientRequestId) },
                            onDiscard = { itemToDiscard = pending }
                        )
                    }
                }
            }
        }
    }

    itemToDiscard?.let { target ->
        val msg = if (target.status == PendingVendaStatus.CONFLITO) {
            "Deseja descartar esta venda com conflito? Ela será removida apenas da fila deste celular."
        } else {
            "Deseja descartar esta venda pendente? O estoque local será restaurado e ela não será enviada ao servidor."
        }
        AlertDialog(
            onDismissRequest = { itemToDiscard = null },
            title = { Text("Descartar Venda Offline") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.descartar(target.clientRequestId)
                    itemToDiscard = null
                }) {
                    Text("Descartar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDiscard = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun PendingVendaCard(
    pending: PendingVendaEntity,
    onRetry: () -> Unit,
    onDiscard: () -> Unit
) {
    val isSyncing = pending.status == PendingVendaStatus.SINCRONIZANDO
    val isConflict = pending.status == PendingVendaStatus.CONFLITO

    val badgeContainer = when (pending.status) {
        PendingVendaStatus.CONFLITO -> MaterialTheme.colorScheme.errorContainer
        PendingVendaStatus.SINCRONIZANDO -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val badgeContent = when (pending.status) {
        PendingVendaStatus.CONFLITO -> MaterialTheme.colorScheme.onErrorContainer
        PendingVendaStatus.SINCRONIZANDO -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onTertiaryContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (pending.eventoId != null) "Bazar #${pending.eventoId}" else "Venda Avulsa",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(shape = MaterialTheme.shapes.small, color = badgeContainer) {
                    Text(
                        text = pending.status,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeContent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = FormatUtils.formatarMoeda(pending.valorTotal),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = pending.formaPagamento,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!pending.nomeCliente.isNullOrBlank()) {
                Text(
                    text = "Cliente: ${pending.nomeCliente}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!pending.ultimoErro.isNullOrBlank()) {
                Text(
                    text = pending.ultimoErro,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (isSyncing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isConflict) {
                        Button(
                            onClick = onRetry,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Reenviar")
                        }
                    }
                    OutlinedButton(
                        onClick = onDiscard,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Descartar", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
