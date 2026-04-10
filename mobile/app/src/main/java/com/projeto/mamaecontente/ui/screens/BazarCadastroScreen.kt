package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.ui.components.AppLogo
import com.projeto.mamaecontente.ui.components.CustomTextField
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.PrimaryButton
import com.projeto.mamaecontente.ui.viewmodel.BazarUiState
import com.projeto.mamaecontente.ui.viewmodel.BazarViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun BazarCadastroScreen(
    navController: NavController,
    eventoId: Long? = null,
    viewModel: BazarViewModel = hiltViewModel()
) {
    var nome by remember { mutableStateOf("") }
    var local by remember { mutableStateOf("") }
    var dataInicio by remember { mutableStateOf(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)) }
    var status by remember { mutableStateOf(com.projeto.mamaecontente.domain.model.StatusEventoBazar.AGENDADO) }

    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEditMode = eventoId != null

    LaunchedEffect(eventoId) {
        if (isEditMode) {
            viewModel.getEventoById(eventoId!!)
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is BazarUiState.SuccessItem) {
            val item = (uiState as BazarUiState.SuccessItem).evento
            nome = item.nome
            local = item.local ?: ""
            dataInicio = item.dataInicio
            status = item.status
        }
        if (uiState is BazarUiState.SuccessSave) {
            navController.popBackStack()
            viewModel.resetState()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(title = if (isEditMode) "Editar Evento" else "Novo Evento", navController = navController)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppLogo(modifier = Modifier.height(100.dp).padding(bottom = 24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    CustomTextField(
                        value = nome,
                        onValueChange = { nome = it },
                        label = "Nome do Evento (ex: Bazar de Natal)"
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    CustomTextField(
                        value = local,
                        onValueChange = { local = it },
                        label = "Local / Endereço"
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    CustomTextField(
                        value = dataInicio,
                        onValueChange = { dataInicio = it },
                        label = "Data e Hora de Início (ISO)"
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (uiState is BazarUiState.Loading) {
                CircularProgressIndicator()
            } else {
                PrimaryButton(
                    text = if (isEditMode) "Salvar Alterações" else "Criar Evento",
                    onClick = {
                        val evento = EventoBazar(
                            id = eventoId,
                            nome = nome,
                            local = local,
                            dataInicio = dataInicio,
                            status = status
                        )
                        if (isEditMode) {
                            viewModel.updateEvento(eventoId!!, evento)
                        } else {
                            viewModel.createEvento(evento)
                        }
                    },
                    enabled = nome.isNotBlank() && dataInicio.isNotBlank()
                )
            }
        }
    }
}
