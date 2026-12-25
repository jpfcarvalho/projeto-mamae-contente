package com.projeto.mamaecontente.auth

import com.projeto.mamaecontente.BuildConfig

object AuthEndpoints {
    val TOKEN_URL: String =
        BuildConfig.KEYCLOAK_BASE_URL + "realms/mamae-contente/protocol/openid-connect/token"
}
