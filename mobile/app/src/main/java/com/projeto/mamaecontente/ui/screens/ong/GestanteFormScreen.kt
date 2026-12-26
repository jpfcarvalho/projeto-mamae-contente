package com.projeto.mamaecontente.ui.screens.ong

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.StatusPill
import com.projeto.mamaecontente.ui.components.WarmEmptyState
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.InfoBlueContainer
import com.projeto.mamaecontente.ui.theme.OnInfoBlueContainer
import com.projeto.mamaecontente.ui.theme.SuccessContainer
import com.projeto.mamaecontente.ui.theme.SuccessGreen
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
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
                WarmEmptyState(
                    icon = Icons.Default.Favorite,
                    title = "Erro ao carregar gestante",
                    message = (uiState as GestanteFormUiState.Error).message,
                    actionLabel = "Tentar novamente",
                    onAction = { gestanteId?.let { viewModel.load(it) } }
                )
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                border = BorderStroke(1.dp, WarmOutline)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Dados da gestante",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )

                    OutlinedTextField(
                        value = nome,
                        onValueChange = { if (!isSaving) nome = it },
                        label = { Text("Nome completo") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = endereco,
                        onValueChange = { if (!isSaving) endereco = it },
                        label = { Text("Endereço") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = contato,
                        onValueChange = { if (!isSaving) contato = it },
                        label = { Text("Telefone / WhatsApp") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = FormatUtils.formatarDataSimples(dataPartoIso),
                            onValueChange = {},
                            readOnly = true,
                            enabled = !isSaving,
                            label = { Text("Data Prevista do Parto") },
                            placeholder = { Text("Selecionar data (dd/MM/aaaa)") },
                            trailingIcon = {
                                Icon(Icons.Default.DateRange, contentDescription = null, tint = BrownPrimary)
                            },
                            shape = RoundedCornerShape(12.dp),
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

                    OutlinedTextField(
                        value = observacoes,
                        onValueChange = { if (!isSaving) observacoes = it },
                        label = { Text("Observações") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (isEditing) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = BorderStroke(1.dp, WarmOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Histórico de Kits (${kitsDaGestante.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        if (kitsDaGestante.isEmpty()) {
                            Text(
                                text = "Nenhum kit vinculado a esta gestante.",
                                fontSize = 13.sp,
                                color = TextMutedBrown
                            )
                        } else {
                            kitsDaGestante.forEach { kit ->
                                val isEntregue = kit.status == "ENTREGUE"
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !isSaving) {
                                            navController.navigate("${Screen.KitDetail.route}/${kit.id}")
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.background,
                                    border = BorderStroke(1.dp, WarmOutline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Kit #${kit.id}",
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = if (kit.itens.size == 1) "1 item" else "${kit.itens.size} itens",
                                                fontSize = 12.sp,
                                                color = TextMutedBrown
                                            )
                                        }
                                        StatusPill(
                                            text = if (isEntregue) "Entregue" else "Em montagem",
                                            containerColor = if (isEntregue) SuccessContainer else InfoBlueContainer,
                                            contentColor = if (isEntregue) SuccessGreen else OnInfoBlueContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isSaving) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Button(
                onClick = {
                    viewModel.save(gestanteId, nome.trim(), endereco.trim(), contato.trim(), dataPartoIso, observacoes.trim()) {
                        navController.popBackStack()
                    }
                },
                enabled = !isSaving && nome.isNotBlank() && dataPartoIso.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(
                    text = if (isEditing) "Salvar Alterações" else "Cadastrar Gestante",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (isEditing) {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ErrorTerracotta),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        text = "Excluir Gestante",
                        color = if (isSaving) TextMutedBrown else ErrorTerracotta,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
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
                    }) { Text("Excluir", color = ErrorTerracotta) }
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
