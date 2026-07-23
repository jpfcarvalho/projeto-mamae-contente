package com.projeto.mamaecontente

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.projeto.mamaecontente.auth.AuthService
import com.projeto.mamaecontente.ui.AppNavigation
import com.projeto.mamaecontente.ui.theme.MamaeContenteTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MamaeContenteTheme {
                AppNavigation()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent?.data?.scheme == "mamaecontente") {
            AuthService.handleAuthorizationResponse(intent)
        }
    }
}