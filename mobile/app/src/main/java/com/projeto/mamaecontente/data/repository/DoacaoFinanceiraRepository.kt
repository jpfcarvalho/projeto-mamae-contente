package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.domain.model.DoacaoFinanceira

interface DoacaoFinanceiraRepository {
    suspend fun criar(dto: DoacaoFinanceira): Result<DoacaoFinanceira>
}
