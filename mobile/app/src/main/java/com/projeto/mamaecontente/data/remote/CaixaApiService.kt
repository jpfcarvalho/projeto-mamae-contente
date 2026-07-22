package com.projeto.mamaecontente.data.remote

import com.projeto.mamaecontente.domain.model.CaixaConsolidado
import com.projeto.mamaecontente.domain.model.ExtratoItem
import com.projeto.mamaecontente.domain.model.FiadoItem
import retrofit2.http.GET

interface CaixaApiService {

    @GET("api/caixa/consolidado")
    suspend fun getConsolidado(): CaixaConsolidado

    @GET("api/caixa/fiados")
    suspend fun getFiados(): List<FiadoItem>

    @GET("api/caixa/extrato")
    suspend fun getExtrato(): List<ExtratoItem>
}
