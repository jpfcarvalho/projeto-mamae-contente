package com.projeto.mamaecontente.ui.screens.admin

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.allRoleGroups
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.AdminPermissionsUiState
import com.projeto.mamaecontente.ui.viewmodel.AdminPermissionsViewModel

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
                title = "Permissões do Voluntário",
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
                    WarmEmptyState(
                        icon = Icons.Default.Security,
                        title = "Erro ao carregar permissões",
                        message = (uiState as AdminPermissionsUiState.Error).message,
                        actionLabel = "Tentar novamente",
                        onAction = { viewModel.loadRoles(userId) }
                    )
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        allRoleGroups.forEach { group ->
                            item(key = group.group) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = White),
                                    border = BorderStroke(1.dp, WarmOutline)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = group.group,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrownPrimary
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = group.groupDescription,
                                            fontSize = 12.sp,
                                            color = TextMutedBrown
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        group.roles.forEach { role ->
                                            val isChecked = selected.contains(role.key)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .toggleable(
                                                        value = isChecked,
                                                        role = Role.Checkbox,
                                                        onValueChange = { checked ->
                                                            if (checked) {
                                                                if (!selected.contains(role.key)) selected.add(role.key)
                                                            } else {
                                                                selected.remove(role.key)
                                                            }
                                                        }
                                                    ),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Checkbox(
                                                    checked = isChecked,
                                                    onCheckedChange = null
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = role.displayName,
                                                    fontSize = 14.sp,
                                                    color = TextPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (uiState is AdminPermissionsUiState.Saving) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    Button(
                        onClick = { viewModel.saveRoles(selected.toList()) { navController.popBackStack() } },
                        enabled = uiState !is AdminPermissionsUiState.Saving,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text("Salvar Permissões", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
