package com.projeto.mamaecontente.network

import com.projeto.mamaecontente.auth.AuthManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {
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

        if (response.code == 401 || response.code == 403) {
            AuthManager.clearTokens()
            AuthManager.emitLogout()
        }

        return response
    }
}
