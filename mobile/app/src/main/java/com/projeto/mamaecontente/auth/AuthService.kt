package com.projeto.mamaecontente.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues

object AuthService {
    private var appContext: Context? = null

    private const val REDIRECT_URI = "mamaecontente://oauth2/callback"
    private const val CLIENT_ID = "mamae-contente-mobile"
    private const val AUTH_URL = "http://10.0.2.2:8081"
    private const val REALM = "mamae-contente"
    private const val SCOPE = "openid profile email roles"

    private val authConfig by lazy {
        AuthorizationServiceConfiguration(
            Uri.parse("$AUTH_URL/realms/$REALM/protocol/openid-connect/auth"),
            Uri.parse("$AUTH_URL/realms/$REALM/protocol/openid-connect/token")
        )
    }

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun performAuthorization(context: Context) {
        appContext = context.applicationContext
        val request = AuthorizationRequest.Builder(
            authConfig,
            CLIENT_ID,
            ResponseTypeValues.CODE,
            Uri.parse(REDIRECT_URI)
        )
            .setScopes(SCOPE)
            .build()

        val authService = AuthorizationService(context)
        val intent = authService.getAuthorizationRequestIntent(request)
        context.startActivity(intent)
    }

    fun handleAuthorizationResponse(intent: Intent): Boolean {
        val response = AuthorizationResponse.fromIntent(intent)
        val context = appContext ?: return false

        if (response != null) {
            exchangeCodeForTokens(response, context)
            return true
        }
        return false
    }

    private fun exchangeCodeForTokens(authResponse: AuthorizationResponse, context: Context) {
        val service = AuthorizationService(context)
        service.performTokenRequest(
            authResponse.createTokenExchangeRequest()
        ) { response, ex ->
            if (response != null) {
                AuthManager.saveTokens(
                    accessToken = response.accessToken ?: return@performTokenRequest,
                    refreshToken = response.refreshToken,
                    expiresIn = response.accessTokenExpirationTime?.let {
                        (it - System.currentTimeMillis()) / 1000
                    } ?: 3600
                )
                AuthManager.loginSuccessFlow.value = true
                AuthManager.loginErrorFlow.value = null
            } else if (ex != null) {
                val raw = ex.errorDescription ?: ex.message ?: "Erro desconhecido"
                val msg = when {
                    raw.contains("Account is not fully set up", ignoreCase = true) ->
                        "Conta não configurada completamente. Verifique se o email foi confirmado ou contate o administrador."
                    raw.contains("Invalid user or credentials", ignoreCase = true) ||
                    raw.contains("Invalid user or password", ignoreCase = true) ->
                        "Usuário ou senha inválidos."
                    else -> raw
                }
                AuthManager.loginErrorFlow.value = msg
            }
        }
    }
}
