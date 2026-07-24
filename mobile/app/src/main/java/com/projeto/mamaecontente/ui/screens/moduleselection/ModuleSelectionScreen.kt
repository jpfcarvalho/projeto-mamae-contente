package com.projeto.mamaecontente.ui.screens.moduleselection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.projeto.mamaecontente.auth.AuthManager

data class ModuleOption(
    val label: String,
    val description: String,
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
            "Módulo Comercial",
            "Bazar, vendas, caixa e artesanato",
            Icons.Default.AccountBalance,
            "comercial",
            "COMERCIAL"
        ),
        ModuleOption(
            "Módulo ONG",
            "Doações, gestantes e kits",
            Icons.Default.VolunteerActivism,
            "ong",
            "ONG"
        ),
        ModuleOption(
            "Administração",
            "Gerenciar voluntários e permissões",
            Icons.Default.AdminPanelSettings,
            "admin",
            "ADMIN"
        )
    )

    val visibleModules = modules.filter { AuthManager.hasRole(it.requiredRole) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Mamãe Contente",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Selecione um módulo",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        visibleModules.forEach { module ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { onNavigateToModule(module.route) },
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        module.icon,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            module.label,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            module.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = onLogout) {
            Text("Sair")
        }
    }
}
