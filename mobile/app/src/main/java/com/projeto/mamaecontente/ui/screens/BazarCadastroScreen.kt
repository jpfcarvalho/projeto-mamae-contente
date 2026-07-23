package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.domain.model.EventoBazar
import com.projeto.mamaecontente.ui.components.AppLogo
import com.projeto.mamaecontente.ui.components.CustomTextField
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.PrimaryButton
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
    var status by remember { mutableStateOf(com.projeto.mamaecontente.domain.model.StatusEventoBazar.AGENDADO) }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )

    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEditMode = eventoId != null

    val displayFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm") }
    val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    LaunchedEffect(eventoId) {
        if (isEditMode) {
            viewModel.getEventoById(eventoId!!)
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
                    
                    Column(modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }) {
                        Text(text = "Data de Início", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = try { 
                                LocalDateTime.parse(dataInicio, isoFormatter).format(displayFormatter) 
                            } catch (e: Exception) { 
                                dataInicio.replace("T", " ") 
                            },
                            onValueChange = { },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = false,
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledContainerColor = MaterialTheme.colorScheme.background,
                                disabledBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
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
