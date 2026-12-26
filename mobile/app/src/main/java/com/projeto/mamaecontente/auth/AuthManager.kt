package com.projeto.mamaecontente.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow

object AuthManager {
    val loginSuccessFlow = MutableStateFlow(false)

    val loginErrorFlow = MutableStateFlow<String?>(null)

    val logoutFlow: SharedFlow<Unit> get() = _logoutFlow
    private val _logoutFlow = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private const val PREFS_NAME = "auth_prefs"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"
    private const val KEY_ID_TOKEN = "id_token"
    private const val KEY_EXPIRES_AT = "expires_at"

    private lateinit var prefs: SharedPreferences
    private var cachedRoles: List<String> = emptyList()
    private var cachedDisplayName: String? = null

    fun init(context: Context) {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        prefs = EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
        cachedRoles = if (isLoggedIn()) {
            getAccessToken()?.let { extractRoles(it) } ?: emptyList()
        } else {
            emptyList()
        }
        cachedDisplayName = if (isLoggedIn()) {
            getAccessToken()?.let { extractDisplayName(it) }
        } else {
            null
        }
    }

    internal fun initForTest(testPrefs: SharedPreferences) {
        prefs = testPrefs
        cachedRoles = if (isLoggedIn()) {
            getAccessToken()?.let { extractRoles(it) } ?: emptyList()
        } else {
            emptyList()
        }
        cachedDisplayName = if (isLoggedIn()) {
            getAccessToken()?.let { extractDisplayName(it) }
        } else {
            null
        }
    }

    fun updateTokens(accessToken: String, refreshToken: String?, expiresIn: Long? = null) {
        val editor = prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
        if (!refreshToken.isNullOrEmpty()) {
            editor.putString(KEY_REFRESH_TOKEN, refreshToken)
        }
        if (expiresIn != null && expiresIn > 0) {
            editor.putLong(KEY_EXPIRES_AT, System.currentTimeMillis() + (expiresIn * 1000))
        }
        editor.apply()
        cachedRoles = extractRoles(accessToken)
        cachedDisplayName = extractDisplayName(accessToken)
    }

    fun saveTokens(accessToken: String, refreshToken: String?, expiresIn: Long) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putLong(KEY_EXPIRES_AT, System.currentTimeMillis() + (expiresIn * 1000))
            .apply()
        cachedRoles = extractRoles(accessToken)
        cachedDisplayName = extractDisplayName(accessToken)
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun clearTokens() {
        prefs.edit().clear().apply()
        cachedRoles = emptyList()
        cachedDisplayName = null
        _logoutFlow.tryEmit(Unit)
    }

    fun emitLogout() {
        _logoutFlow.tryEmit(Unit)
    }

    fun isLoggedIn(): Boolean {
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0)
        return getAccessToken() != null && System.currentTimeMillis() < expiresAt
    }

    fun getRoles(): List<String> = cachedRoles

    fun getDisplayName(): String? = cachedDisplayName

    fun hasRole(role: String): Boolean = cachedRoles.contains(role)

    private fun extractDisplayName(token: String): String? {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return null
            val payload = String(android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE))
            val gson = Gson()
            val mapType = object : TypeToken<Map<String, Any>>() {}.type
            val map: Map<String, Any> = gson.fromJson(payload, mapType)
            val name = (map["name"] as? String)?.trim()
            val preferred = (map["preferred_username"] as? String)?.trim()
            when {
                !name.isNullOrEmpty() -> name
                !preferred.isNullOrEmpty() -> preferred
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun extractRoles(token: String): List<String> {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return emptyList()
            val payload = String(android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE))
            val gson = Gson()
            val mapType = object : TypeToken<Map<String, Any>>() {}.type
            val map: Map<String, Any> = gson.fromJson(payload, mapType)
            val realmAccess = map["realm_access"] as? Map<*, *>
            val roles = realmAccess?.get("roles") as? List<*>
            roles?.filterIsInstance<String>() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
