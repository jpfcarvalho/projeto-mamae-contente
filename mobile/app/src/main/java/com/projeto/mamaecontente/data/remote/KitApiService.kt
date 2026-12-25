package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.Kit
import com.projeto.mamaecontente.domain.model.KitItemRequest
import retrofit2.Response
import retrofit2.http.*

interface KitApiService {
    @GET("api/ong/kits")
    suspend fun listarTodos(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<Kit>

    @GET("api/ong/kits/{id}")
    suspend fun buscarPorId(@Path("id") id: Long): Kit

    @POST("api/ong/kits")
    suspend fun criar(@Query("gestanteId") gestanteId: Long): Kit

    @POST("api/ong/kits/{kitId}/itens")
    suspend fun adicionarItem(@Path("kitId") kitId: Long, @Body request: KitItemRequest): Kit

    @DELETE("api/ong/kits/{kitId}/itens/{kitItemId}")
    suspend fun removerItem(@Path("kitId") kitId: Long, @Path("kitItemId") kitItemId: Long): Kit

    @POST("api/ong/kits/{kitId}/entregar")
    suspend fun entregar(@Path("kitId") kitId: Long): Kit

    @DELETE("api/ong/kits/{id}")
    suspend fun deletar(@Path("id") id: Long): Response<Void>
}
