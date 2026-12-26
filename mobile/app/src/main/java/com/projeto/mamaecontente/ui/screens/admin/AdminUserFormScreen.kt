package com.projeto.mamaecontente.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.theme.BrownPrimary
import com.projeto.mamaecontente.ui.theme.ErrorTerracotta
import com.projeto.mamaecontente.ui.theme.TextPrimary
import com.projeto.mamaecontente.ui.theme.WarmOutline
import com.projeto.mamaecontente.ui.theme.White
import com.projeto.mamaecontente.ui.viewmodel.AdminUserFormUiState
import com.projeto.mamaecontente.ui.viewmodel.AdminUserFormViewModel

@Composable
fun AdminUserFormScreen(
    navController: NavController,
    userId: String? = null,
    viewModel: AdminUserFormViewModel = hiltViewModel()
) {
    var nome by remember { mutableStateOf("") }
    var sobrenome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var confirmPasswordError by remember { mutableStateOf(false) }
    var showResetPasswordDialog by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEditing = userId != null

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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DefaultTopAppBar(
                title = if (isEditing) "Editar Voluntário" else "Novo Voluntário",
                navController = navController
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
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
                        text = "Dados do voluntário",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )

                    OutlinedTextField(
                        value = nome,
                        onValueChange = { nome = it },
                        label = { Text("Nome") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = sobrenome,
                        onValueChange = { sobrenome = it },
                        label = { Text("Sobrenome") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = it.isNotBlank() && !it.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
                        },
                        label = { Text("E-mail") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        isError = emailError,
                        supportingText = if (emailError) { { Text("E-mail inválido") } } else null,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!isEditing) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text("Usuário de login") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                passwordError = it.isNotBlank() && confirmPassword.isNotBlank() && it != confirmPassword
                                confirmPasswordError = confirmPassword.isNotBlank() && it != confirmPassword
                            },
                            label = { Text("Senha") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            visualTransformation = PasswordVisualTransformation(),
                            isError = passwordError,
                            supportingText = if (passwordError) { { Text("Senhas não conferem") } } else null,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                confirmPasswordError = it.isNotBlank() && password != it
                                passwordError = password.isNotBlank() && password != it
                            },
                            label = { Text("Confirmar Senha") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            visualTransformation = PasswordVisualTransformation(),
                            isError = confirmPasswordError,
                            supportingText = if (confirmPasswordError) { { Text("Senhas não conferem") } } else null,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (uiState is AdminUserFormUiState.Saving) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Button(
                onClick = { viewModel.saveUser(nome.trim(), sobrenome.trim(), email.trim(), username.trim(), password) { navController.popBackStack() } },
                enabled = nome.isNotBlank()
                    && email.isNotBlank()
                    && email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
                    && (isEditing || (username.isNotBlank() && password.isNotBlank() && password == confirmPassword)),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrownPrimary),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(
                    text = if (isEditing) "Salvar Alterações" else "Criar Voluntário",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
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
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            mismatchError = newConfirm.isNotBlank() && it != newConfirm
                        },
                        label = { Text("Nova Senha") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        isError = mismatchError,
                        supportingText = if (mismatchError) { { Text("Senhas não conferem") } } else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newConfirm,
                        onValueChange = {
                            newConfirm = it
                            mismatchError = newPassword.isNotBlank() && it != newPassword
                        },
                        label = { Text("Confirmar Senha") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        isError = mismatchError,
                        supportingText = if (mismatchError) { { Text("Senhas não conferem") } } else null,
                        modifier = Modifier.fillMaxWidth()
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
