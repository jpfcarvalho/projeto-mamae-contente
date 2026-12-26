package com.projeto.mamaecontente.data.repository

import com.google.gson.Gson
import com.projeto.mamaecontente.data.local.ArtesanatoCacheDao
import com.projeto.mamaecontente.data.local.ArtesanatoCacheEntity
import com.projeto.mamaecontente.data.local.PendingVendaDao
import com.projeto.mamaecontente.data.remote.ArtesanatoApiService
import com.projeto.mamaecontente.data.remote.fetchAllPages
import com.projeto.mamaecontente.domain.model.ArtesanatoItem
import com.projeto.mamaecontente.domain.model.Venda
import com.projeto.mamaecontente.util.safeApiCall
import kotlinx.coroutines.CancellationException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArtesanatoRepositoryImpl @Inject constructor(
    private val apiService: ArtesanatoApiService,
    private val cacheDao: ArtesanatoCacheDao,
    private val pendingVendaDao: PendingVendaDao,
    private val gson: Gson
) : ArtesanatoRepository {

    override suspend fun getArtesanatos(): Result<List<ArtesanatoItem>> {
        return try {
            val remote = fetchAllPages { page, size -> apiService.getArtesanatos(page, size) }
            val reservasPendentes = calcularReservasPendentes()
            val ajustados = remote.map { item ->
                val reservado = item.id?.let { reservasPendentes[it] } ?: 0
                if (reservado > 0) item.copy(quantidade = maxOf(0, item.quantidade - reservado)) else item
            }
            val entities = ajustados.mapNotNull { ArtesanatoCacheEntity.fromDomain(it) }
            cacheDao.replaceAll(entities)
            Result.success(ajustados)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            val cached = cacheDao.getAll().map { it.toDomain() }
            if (cached.isNotEmpty()) {
                Result.success(cached)
            } else {
                Result.failure(e)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun calcularReservasPendentes(): Map<Long, Int> {
        val pendentes = pendingVendaDao.getSyncable()
        if (pendentes.isEmpty()) return emptyMap()
        val reservas = mutableMapOf<Long, Int>()
        for (pending in pendentes) {
            try {
                val venda = gson.fromJson(pending.payloadJson, Venda::class.java)
                venda?.itens?.forEach { item ->
                    reservas[item.artesanatoId] = (reservas[item.artesanatoId] ?: 0) + item.quantidade
                }
            } catch (_: Exception) {
                // ignora payload inválido no cálculo de reserva
            }
        }
        return reservas
    }

    override suspend fun getArtesanatoById(id: Long): Result<ArtesanatoItem> {
        return safeApiCall { apiService.getArtesanatoById(id) }
    }

    override suspend fun addArtesanato(artesanato: ArtesanatoItem): Result<ArtesanatoItem> {
        return safeApiCall { apiService.addArtesanato(artesanato) }
    }

    override suspend fun updateArtesanato(id: Long, artesanato: ArtesanatoItem): Result<ArtesanatoItem> {
        return safeApiCall { apiService.updateArtesanato(id, artesanato) }
    }

    override suspend fun deleteArtesanato(id: Long): Result<Unit> {
        return safeApiCall {
            val response = apiService.deleteArtesanato(id)
            if (response.isSuccessful) Unit
            else throw Exception("Erro ao deletar artesanato: ${response.code()}")
        }
    }
}
