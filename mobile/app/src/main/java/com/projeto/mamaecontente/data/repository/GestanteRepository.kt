package com.projeto.mamaecontente.data.repository

import com.projeto.mamaecontente.domain.model.Gestante

interface GestanteRepository {
    suspend fun listarTodas(): Result<List<Gestante>>
    suspend fun buscarPorId(id: Long): Result<Gestante>
    suspend fun salvar(gestante: Gestante): Result<Gestante>
    suspend fun atualizar(id: Long, gestante: Gestante): Result<Gestante>
    suspend fun deletar(id: Long): Result<Unit>
}
