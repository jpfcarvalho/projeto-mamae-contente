package com.projeto.mamaecontente.auth

import android.content.Context
import android.util.Base64
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.projeto.mamaecontente.BuildConfig
import com.projeto.mamaecontente.domain.model.allRoleGroups
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object AuthService {
    private var appContext: Context? = null

    private val tokenUrl: String
        get() = "${BuildConfig.KEYCLOAK_URL}/realms/mamae-contente/protocol/openid-connect/token"
    private const val CLIENT_ID = "mamae-contente-mobile"

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    suspend fun login(username: String, password: String) {
        if (BuildConfig.USE_MOCK) {
            val allRoles = allRoleGroups.flatMap { group -> group.roles.map { it.key } }
            val payloadJson = Gson().toJson(mapOf("realm_access" to mapOf("roles" to allRoles)))
            val header = Base64.encodeToString("""{"alg":"none","typ":"JWT"}""".toByteArray(Charsets.UTF_8), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val payload = Base64.encodeToString(payloadJson.toByteArray(Charsets.UTF_8), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val mockToken = "$header.$payload."
            AuthManager.saveTokens(mockToken, "mock-refresh-token", 3600L)
            AuthManager.loginSuccessFlow.value = true
            AuthManager.loginErrorFlow.value = null
            return
        }
        withContext(Dispatchers.IO) {
            try {
                val url = URL(tokenUrl)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                connection.doOutput = true

                val body = "grant_type=password" +
                        "&client_id=$CLIENT_ID" +
                        "&username=${URLEncoder.encode(username, "UTF-8")}" +
                        "&password=${URLEncoder.encode(password, "UTF-8")}"

                OutputStreamWriter(connection.outputStream).use { it.write(body) }

                val responseCode = connection.responseCode
                if (responseCode == 200) {
                    val response = connection.inputStream.bufferedReader().readText()
                    val gson = Gson()
                    val mapType = object : TypeToken<Map<String, Any>>() {}.type
                    val map: Map<String, Any> = gson.fromJson(response, mapType)

                    val accessToken = map["access_token"] as? String ?: ""
                    val refreshToken = map["refresh_token"] as? String
                    val expiresIn = (map["expires_in"] as? Number)?.toLong() ?: 3600L

                    AuthManager.saveTokens(accessToken, refreshToken, expiresIn)
                    AuthManager.loginSuccessFlow.value = true
                    AuthManager.loginErrorFlow.value = null
                } else {
                    val errorBody = connection.errorStream?.bufferedReader()?.readText() ?: ""
                    AuthManager.loginErrorFlow.value = parseError(errorBody)
                }
            } catch (e: Exception) {
                AuthManager.loginErrorFlow.value = "Erro de conexão: ${e.localizedMessage ?: "verifique sua rede"}"
            }
        }
    }

    private fun parseError(errorBody: String): String {
        return try {
            val gson = Gson()
            val mapType = object : TypeToken<Map<String, Any>>() {}.type
            val map: Map<String, Any> = gson.fromJson(errorBody, mapType)
            val errorDescription = map["error_description"] as? String ?: ""
            when {
                errorDescription.contains("Invalid user credentials", ignoreCase = true) ||
                errorDescription.contains("Invalid user or credentials", ignoreCase = true) ||
                errorDescription.contains("Invalid user or password", ignoreCase = true) ->
                    "Usuário ou senha inválidos."
                errorDescription.contains("Account is not fully set up", ignoreCase = true) ->
                    "Conta não configurada completamente. Verifique se o email foi confirmado ou contate o administrador."
                else -> errorDescription.ifBlank { "Erro desconhecido ao fazer login" }
            }
        } catch (e: Exception) {
            "Erro desconhecido ao fazer login"
        }
    }
}
