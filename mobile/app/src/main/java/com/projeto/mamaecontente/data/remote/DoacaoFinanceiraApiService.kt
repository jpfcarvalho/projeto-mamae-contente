package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.DoacaoFinanceira
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface DoacaoFinanceiraApiService {

    @POST("api/doacoes-financeiras")
    suspend fun criar(@Body dto: DoacaoFinanceira): DoacaoFinanceira

    @GET("api/doacoes-financeiras")
    suspend fun listar(): List<DoacaoFinanceira>
}
