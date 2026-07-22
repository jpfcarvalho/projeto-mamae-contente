package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.CaixaApiService
import com.projeto.mamaecontente.domain.model.CaixaConsolidado
import com.projeto.mamaecontente.domain.model.ExtratoItem
import com.projeto.mamaecontente.domain.model.FiadoItem
import com.projeto.mamaecontente.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CaixaRepositoryImpl @Inject constructor(
    private val api: CaixaApiService
) : CaixaRepository {

    override suspend fun getConsolidado(): Result<CaixaConsolidado> = safeApiCall { api.getConsolidado() }

    override suspend fun getFiados(): Result<List<FiadoItem>> = safeApiCall { api.getFiados() }

    override suspend fun getExtrato(): Result<List<ExtratoItem>> = safeApiCall { api.getExtrato() }
}
