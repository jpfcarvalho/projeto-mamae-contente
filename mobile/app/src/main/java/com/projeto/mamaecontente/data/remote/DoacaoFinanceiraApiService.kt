package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.DoacaoFinanceira
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface DoacaoFinanceiraApiService {

    @POST("api/doacoes-financeiras")
    suspend fun criar(@Body dto: DoacaoFinanceira): DoacaoFinanceira

    @GET("api/doacoes-financeiras")
    suspend fun listar(): List<DoacaoFinanceira>

    @DELETE("api/doacoes-financeiras/{id}")
    suspend fun deletar(@Path("id") id: Long): Response<Unit>
}
