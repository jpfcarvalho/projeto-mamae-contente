package com.projeto.mamaecontente.auth

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthManagerTest {

    private lateinit var fakePrefs: InMemorySharedPreferences

    @Before
    fun setUp() {
        fakePrefs = InMemorySharedPreferences()
        AuthManager.initForTest(fakePrefs)
    }

    @Test
    fun `updateTokens atualiza KEY_EXPIRES_AT quando expiresIn positivo e mantém isLoggedIn verdadeiro`() {
        AuthManager.saveTokens("old-access", "valid-refresh", -10L)
        assertFalse(AuthManager.isLoggedIn())

        AuthManager.updateTokens("new-access", "new-refresh", 300L)

        assertTrue(AuthManager.isLoggedIn())
        assertEquals("new-access", AuthManager.getAccessToken())
        assertEquals("new-refresh", AuthManager.getRefreshToken())
    }

    @Test
    fun `updateTokens preserva refreshToken existente quando novo refreshToken é nulo ou vazio`() {
        AuthManager.saveTokens("old-access", "existing-refresh", 300L)

        AuthManager.updateTokens("rotated-access", null, 300L)
        assertEquals("existing-refresh", AuthManager.getRefreshToken())

        AuthManager.updateTokens("rotated-access-2", "", 300L)
        assertEquals("existing-refresh", AuthManager.getRefreshToken())
    }

    @Test
    fun `updateTokens ignora expiresIn menor ou igual a zero preservando expiração anterior`() {
        AuthManager.saveTokens("old-access", "valid-refresh", 300L)
        assertTrue(AuthManager.isLoggedIn())

        AuthManager.updateTokens("new-access", "valid-refresh", 0L)
        assertTrue(AuthManager.isLoggedIn())

        AuthManager.updateTokens("new-access-2", "valid-refresh", -50L)
        assertTrue(AuthManager.isLoggedIn())
    }

    private class InMemorySharedPreferences : SharedPreferences {
        private val data = mutableMapOf<String, Any?>()

        override fun getAll(): MutableMap<String, *> = data.toMutableMap()
        override fun getString(key: String?, defValue: String?): String? = data[key] as? String ?: defValue
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = defValues
        override fun getInt(key: String?, defValue: Int): Int = data[key] as? Int ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = data[key] as? Long ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = data[key] as? Float ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = data[key] as? Boolean ?: defValue
        override fun contains(key: String?): Boolean = data.containsKey(key)
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val pending = mutableMapOf<String, Any?>()
            private var clearAll = false

            override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }
            override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = this
            override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }
            override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }
            override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }
            override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = value
            }
            override fun remove(key: String?): SharedPreferences.Editor = apply {
                if (key != null) pending[key] = null
            }
            override fun clear(): SharedPreferences.Editor = apply { clearAll = true }
            override fun commit(): Boolean { apply(); return true }
            override fun apply() {
                if (clearAll) data.clear()
                data.putAll(pending)
            }
        }
    }
}
