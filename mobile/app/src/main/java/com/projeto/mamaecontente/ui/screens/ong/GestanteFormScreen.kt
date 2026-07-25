package com.projeto.mamaecontente.ui.screens.ong

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.components.AppLogo
import com.projeto.mamaecontente.ui.components.CustomTextField
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.PrimaryButton
import com.projeto.mamaecontente.ui.viewmodel.GestanteFormUiState
import com.projeto.mamaecontente.ui.viewmodel.GestanteFormViewModel

@Composable
fun GestanteFormScreen(
    navController: NavController,
    gestanteId: Long? = null,
    viewModel: GestanteFormViewModel = hiltViewModel()
) {
    var nome by remember { mutableStateOf("") }
    var endereco by remember { mutableStateOf("") }
    var contato by remember { mutableStateOf("") }
    var dataParto by remember { mutableStateOf("") }
    var observacoes by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEditing = gestanteId != null

    LaunchedEffect(gestanteId) {
        if (gestanteId != null) viewModel.load(gestanteId)
    }

    LaunchedEffect(uiState) {
        if (uiState is GestanteFormUiState.Loaded) {
            val g = (uiState as GestanteFormUiState.Loaded).gestante
            nome = g.nome; endereco = g.endereco ?: ""; contato = g.contato ?: ""
            dataParto = g.dataPrevistaParto; observacoes = g.observacoes ?: ""
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = if (isEditing) "Editar Gestante" else "Nova Gestante",
                navController = navController
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppLogo(modifier = Modifier.height(100.dp).padding(bottom = 24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    CustomTextField(value = nome, onValueChange = { nome = it }, label = "Nome")
                    Spacer(modifier = Modifier.height(16.dp))
                    CustomTextField(value = endereco, onValueChange = { endereco = it }, label = "Endereço")
                    Spacer(modifier = Modifier.height(16.dp))
                    CustomTextField(value = contato, onValueChange = { contato = it }, label = "Contato")
                    Spacer(modifier = Modifier.height(16.dp))
                    CustomTextField(value = dataParto, onValueChange = { dataParto = it }, label = "Data Prevista Parto (YYYY-MM-DD)")
                    Spacer(modifier = Modifier.height(16.dp))
                    CustomTextField(value = observacoes, onValueChange = { observacoes = it }, label = "Observações")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (uiState is GestanteFormUiState.Saving) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
            }

            PrimaryButton(
                text = if (isEditing) "Salvar Alterações" else "Salvar",
                onClick = { viewModel.save(gestanteId, nome, endereco, contato, dataParto, observacoes) {
                    navController.popBackStack()
                }},
                enabled = nome.isNotBlank() && dataParto.isNotBlank()
            )

            if (isEditing) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Excluir Gestante", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Excluir Gestante") },
            text = { Text("Tem certeza que deseja excluir esta gestante? Esta ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    gestanteId?.let { viewModel.deletar(it) { navController.popBackStack() } }
                    showDeleteDialog = false
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
