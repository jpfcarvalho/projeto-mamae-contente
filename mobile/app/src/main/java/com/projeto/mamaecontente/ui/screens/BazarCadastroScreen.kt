package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.domain.model.StatusEventoBazar
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.WarmBottomActionBar
import com.projeto.mamaecontente.ui.components.WarmLabeledTextField
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.viewmodel.BazarEvent
import com.projeto.mamaecontente.ui.viewmodel.BazarUiState
import com.projeto.mamaecontente.ui.viewmodel.BazarViewModel
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BazarCadastroScreen(
    navController: NavController,
    eventoId: Long? = null,
    viewModel: BazarViewModel = hiltViewModel()
) {
    var nome by remember { mutableStateOf("") }
    var local by remember { mutableStateOf("") }
    var dataInicio by remember { mutableStateOf(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)) }
    var status by remember { mutableStateOf(StatusEventoBazar.AGENDADO) }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )

    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEditMode = eventoId != null

    val displayFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy • HH:mm") }
    val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    LaunchedEffect(eventoId) {
        if (eventoId != null) {
            viewModel.getEventoById(eventoId)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is BazarEvent.SuccessItem -> {
                    val item = event.evento
                    nome = item.nome
                    local = item.local ?: ""
                    dataInicio = item.dataInicio
                    status = item.status
                }
                is BazarEvent.SuccessSave -> {
                    navController.popBackStack()
                }
                is BazarEvent.Error -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = if (isEditMode) "Editar Bazar" else "Novo Bazar",
                navController = navController
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (uiState !is BazarUiState.Loading) {
                WarmBottomActionBar(
                    text = if (isEditMode) "Salvar Alterações" else "Criar Bazar",
                    enabled = nome.isNotBlank() && dataInicio.isNotBlank(),
                    onClick = {
                        val evento = EventoBazar(
                            id = eventoId,
                            nome = nome.trim(),
                            local = local.trim(),
                            dataInicio = dataInicio,
                            status = status
                        )
                        if (isEditMode && eventoId != null) {
                            viewModel.updateEvento(eventoId, evento)
                        } else {
                            viewModel.createEvento(evento)
                        }
                    }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            WarmLabeledTextField(
                label = "Nome do evento *",
                value = nome,
                onValueChange = { nome = it },
                placeholder = "Ex: Bazar de Outono 2027"
            )

            val dataExibida = remember(dataInicio) {
                try {
                    LocalDateTime.parse(dataInicio, isoFormatter).format(displayFormatter)
                } catch (_: Exception) {
                    dataInicio.replace("T", " ")
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                WarmLabeledTextField(
                    label = "Data de início *",
                    value = dataExibida,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = BrownPrimary)
                    }
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Selecionar data de início"
                        ) { showDatePicker = true }
                )
            }

            WarmLabeledTextField(
                label = "Local / Observações",
                value = local,
                onValueChange = { local = it },
                placeholder = "Ex: Salão Paroquial • 09h às 17h",
                singleLine = false
            )

            if (uiState is BazarUiState.Loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val selectedDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime()
                        dataInicio = selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    }
                    showDatePicker = false
                }) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
