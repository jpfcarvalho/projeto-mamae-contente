package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.data.local.PendingVendaEntity
import com.projeto.mamaecontente.data.local.PendingVendaStatus
import com.projeto.mamaecontente.domain.model.FormaPagamento
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorContainerWarm
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.InfoBlueContainer
import com.projeto.mamaecontente.ui.theme.OnInfoBlueContainer
import com.projeto.mamaecontente.ui.theme.OnWarningContainer
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.WarningContainer
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.PendingVendasViewModel
import com.projeto.mamaecontente.util.FormatUtils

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
            val syncingCount = pendingVendas.count { it.status == PendingVendaStatus.SINCRONIZANDO }
            if (pendingVendas.isNotEmpty()) {
                Button(
                    onClick = { viewModel.sincronizarAgora() },
                    enabled = syncableCount > 0,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    val btnLabel = when {
                        syncableCount > 0 -> "Sincronizar agora ($syncableCount)"
                        syncingCount > 0 -> "Sincronizando ($syncingCount)..."
                        else -> "Revise os conflitos abaixo"
                    }
                    Text(btnLabel, fontWeight = FontWeight.SemiBold)
                }
            }

            if (pendingVendas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    WarmEmptyState(
                        icon = Icons.Default.CloudDone,
                        title = "Todas as vendas sincronizadas!",
                        message = "Quando uma venda for feita sem internet, ela aparecerá aqui até ser enviada ao servidor."
                    )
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
                    Text("Descartar", color = ErrorTerracotta, fontWeight = FontWeight.Bold)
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

    val (badgeLabel, badgeContainer, badgeContent) = when (pending.status) {
        PendingVendaStatus.CONFLITO -> Triple("Conflito", ErrorContainerWarm, ErrorTerracotta)
        PendingVendaStatus.SINCRONIZANDO -> Triple("Sincronizando", InfoBlueContainer, OnInfoBlueContainer)
        else -> Triple("Pendente", WarningContainer, OnWarningContainer)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(1.dp, WarmOutline)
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
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(
                    text = badgeLabel,
                    containerColor = badgeContainer,
                    contentColor = badgeContent
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = FormatUtils.formatarMoeda(pending.valorTotal),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrownPrimary
                )
                val formaLabel = FormaPagamento.entries
                    .find { it.name == pending.formaPagamento }?.displayName ?: pending.formaPagamento
                StatusPill(
                    text = formaLabel,
                    containerColor = PrimaryContainerWarm,
                    contentColor = BrownPrimary
                )
            }

            if (!pending.nomeCliente.isNullOrBlank()) {
                Text(
                    text = "Cliente: ${pending.nomeCliente}",
                    fontSize = 13.sp,
                    color = TextMutedBrown
                )
            }

            if (!pending.ultimoErro.isNullOrBlank()) {
                Text(
                    text = pending.ultimoErro,
                    fontSize = 12.sp,
                    color = ErrorTerracotta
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
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Reenviar")
                        }
                    }
                    OutlinedButton(
                        onClick = onDiscard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ErrorTerracotta),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Descartar", color = ErrorTerracotta)
                    }
                }
            }
        }
    }
}
