package com.projeto.mamaecontente.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.AuditEntry
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.WarmAlertCard
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.CardBackground
import com.projeto.mamaecontente.ui.theme.ErrorContainerWarm
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.InfoBlueContainer
import com.projeto.mamaecontente.ui.theme.OnInfoBlueContainer
import com.projeto.mamaecontente.ui.theme.OnWarningContainer
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SuccessContainer
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.WarningAmber
import com.projeto.mamaecontente.ui.theme.WarningContainer
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.AdminDashboardUiState
import com.projeto.mamaecontente.ui.viewmodel.AdminDashboardViewModel

@Composable
fun AdminDashboardScreen(
    navController: NavController,
    viewModel: AdminDashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadDashboard()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = "Administração",
                navController = navController,
                actions = {
                    IconButton(onClick = { viewModel.loadDashboard() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Atualizar painel"
                        )
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is AdminDashboardUiState.Loading -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is AdminDashboardUiState.Error -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    WarmEmptyState(
                        icon = Icons.Default.Warning,
                        title = "Não foi possível carregar o painel",
                        message = state.message,
                        actionLabel = "Tentar novamente",
                        onAction = { viewModel.loadDashboard() }
                    )
                }
            }
            is AdminDashboardUiState.Success -> {
                val dash = state.dashboard
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminKpiCard(
                            value = dash.voluntariasAtivas.toString(),
                            label = "Voluntárias",
                            containerColor = PrimaryContainerWarm,
                            valueColor = TextPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        AdminKpiCard(
                            value = dash.onlineAgora.toString(),
                            label = "Online agora",
                            containerColor = SuccessContainer,
                            valueColor = SuccessGreen,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        AdminKpiCard(
                            value = dash.acoesHoje.toString(),
                            label = "Ações hoje",
                            containerColor = CardBackground,
                            valueColor = BrownPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    if (dash.contasInativas60Dias > 0) {
                        Text(
                            text = "Alertas de Governança",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        val plural = if (dash.contasInativas60Dias == 1) {
                            "1 conta sem login há 60+ dias"
                        } else {
                            "${dash.contasInativas60Dias} contas sem login há 60+ dias"
                        }
                        WarmAlertCard(
                            icon = Icons.Default.Warning,
                            title = plural,
                            message = "Recomendado revisar o acesso dessas voluntárias",
                            containerColor = WarningContainer,
                            accentColor = WarningAmber,
                            actionColor = OnWarningContainer,
                            actionLabel = "Revisar",
                            onAction = { navController.navigate(Screen.AdminUserList.route) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Atividade Recente (_aud)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Ver tudo >",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrownPrimary,
                            modifier = Modifier
                                .clickable { navController.navigate(Screen.AdminAudit.route) }
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                        )
                    }

                    if (dash.atividadeRecente.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            border = BorderStroke(1.dp, WarmOutline)
                        ) {
                            WarmEmptyState(
                                icon = Icons.Default.History,
                                title = "Nenhuma atividade recente",
                                message = "Alterações de vendas, estoque, ONG e acessos aparecerão aqui."
                            )
                        }
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            border = BorderStroke(1.dp, WarmOutline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                dash.atividadeRecente.forEachIndexed { idx, entry ->
                                    AuditCompactRow(entry)
                                    if (idx < dash.atividadeRecente.lastIndex) {
                                        HorizontalDivider(color = WarmOutline.copy(alpha = 0.6f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    value: String,
    label: String,
    containerColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, WarmOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AuditCompactRow(entry: AuditEntry) {
    val (bg, fg) = auditActionColors(entry.acao)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(text = entry.acao, containerColor = bg, contentColor = fg)
            Spacer(Modifier.width(8.dp))
            Text(
                text = entry.autorNome.ifBlank { entry.autorUsername },
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatAuditShortTime(entry.ocorridoEm),
                fontSize = 11.sp,
                color = TextMutedBrown
            )
        }
        Text(
            text = "${entry.titulo} • ${entry.resumoDiff}",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

internal fun auditActionColors(acao: String): Pair<Color, Color> = when (acao.uppercase()) {
    "CRIOU" -> SuccessContainer to SuccessGreen
    "EDITOU" -> InfoBlueContainer to OnInfoBlueContainer
    "REVOGOU", "EXCLUIU" -> ErrorContainerWarm to ErrorTerracotta
    else -> PrimaryContainerWarm to BrownPrimary
}

internal fun formatAuditShortTime(isoDateTime: String?): String {
    if (isoDateTime.isNullOrBlank()) return ""
    // Expected ISO like "2026-12-25T14:22:00"
    val parts = isoDateTime.split("T")
    if (parts.size < 2) return isoDateTime
    val dateParts = parts[0].split("-")
    val timePart = parts[1].take(5)
    return if (dateParts.size == 3) {
        "${dateParts[2]}/${dateParts[1]} $timePart"
    } else {
        timePart
    }
}
