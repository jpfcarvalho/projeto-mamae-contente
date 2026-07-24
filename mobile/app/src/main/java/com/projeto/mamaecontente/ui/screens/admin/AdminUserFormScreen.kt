package com.projeto.mamaecontente.ui.screens.admin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.projeto.mamaecontente.ui.Screen
import com.projeto.mamaecontente.ui.components.AppLogo
import com.projeto.mamaecontente.ui.components.CustomTextField
import com.projeto.mamaecontente.ui.components.DefaultTopAppBar
import com.projeto.mamaecontente.ui.components.PrimaryButton
import com.projeto.mamaecontente.ui.viewmodel.AdminUserFormUiState
import com.projeto.mamaecontente.ui.viewmodel.AdminUserFormViewModel
import kotlinx.coroutines.delay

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
        if (uiState is AdminUserFormUiState.Success) {
            snackbarHostState.showSnackbar("Voluntário salvo com sucesso!")
            delay(1000)
            navController.popBackStack()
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
                    CustomTextField(value = sobrenome, onValueChange = { sobrenome = it }, label = "Sobrenome")
                    Spacer(modifier = Modifier.height(16.dp))
                    CustomTextField(value = email, onValueChange = { email = it }, label = "E-mail")
                    Spacer(modifier = Modifier.height(16.dp))

                    if (!isEditing) {
                        CustomTextField(value = username, onValueChange = { username = it }, label = "Usuário")
                        Spacer(modifier = Modifier.height(16.dp))
                        CustomTextField(value = password, onValueChange = { password = it }, label = "Senha")
                        Spacer(modifier = Modifier.height(16.dp))
                        CustomTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = "Confirmar Senha")
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (uiState is AdminUserFormUiState.Saving) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (isEditing) {
                OutlinedButton(
                    onClick = { navController.navigate("${Screen.AdminPermissions.route}/$userId") },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Gerenciar Permissões")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            PrimaryButton(
                text = if (isEditing) "Salvar" else "Criar Voluntário",
                onClick = { viewModel.saveUser(nome, sobrenome, email, username, password) },
                enabled = nome.isNotBlank()
                        && email.isNotBlank()
                        && email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
                        && (isEditing || (password.isNotBlank() && password == confirmPassword))
            )
        }
    }
}
