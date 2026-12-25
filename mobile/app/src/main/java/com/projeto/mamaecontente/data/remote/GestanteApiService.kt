package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.Gestante
import retrofit2.http.*

interface GestanteApiService {
    @GET("api/ong/gestantes")
    suspend fun listarTodas(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<Gestante>

    @GET("api/ong/gestantes/{id}")
    suspend fun buscarPorId(@Path("id") id: Long): Gestante

    @POST("api/ong/gestantes")
    suspend fun criar(@Body gestante: Gestante): Gestante

    @PUT("api/ong/gestantes/{id}")
    suspend fun atualizar(@Path("id") id: Long, @Body gestante: Gestante): Gestante

    @DELETE("api/ong/gestantes/{id}")
    suspend fun deletar(@Path("id") id: Long): retrofit2.Response<Void>
}
