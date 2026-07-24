package com.projeto.mamaecontente.ui.screens.admin

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.PrimaryButton
import com.projeto.mamaecontente.ui.viewmodel.AdminPermissionsUiState
import com.projeto.mamaecontente.ui.viewmodel.AdminPermissionsViewModel

data class RoleGroup(val group: String, val roles: List<String>)

val allRoleGroups = listOf(
    RoleGroup("Comercial", listOf(
        "COMERCIAL", "COMERCIAL_VENDA_EXCLUIR", "COMERCIAL_CAIXA_VISUALIZAR",
        "COMERCIAL_CAIXA_LANCAR", "COMERCIAL_FIADO_CADASTRAR",
        "COMERCIAL_ARTESANATO_VISUALIZAR", "COMERCIAL_ARTESANATO_CADASTRAR",
        "COMERCIAL_ARTESANATO_EXCLUIR", "COMERCIAL_DOACAO_FINANCEIRA_EXCLUIR",
        "COMERCIAL_BAZAR_VISUALIZAR", "COMERCIAL_BAZAR_CADASTRAR",
        "COMERCIAL_BAZAR_EXCLUIR", "COMERCIAL_PDV_REALIZAR",
        "COMERCIAL_VENDA_AVULSA_REALIZAR", "COMERCIAL_VENDA_VISUALIZAR"
    )),
    RoleGroup("ONG", listOf(
        "ONG", "ONG_ITEMDOACAO_CADASTRAR", "ONG_ITEMDOACAO_EXCLUIR",
        "ONG_GESTANTE_CADASTRAR", "ONG_GESTANTE_EXCLUIR",
        "ONG_KIT_MONTAR", "ONG_KIT_ENTREGAR"
    )),
    RoleGroup("Administração", listOf("ADMIN"))
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AdminPermissionsScreen(
    navController: NavController,
    userId: String,
    viewModel: AdminPermissionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selected = remember { mutableStateListOf<String>() }

    LaunchedEffect(userId) {
        viewModel.loadRoles(userId)
    }

    LaunchedEffect(uiState) {
        if (uiState is AdminPermissionsUiState.Loaded) {
            val state = uiState as AdminPermissionsUiState.Loaded
            selected.clear()
            selected.addAll(state.selectedRoles)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = "Permissões",
                navController = navController
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is AdminPermissionsUiState.Loading -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is AdminPermissionsUiState.Error -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Text((uiState as AdminPermissionsUiState.Error).message, color = MaterialTheme.colorScheme.error)
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        allRoleGroups.forEach { group ->
                            item {
                                Spacer(Modifier.height(8.dp))
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = group.group,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        group.roles.forEach { role ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Checkbox(
                                                    checked = selected.contains(role),
                                                    onCheckedChange = { checked ->
                                                        if (checked) selected.add(role) else selected.remove(role)
                                                    }
                                                )
                                                Spacer(Modifier.padding(start = 8.dp))
                                                Text(role, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (uiState is AdminPermissionsUiState.Saving) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                    }

                    PrimaryButton(
                        text = "Salvar Permissões",
                        onClick = { viewModel.saveRoles(selected.toList()) { navController.popBackStack() } },
                        enabled = uiState !is AdminPermissionsUiState.Saving
                    )
                }
            }
        }
    }
}
