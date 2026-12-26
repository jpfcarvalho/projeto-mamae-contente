package com.projeto.mamaecontente.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.WarmBottomActionBar
import com.projeto.mamaecontente.ui.components.WarmLabeledTextField
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.PrimaryContainerWarm
import com.projeto.mamaecontente.ui.theme.TextMutedBrown
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.AdminUserFormUiState
import com.projeto.mamaecontente.ui.viewmodel.AdminUserFormViewModel

private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

@Composable
fun AdminUserFormScreen(
    navController: NavController,
    userId: String? = null,
    viewModel: AdminUserFormViewModel = hiltViewModel()
) {
    var nome by rememberSaveable { mutableStateOf("") }
    var sobrenome by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedPresetKey by rememberSaveable { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var confirmPasswordError by remember { mutableStateOf(false) }
    var showResetPasswordDialog by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()
    val presets by viewModel.presets.collectAsState()
    val presetsError by viewModel.presetsError.collectAsState()
    val hasPendingCreatedUser by viewModel.hasPendingCreatedUser.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEditing = userId != null
    val isSaving = uiState is AdminUserFormUiState.Saving
    val inputsEditable = !isSaving && !hasPendingCreatedUser

    LaunchedEffect(userId) {
        if (userId != null) viewModel.loadUser(userId)
    }

    LaunchedEffect(uiState) {
        if (uiState is AdminUserFormUiState.Loaded) {
            val state = uiState as AdminUserFormUiState.Loaded
            nome = state.nome
            sobrenome = state.sobrenome
            email = state.email
        }
        if (uiState is AdminUserFormUiState.Error) {
            snackbarHostState.showSnackbar((uiState as AdminUserFormUiState.Error).message)
        }
    }

    val selectedPreset = presets.firstOrNull { it.code == selectedPresetKey }
    val isFormValid = nome.isNotBlank() &&
        email.isNotBlank() &&
        email.matches(EMAIL_REGEX) &&
        (isEditing || (username.isNotBlank() && password.isNotBlank() && password == confirmPassword && selectedPreset != null))
    val canSubmit = if (hasPendingCreatedUser) selectedPreset != null else isFormValid

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = if (isEditing) "Editar Voluntário" else "Novo Voluntário",
                navController = navController
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            WarmBottomActionBar(
                text = when {
                    isEditing -> "Salvar Alterações"
                    hasPendingCreatedUser -> "Reaplicar Perfil de Acesso"
                    else -> "Criar Voluntário"
                },
                enabled = canSubmit && !isSaving,
                onClick = {
                    val presetRoles = selectedPreset?.roles.orEmpty()
                    viewModel.saveUser(
                        nome = nome.trim(),
                        sobrenome = sobrenome.trim(),
                        email = email.trim(),
                        username = username.trim(),
                        password = password,
                        presetRoles = presetRoles
                    ) { navController.popBackStack() }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (hasPendingCreatedUser) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PrimaryContainerWarm,
                    border = BorderStroke(1.dp, BrownPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "A conta já foi criada. Selecione o perfil de acesso abaixo e toque em \"Reaplicar Perfil de Acesso\" para concluir.",
                        fontSize = 12.sp,
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WarmLabeledTextField(
                    label = "Nome *",
                    value = nome,
                    onValueChange = { nome = it },
                    placeholder = "Ex: Beatriz",
                    enabled = inputsEditable,
                    modifier = Modifier.weight(1f)
                )
                WarmLabeledTextField(
                    label = "Sobrenome",
                    value = sobrenome,
                    onValueChange = { sobrenome = it },
                    placeholder = "Ex: Almeida",
                    enabled = inputsEditable,
                    modifier = Modifier.weight(1f)
                )
            }

            WarmLabeledTextField(
                label = "E-mail de acesso *",
                value = email,
                onValueChange = {
                    email = it
                    emailError = it.isNotBlank() && !it.matches(EMAIL_REGEX)
                },
                placeholder = "beatriz@mamaecontente.org",
                enabled = inputsEditable,
                isError = emailError,
                errorMessage = if (emailError) "E-mail inválido" else null
            )

            if (!isEditing) {
                WarmLabeledTextField(
                    label = "Usuário de login *",
                    value = username,
                    onValueChange = { username = it },
                    placeholder = "beatriz.almeida",
                    enabled = inputsEditable
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    WarmLabeledTextField(
                        label = "Senha temporária *",
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = it.isNotBlank() && confirmPassword.isNotBlank() && it != confirmPassword
                            confirmPasswordError = confirmPassword.isNotBlank() && it != confirmPassword
                        },
                        enabled = inputsEditable,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = passwordError,
                        errorMessage = if (passwordError) "Senhas não conferem" else null,
                        modifier = Modifier.weight(1f)
                    )
                    WarmLabeledTextField(
                        label = "Confirmar senha *",
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            confirmPasswordError = it.isNotBlank() && password != it
                            passwordError = password.isNotBlank() && password != it
                        },
                        enabled = inputsEditable,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = confirmPasswordError,
                        errorMessage = if (confirmPasswordError) "Senhas não conferem" else null,
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(
                    modifier = Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Perfil de Acesso (Preset) *",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    if (presetsError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = White,
                            border = BorderStroke(1.dp, ErrorTerracotta),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = presetsError.orEmpty(),
                                    fontSize = 12.sp,
                                    color = ErrorTerracotta,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { viewModel.loadPresets() },
                                    enabled = !isSaving
                                ) {
                                    Text("Tentar novamente", color = BrownPrimary)
                                }
                            }
                        }
                    } else if (presets.isEmpty()) {
                        Text(
                            text = "Carregando perfis de acesso...",
                            fontSize = 12.sp,
                            color = TextMutedBrown
                        )
                    } else {
                        presets.forEach { preset ->
                            val isSelected = selectedPresetKey == preset.code
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = isSelected,
                                        enabled = !isSaving,
                                        role = Role.RadioButton,
                                        onClick = { selectedPresetKey = preset.code }
                                    ),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) PrimaryContainerWarm else White,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) BrownPrimary else WarmOutline
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.nome,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = preset.descricao,
                                            fontSize = 12.sp,
                                            color = TextMutedBrown
                                        )
                                    }
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = null,
                                        enabled = !isSaving
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (uiState is AdminUserFormUiState.Saving) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (isEditing) {
                OutlinedButton(
                    onClick = { navController.navigate("${Screen.AdminPermissions.route}/$userId") },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BrownPrimary),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Gerenciar Permissões", color = BrownPrimary, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { showResetPasswordDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, WarmOutline),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Redefinir Senha", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ErrorTerracotta),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Excluir Voluntário", color = ErrorTerracotta, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Excluir Voluntário") },
            text = { Text("Tem certeza que deseja excluir este voluntário? Esta ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteUser { navController.popBackStack() }
                    showDeleteDialog = false
                }) { Text("Excluir", color = ErrorTerracotta) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showResetPasswordDialog) {
        var newPassword by remember { mutableStateOf("") }
        var newConfirm by remember { mutableStateOf("") }
        var mismatchError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showResetPasswordDialog = false },
            title = { Text("Redefinir Senha") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    WarmLabeledTextField(
                        label = "Nova Senha",
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            mismatchError = newConfirm.isNotBlank() && it != newConfirm
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        isError = mismatchError,
                        errorMessage = if (mismatchError) "Senhas não conferem" else null
                    )
                    WarmLabeledTextField(
                        label = "Confirmar Senha",
                        value = newConfirm,
                        onValueChange = {
                            newConfirm = it
                            mismatchError = newPassword.isNotBlank() && it != newPassword
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        isError = mismatchError,
                        errorMessage = if (mismatchError) "Senhas não conferem" else null
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetPassword(newPassword) {
                            showResetPasswordDialog = false
                        }
                    },
                    enabled = newPassword.isNotBlank() && newPassword == newConfirm
                ) { Text("Redefinir") }
            },
            dismissButton = {
                TextButton(onClick = { showResetPasswordDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
