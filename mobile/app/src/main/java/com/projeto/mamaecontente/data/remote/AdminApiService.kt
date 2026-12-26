package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.AdminDashboard
import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.AuditEntry
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.RolePreset
import com.projeto.mamaecontente.domain.model.UpdateUserRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AdminApiService {
    @GET("api/admin/users")
    suspend fun listUsers(): List<AdminUser>

    @GET("api/admin/users/{id}")
    suspend fun getUser(@Path("id") id: String): AdminUser

    @POST("api/admin/users")
    suspend fun createUser(@Body request: CreateUserRequest): AdminUser

    @PUT("api/admin/users/{id}")
    suspend fun updateUser(@Path("id") id: String, @Body request: UpdateUserRequest): AdminUser

    @DELETE("api/admin/users/{id}")
    suspend fun deleteUser(@Path("id") id: String): Response<Void>

    @PUT("api/admin/users/{id}/roles")
    suspend fun assignRoles(@Path("id") id: String, @Body body: Map<String, @JvmSuppressWildcards List<String>>): Response<Void>

    @PUT("api/admin/users/{id}/reset-password")
    suspend fun resetPassword(@Path("id") id: String, @Body body: Map<String, String>): Response<Void>

    @POST("api/admin/users/{id}/logout")
    suspend fun revokeSessions(@Path("id") id: String): Response<Void>

    @GET("api/admin/dashboard")
    suspend fun getDashboard(): AdminDashboard

    @GET("api/admin/roles/presets")
    suspend fun listRolePresets(): List<RolePreset>

    @GET("api/admin/audit")
    suspend fun listAudit(
        @Query("modulo") modulo: String? = null,
        @Query("acao") acao: String? = null,
        @Query("busca") busca: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<AuditEntry>
}
