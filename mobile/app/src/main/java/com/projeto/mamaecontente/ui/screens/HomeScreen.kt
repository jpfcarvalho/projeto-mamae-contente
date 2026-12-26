package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.WarmAlertCard
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorContainerWarm
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.InfoBlue
import com.projeto.mamaecontente.ui.theme.InfoBlueContainer
import com.projeto.mamaecontente.ui.theme.OnInfoBlueContainer
import com.projeto.mamaecontente.ui.theme.OnWarningContainer
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SuccessContainer
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.WarningAmber
import com.projeto.mamaecontente.ui.theme.WarningContainer
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.HomeUiState
import com.projeto.mamaecontente.ui.viewmodel.HomeViewModel
import com.projeto.mamaecontente.util.FormatUtils

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val pendingSummary by viewModel.pendingSummary.collectAsState()
    val isNetworkOnline by viewModel.isOnline.collectAsState()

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

    val isOfflineState = !isNetworkOnline || (uiState as? HomeUiState.Error)?.isOffline == true

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = "Mamãe Contente",
                navController = null,
                actions = {
                    StatusPill(
                        text = if (isOfflineState) "• Offline" else "• Online",
                        containerColor = if (isOfflineState) WarningContainer else SuccessContainer,
                        contentColor = if (isOfflineState) OnWarningContainer else SuccessGreen,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is HomeUiState.Loading, is HomeUiState.Idle -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is HomeUiState.Success -> {
                val data = state
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Ações Rápidas",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionCard(
                            icon = Icons.Default.ShoppingCart,
                            label = "Venda Rápida",
                            modifier = Modifier.weight(1f),
                            onClick = { navController.navigate(Screen.VendaAvulsa.route) }
                        )
                        QuickActionCard(
                            icon = Icons.Default.Storefront,
                            label = "Bazares / PDV",
                            modifier = Modifier.weight(1f),
                            onClick = { navController.navigate(Screen.BazarListagem.route) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionCard(
                            icon = Icons.Default.VolunteerActivism,
                            label = "Nova Doação",
                            modifier = Modifier.weight(1f),
                            onClick = { navController.navigate("${Screen.Caixa.route}?openDoacao=true") }
                        )
                        QuickActionCard(
                            icon = Icons.Default.Inventory2,
                            label = "Novo Artesanato",
                            modifier = Modifier.weight(1f),
                            onClick = { navController.navigate(Screen.ArtesanatoCadastro.route) }
                        )
                    }

                    if (pendingSummary.totalCount > 0 || data.fiados.isNotEmpty() || data.estoqueBaixoCount > 0) {
                        Text(
                            text = "Alertas",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )

                        if (pendingSummary.conflictCount > 0) {
                            val confMsg = if (pendingSummary.conflictCount == 1) {
                                "1 venda offline com conflito — revise na fila"
                            } else {
                                "${pendingSummary.conflictCount} vendas offline com conflito — revise na fila"
                            }
                            WarmAlertCard(
                                icon = Icons.Default.Warning,
                                title = "Conflito na Sincronização",
                                message = confMsg,
                                containerColor = ErrorContainerWarm,
                                accentColor = ErrorTerracotta,
                                actionLabel = "Revisar",
                                onAction = { navController.navigate(Screen.VendasPendentes.route) }
                            )
                        }

                        if (pendingSummary.syncableCount > 0) {
                            val pendMsg = if (pendingSummary.syncableCount == 1) {
                                "1 venda aguardando sincronização"
                            } else {
                                "${pendingSummary.syncableCount} vendas aguardando sincronização"
                            }
                            WarmAlertCard(
                                icon = Icons.Default.Sync,
                                title = "Vendas Offline",
                                message = pendMsg,
                                containerColor = InfoBlueContainer,
                                accentColor = InfoBlue,
                                actionLabel = "Ver Fila",
                                onAction = { navController.navigate(Screen.VendasPendentes.route) }
                            )
                        }

                        if (data.fiados.isNotEmpty()) {
                            val totalFiado = data.fiados.sumOf { it.valorOriginal }
                            WarmAlertCard(
                                icon = Icons.Default.Warning,
                                title = "Fiados Pendentes",
                                message = "${data.fiados.size} fiado(s) • ${FormatUtils.formatarMoeda(totalFiado)}",
                                containerColor = WarningContainer,
                                accentColor = WarningAmber,
                                actionColor = OnWarningContainer,
                                actionLabel = "Ver Fiados",
                                onAction = { navController.navigate(Screen.Fiados.route) }
                            )
                        }

                        if (data.estoqueBaixoCount > 0) {
                            val estoqueMsg = if (data.estoqueBaixoCount == 1) {
                                "1 artesanato com estoque crítico"
                            } else {
                                "${data.estoqueBaixoCount} artesanatos com estoque crítico"
                            }
                            WarmAlertCard(
                                icon = Icons.Default.Warning,
                                title = "Estoque Baixo",
                                message = estoqueMsg,
                                containerColor = ErrorContainerWarm,
                                accentColor = ErrorTerracotta,
                                actionLabel = "Ver Estoque",
                                onAction = { navController.navigate(Screen.ArtesanatoListagem.route) }
                            )
                        }
                    }

                    Text(
                        text = "Resumo do Mês",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        border = BorderStroke(1.dp, WarmOutline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SummaryRow("Bazares", FormatUtils.formatarMoeda(data.consolidado.totalBazar))
                            SummaryRow("Vendas Avulsas", FormatUtils.formatarMoeda(data.consolidado.totalVendaAvulsa))
                            SummaryRow("Doações Financeiras", FormatUtils.formatarMoeda(data.consolidado.totalDoacao))
                            Spacer(Modifier.height(4.dp))
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(WarmOutline)
                            )
                            Spacer(Modifier.height(4.dp))
                            SummaryRow(
                                "Total Geral",
                                FormatUtils.formatarMoeda(data.consolidado.totalGeral),
                                bold = true
                            )
                        }
                    }
                }
            }
            is HomeUiState.Error -> {
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    WarmAlertCard(
                        icon = if (state.isOffline) Icons.Default.WifiOff else Icons.Default.Warning,
                        title = if (state.isOffline) "Modo Offline Ativo" else "Erro ao carregar dados",
                        message = if (state.isOffline) {
                            "Você pode continuar vendendo no PDV normalmente usando o catálogo local."
                        } else {
                            state.message
                        },
                        containerColor = if (state.isOffline) WarningContainer else ErrorContainerWarm,
                        accentColor = if (state.isOffline) WarningAmber else ErrorTerracotta
                    )

                    if (pendingSummary.totalCount > 0) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = InfoBlueContainer),
                            border = BorderStroke(1.dp, InfoBlue)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (pendingSummary.totalCount == 1) {
                                        "1 venda aguardando envio"
                                    } else {
                                        "${pendingSummary.totalCount} vendas aguardando envio"
                                    },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnInfoBlueContainer
                                )
                                Text(
                                    text = "Envio automático ao reconectar com o servidor.",
                                    fontSize = 12.sp,
                                    color = OnInfoBlueContainer
                                )
                                Button(
                                    onClick = { navController.navigate(Screen.VendasPendentes.route) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = InfoBlue,
                                        contentColor = White
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Ver fila de vendas (${pendingSummary.totalCount})")
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { navController.navigate(Screen.BazarListagem.route) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrownPrimary,
                            contentColor = White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text("Bazares (PDV Offline)", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = { navController.navigate(Screen.VendaAvulsa.route) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, WarmOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Venda Rápida (Offline)", color = TextPrimary)
                    }

                    if (pendingSummary.totalCount == 0) {
                        OutlinedButton(
                            onClick = { navController.navigate(Screen.VendasPendentes.route) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WarmOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text("Vendas Pendentes (0)", color = TextPrimary)
                        }
                    }

                    TextButton(
                        onClick = { viewModel.carregarDados() },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Tentar novamente", color = BrownPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryContainerWarm),
        border = BorderStroke(1.dp, WarmOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = BrownPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) TextPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}
