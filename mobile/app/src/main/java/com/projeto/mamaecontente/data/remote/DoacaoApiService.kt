package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.ItemDoacao
import retrofit2.Response
import retrofit2.http.*

interface DoacaoApiService {

    @GET("api/doacoes")
    suspend fun getDoacoes(
        @Query("categoria") categoria: String? = null,
        @Query("tamanho") tamanho: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<ItemDoacao>

    @GET("api/doacoes/{id}")
    suspend fun getDoacaoById(@Path("id") id: Long): ItemDoacao

    @POST("api/doacoes")
    suspend fun addDoacao(@Body doacao: ItemDoacao): ItemDoacao

    @PUT("api/doacoes/{id}")
    suspend fun updateDoacao(@Path("id") id: Long, @Body doacao: ItemDoacao): ItemDoacao

    @DELETE("api/doacoes/{id}")
    suspend fun deleteDoacao(@Path("id") id: Long): Response<Void>
}
