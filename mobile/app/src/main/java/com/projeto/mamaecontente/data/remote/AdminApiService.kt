package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.AdminUser
import com.projeto.mamaecontente.domain.model.CreateUserRequest
import com.projeto.mamaecontente.domain.model.UpdateUserRequest
import retrofit2.Response
import retrofit2.http.*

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
}
