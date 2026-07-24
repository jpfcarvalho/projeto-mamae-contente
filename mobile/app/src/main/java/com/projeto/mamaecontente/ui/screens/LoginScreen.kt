package com.projeto.mamaecontente.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.projeto.mamaecontente.auth.AuthManager
import com.projeto.mamaecontente.auth.AuthService

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val loginSuccess by AuthManager.loginSuccessFlow.collectAsState()
    val loginError by AuthManager.loginErrorFlow.collectAsState()

    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {
            AuthManager.loginSuccessFlow.value = false
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Mamãe Contente",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Faça login para continuar",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(16.dp))

        loginError?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                AuthManager.loginErrorFlow.value = null
                AuthService.performAuthorization(context)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Entrar com Keycloak")
        }
    }
}
