package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.data.remote.DoacaoFinanceiraApiService
import com.projeto.mamaecontente.domain.model.DoacaoFinanceira
import com.projeto.mamaecontente.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DoacaoFinanceiraRepositoryImpl @Inject constructor(
    private val api: DoacaoFinanceiraApiService
) : DoacaoFinanceiraRepository {

    override suspend fun criar(dto: DoacaoFinanceira): Result<DoacaoFinanceira> = safeApiCall { api.criar(dto) }

    override suspend fun listar(): Result<List<DoacaoFinanceira>> = safeApiCall { api.listar() }

    override suspend fun deletar(id: Long): Result<Unit> = safeApiCall { api.deletar(id) }.map { }
}
