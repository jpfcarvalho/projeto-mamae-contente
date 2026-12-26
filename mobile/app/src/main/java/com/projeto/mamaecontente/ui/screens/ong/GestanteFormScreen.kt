package com.projeto.mamaecontente.ui.screens.ong

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.AppLogo
import com.projeto.mamaecontente.ui.components.CustomTextField
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.PrimaryButton
import com.projeto.mamaecontente.ui.viewmodel.GestanteFormUiState
import com.projeto.mamaecontente.ui.viewmodel.GestanteFormViewModel
import com.projeto.mamaecontente.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestanteFormScreen(
    navController: NavController,
    gestanteId: Long? = null,
    viewModel: GestanteFormViewModel = hiltViewModel()
) {
    var nome by rememberSaveable(gestanteId) { mutableStateOf("") }
    var endereco by rememberSaveable(gestanteId) { mutableStateOf("") }
    var contato by rememberSaveable(gestanteId) { mutableStateOf("") }
    var dataPartoIso by rememberSaveable(gestanteId) { mutableStateOf("") }
    var observacoes by rememberSaveable(gestanteId) { mutableStateOf("") }
    var hasLoadedInitialData by rememberSaveable(gestanteId) { mutableStateOf(gestanteId == null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()
    val kitsDaGestante by viewModel.kitsDaGestante.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEditing = gestanteId != null
    val isSaving = uiState is GestanteFormUiState.Saving

    LaunchedEffect(gestanteId) {
        if (gestanteId != null && !hasLoadedInitialData) {
            viewModel.load(gestanteId)
        }
    }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is GestanteFormUiState.Loaded -> {
                if (!hasLoadedInitialData) {
                    val g = state.gestante
                    nome = g.nome
                    endereco = g.endereco ?: ""
                    contato = g.contato ?: ""
                    dataPartoIso = g.dataPrevistaParto
                    observacoes = g.observacoes ?: ""
                    hasLoadedInitialData = true
                }
            }
            is GestanteFormUiState.Error -> {
                if (hasLoadedInitialData) {
                    snackbarHostState.showSnackbar(state.message)
                }
            }
            else -> Unit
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
        if (isEditing && !hasLoadedInitialData && uiState is GestanteFormUiState.Loading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        if (isEditing && !hasLoadedInitialData && uiState is GestanteFormUiState.Error) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = (uiState as GestanteFormUiState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = { gestanteId?.let { viewModel.load(it) } }) {
                        Text("Tentar novamente")
                    }
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .imePadding()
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
                    CustomTextField(value = nome, onValueChange = { if (!isSaving) nome = it }, label = "Nome")
                    Spacer(modifier = Modifier.height(16.dp))
                    CustomTextField(value = endereco, onValueChange = { if (!isSaving) endereco = it }, label = "Endereço")
                    Spacer(modifier = Modifier.height(16.dp))
                    CustomTextField(value = contato, onValueChange = { if (!isSaving) contato = it }, label = "Contato")
                    Spacer(modifier = Modifier.height(16.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = FormatUtils.formatarDataSimples(dataPartoIso),
                            onValueChange = {},
                            readOnly = true,
                            enabled = !isSaving,
                            label = { Text("Data Prevista do Parto") },
                            placeholder = { Text("Selecionar data (dd/MM/aaaa)") },
                            trailingIcon = {
                                Icon(Icons.Default.DateRange, contentDescription = null)
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable(
                                    enabled = !isSaving,
                                    role = Role.Button,
                                    onClickLabel = "Selecionar data prevista do parto"
                                ) { showDatePicker = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    CustomTextField(value = observacoes, onValueChange = { if (!isSaving) observacoes = it }, label = "Observações")
                }
            }

            if (isEditing) {
                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Histórico de Kits (${kitsDaGestante.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (kitsDaGestante.isEmpty()) {
                            Text(
                                text = "Nenhum kit vinculado a esta gestante.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            kitsDaGestante.forEach { kit ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !isSaving) {
                                            navController.navigate("${Screen.KitDetail.route}/${kit.id}")
                                        },
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Kit #${kit.id}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            val qtdLabel = if (kit.itens.size == 1) "1 item" else "${kit.itens.size} itens"
                                            Text(
                                                text = qtdLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = kit.status,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (kit.status == "ENTREGUE") {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.tertiary
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isSaving) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
            }

            PrimaryButton(
                text = if (isEditing) "Salvar Alterações" else "Salvar",
                onClick = {
                    viewModel.save(gestanteId, nome, endereco, contato, dataPartoIso, observacoes) {
                        navController.popBackStack()
                    }
                },
                enabled = !isSaving && nome.isNotBlank() && dataPartoIso.isNotBlank()
            )

            if (isEditing) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        "Excluir Gestante",
                        color = if (isSaving) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = FormatUtils.isoDateToUtcMillis(dataPartoIso)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = datePickerState.selectedDateMillis != null,
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dataPartoIso = FormatUtils.millisToIsoDate(millis)
                        }
                        showDatePicker = false
                    }
                ) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteDialog) {
        val deleteMessage = if (kitsDaGestante.isNotEmpty()) {
            "Esta gestante possui ${kitsDaGestante.size} kit(s) vinculado(s). Remova os kits antes de excluir a gestante."
        } else {
            "Tem certeza que deseja excluir esta gestante? Esta ação não pode ser desfeita."
        }
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Excluir Gestante") },
            text = { Text(deleteMessage) },
            confirmButton = {
                if (kitsDaGestante.isEmpty()) {
                    TextButton(onClick = {
                        gestanteId?.let { viewModel.deletar(it) { navController.popBackStack() } }
                        showDeleteDialog = false
                    }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(if (kitsDaGestante.isNotEmpty()) "Entendi" else "Cancelar")
                }
            }
        )
    }
}
