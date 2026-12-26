package com.projeto.mamaecontente.ui.screens.admin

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.RolePreset
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.InfoBlueContainer
import com.projeto.mamaecontente.ui.theme.OnInfoBlueContainer
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.SurfaceVariantWarm
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.AdminRolePresetsViewModel

@Composable
fun AdminPermissionsListScreen(
    navController: NavController,
    viewModel: AdminRolePresetsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadPresets()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { DefaultTopAppBar(title = "Perfis de Acesso", navController = navController) }
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    WarmEmptyState(
                        icon = Icons.Default.Warning,
                        title = "Erro ao carregar perfis",
                        message = uiState.error ?: "Falha inesperada.",
                        actionLabel = "Tentar novamente",
                        onAction = { viewModel.loadPresets() }
                    )
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = InfoBlueContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Perfis traduzem as roles do Keycloak para linguagem simples da equipe.",
                            color = OnInfoBlueContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    uiState.presets.forEach { preset ->
                        val isSelected = uiState.selectedPreset?.code == preset.code
                        PresetCard(
                            preset = preset,
                            selected = isSelected,
                            onClick = { viewModel.selectPreset(preset.code) }
                        )
                    }

                    uiState.selectedPreset?.let { selected ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            border = BorderStroke(1.dp, WarmOutline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Permissões em ${selected.nome}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrownPrimary
                                )
                                selected.permissoesAmigaveis.forEach { perm ->
                                    Text(
                                        text = "[OK] $perm",
                                        fontSize = 12.sp,
                                        color = SuccessGreen
                                    )
                                }
                                selected.permissoesBloqueadas.forEach { blocked ->
                                    Text(
                                        text = "[--] $blocked",
                                        fontSize = 12.sp,
                                        color = TextMutedBrown
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun PresetCard(
    preset: RolePreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val countLabel = if (preset.usuariosCount == 1) "1 usuária" else "${preset.usuariosCount} usuárias"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) PrimaryContainerWarm else White
        ),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) BrownPrimary else WarmOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = preset.nome,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                StatusPill(
                    text = countLabel,
                    containerColor = if (selected) BrownPrimary else SurfaceVariantWarm,
                    contentColor = if (selected) White else TextMutedBrown
                )
            }
            Text(
                text = preset.descricao,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
