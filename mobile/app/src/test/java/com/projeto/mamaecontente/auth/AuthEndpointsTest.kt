package com.projeto.mamaecontente.auth

import com.projeto.mamaecontente.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthEndpointsTest {

    @Test
    fun tokenUrl_derivesFromKeycloakBaseUrl() {
        assertEquals(
            BuildConfig.KEYCLOAK_BASE_URL + "realms/mamae-contente/protocol/openid-connect/token",
            AuthEndpoints.TOKEN_URL
        )
    }

    @Test
    fun tokenUrl_endsWithTokenPath() {
        assertTrue(AuthEndpoints.TOKEN_URL.endsWith("/protocol/openid-connect/token"))
    }
}
