package com.projeto.mamaecontente.network

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.projeto.mamaecontente.BuildConfig
import com.projeto.mamaecontente.auth.AuthManager
import okhttp3.Interceptor
import okhttp3.Response
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.Charset

class AuthInterceptor : Interceptor {

    private val lock = Any()

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = AuthManager.getAccessToken()

        val authenticatedRequest = if (token != null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        val response = chain.proceed(authenticatedRequest)

        if (response.code == 401 && AuthManager.getRefreshToken() != null) {
            synchronized(lock) {
                val currentToken = AuthManager.getAccessToken()
                if (currentToken != token) {
                    response.close()
                    return chain.proceed(
                        originalRequest.newBuilder()
                            .header("Authorization", "Bearer $currentToken")
                            .build()
                    )
                }

                val success = doRefresh()
                if (success) {
                    response.close()
                    val newToken = AuthManager.getAccessToken()
                    return chain.proceed(
                        originalRequest.newBuilder()
                            .header("Authorization", "Bearer $newToken")
                            .build()
                    )
                } else {
                    AuthManager.clearTokens()
                    AuthManager.emitLogout()
                    return response
                }
            }
        }

        if (response.code == 403) {
            AuthManager.clearTokens()
            AuthManager.emitLogout()
        }

        return response
    }

    private fun doRefresh(): Boolean {
        return try {
            val refreshToken = AuthManager.getRefreshToken() ?: return false
            val url = URL("${BuildConfig.KEYCLOAK_URL}/realms/mamae-contente/protocol/openid-connect/token")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.doOutput = true

            val body = "grant_type=refresh_token" +
                    "&client_id=mamae-contente-mobile" +
                    "&refresh_token=${URLEncoder.encode(refreshToken, "UTF-8")}"

            OutputStreamWriter(connection.outputStream, Charset.forName("UTF-8")).use { it.write(body) }

            if (connection.responseCode == 200) {
                val response = connection.inputStream.bufferedReader().readText()
                val gson = Gson()
                val mapType = object : TypeToken<Map<String, Any>>() {}.type
                val map: Map<String, Any> = gson.fromJson(response, mapType)

                val newAccessToken = map["access_token"] as? String ?: ""
                val newRefreshToken = map["refresh_token"] as? String
                val expiresIn = (map["expires_in"] as? Number)?.toLong() ?: 300L

                if (newAccessToken.isNotEmpty()) {
                    AuthManager.updateTokens(newAccessToken, newRefreshToken, expiresIn)
                    true
                } else {
                    false
                }
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}
