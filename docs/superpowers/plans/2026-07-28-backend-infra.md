# Backend Infraestrutura Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add custom Spring Boot banner and implement automatic token refresh on mobile

**Architecture:** Two independent items — (1) create banner.txt in backend resources, (2) modify AuthInterceptor to refresh expired tokens via Keycloak before returning 401 to the user

**Tech Stack:** Spring Boot 3 (banner), OkHttp + Keycloak (token refresh)

## Global Constraints

- Backend banner.txt goes in `backend/src/main/resources/`
- Mobile token refresh uses OkHttp interceptor pattern (synchronous refresh call, synchronized lock for thread safety)
- Token refresh endpoint: Keycloak token URL with `grant_type=refresh_token`
- No new dependencies — use existing `AuthManager`, `Gson`, `HttpURLConnection`

---

### Task 1: Custom Spring Boot Banner

**Files:**
- Create: `backend/src/main/resources/banner.txt`

**Interfaces:**
- Consumes: nothing
- Produces: Spring Boot reads `banner.txt` from classpath automatically

- [ ] **Step 1: Create `banner.txt`**

```txt
  __  __                       __          __            __          _            _
 |  \/  |                      \ \        / /            / _|        | |          | |
 | \  / |   __ _   __ _   ___   \ \  /\  / /   ___      | |_    ___  | |_    ___  | |_
 | |\/| |  / _` | / _` | / _ \   \ \/  \/ /   / _ \     |  _|  / _ \ | __|  / _ \ | __|
 | |  | | | (_| | | (_| | |  | |   \  /\  /   | (_) |    | |   |  __/ | |_  |  __/ | |_
 |_|  |_|  \__,_|  \__, | \___|     \/  \/     \___/     |_|    \___|  \__|  \___|  \__|
                    __/ |
                   |___/

 :: Mamãe Contente :: v1.0
```

- [ ] **Step 2: Create the directory if needed and write the file**

Path: `backend/src/main/resources/banner.txt`

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/resources/banner.txt
git commit -m "feat: add custom Spring Boot banner for Mamae Contente"
```

---

### Task 2: Token Refresh in AuthInterceptor

**Files:**
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/network/AuthInterceptor.kt`
- Modify: `mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthManager.kt` (add `updateTokens` method)

**Interfaces:**
- Consumes: `AuthManager.getAccessToken()`, `AuthManager.getRefreshToken()`, `AuthManager.saveTokens()`
- Produces: `AuthInterceptor` silently refreshes expired tokens; `AuthManager.updateTokens(accessToken, refreshToken)` for partial token update

- [ ] **Step 1: Add `updateTokens` to `AuthManager`**

Add after `saveTokens` (line 51):

```kotlin
fun updateTokens(accessToken: String, refreshToken: String?) {
    prefs.edit()
        .putString(KEY_ACCESS_TOKEN, accessToken)
        .putString(KEY_REFRESH_TOKEN, refreshToken)
        .apply()
    cachedRoles = extractRoles(accessToken)
}
```

- [ ] **Step 2: Rewrite `AuthInterceptor`**

Replace entire file content:

```kotlin
package com.projeto.mamaecontente.network

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.projeto.mamaecontente.auth.AuthManager
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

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
            response.close()

            synchronized(lock) {
                val currentToken = AuthManager.getAccessToken()
                if (currentToken != token) {
                    return chain.proceed(
                        originalRequest.newBuilder()
                            .header("Authorization", "Bearer $currentToken")
                            .build()
                    )
                }

                val success = doRefresh()
                if (success) {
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
            response.close()
            AuthManager.clearTokens()
            AuthManager.emitLogout()
        }

        return response
    }

    private fun doRefresh(): Boolean {
        return try {
            val refreshToken = AuthManager.getRefreshToken() ?: return false
            val url = URL("http://10.0.2.2:8081/realms/mamae-contente/protocol/openid-connect/token")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.doOutput = true

            val body = "grant_type=refresh_token" +
                    "&client_id=mamae-contente-mobile" +
                    "&refresh_token=${URLEncoder.encode(refreshToken, "UTF-8")}"

            OutputStreamWriter(connection.outputStream).use { it.write(body) }

            if (connection.responseCode == 200) {
                val response = connection.inputStream.bufferedReader().readText()
                val gson = Gson()
                val mapType = object : TypeToken<Map<String, Any>>() {}.type
                val map: Map<String, Any> = gson.fromJson(response, mapType)

                val newAccessToken = map["access_token"] as? String ?: ""
                val newRefreshToken = map["refresh_token"] as? String

                if (newAccessToken.isNotEmpty()) {
                    AuthManager.updateTokens(newAccessToken, newRefreshToken)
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
```

- [ ] **Step 3: Build mobile to verify compilation**

```bash
cd mobile && ./gradlew assembleDevDebug
```

Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add mobile/app/src/main/java/com/projeto/mamaecontente/network/AuthInterceptor.kt
git add mobile/app/src/main/java/com/projeto/mamaecontente/auth/AuthManager.kt
git commit -m "feat: add automatic token refresh on 401 in AuthInterceptor"
```