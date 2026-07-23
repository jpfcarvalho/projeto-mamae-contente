package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.Venda
import retrofit2.http.GET
import retrofit2.http.Path

interface VendaApiService {
    @GET("api/vendas/{id}")
    suspend fun getVendaById(@Path("id") vendaId: Long): Venda
}
