package com.projeto.mamaecontente.ui.screens.moduleselection

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projeto.mamaecontente.auth.AuthManager
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.CardBackground
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.SecondaryContainerWarm
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White

data class ModuleOption(
    val label: String,
    val description: String,
    val badge: String,
    val containerColor: Color,
    val icon: ImageVector,
    val route: String,
    val requiredRole: String
)

@Composable
fun ModuleSelectionScreen(
    onNavigateToModule: (String) -> Unit,
    onLogout: () -> Unit
) {
    val modules = listOf(
        ModuleOption(
            label = "Módulo Comercial",
            description = "Bazares, PDV offline, estoque e caixa",
            badge = "PDV Offline",
            containerColor = PrimaryContainerWarm,
            icon = Icons.Default.AccountBalance,
            route = "comercial",
            requiredRole = "COMERCIAL"
        ),
        ModuleOption(
            label = "Módulo ONG",
            description = "Doações, cadastro de gestantes e kits",
            badge = "Enxovais",
            containerColor = SecondaryContainerWarm,
            icon = Icons.Default.VolunteerActivism,
            route = "ong",
            requiredRole = "ONG"
        ),
        ModuleOption(
            label = "Administração",
            description = "Voluntárias, sessões, perfis e auditoria",
            badge = "Governança",
            containerColor = CardBackground,
            icon = Icons.Default.AdminPanelSettings,
            route = "admin",
            requiredRole = "ADMIN"
        )
    )

    val visibleModules = modules.filter { AuthManager.hasRole(it.requiredRole) }
    val displayName = AuthManager.getDisplayName()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Text(
                text = if (!displayName.isNullOrBlank()) "Olá, $displayName" else "Mamãe Contente",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = BrownPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Escolha o módulo que deseja acessar agora",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                visibleModules.forEach { module ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToModule(module.route) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = module.containerColor),
                        border = BorderStroke(1.dp, WarmOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = White,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = module.icon,
                                    contentDescription = null,
                                    tint = BrownPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = module.label,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusPill(
                                        text = module.badge,
                                        containerColor = White,
                                        contentColor = BrownPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = module.description,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedButton(
                onClick = onLogout,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, WarmOutline),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = "Sair da conta",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
