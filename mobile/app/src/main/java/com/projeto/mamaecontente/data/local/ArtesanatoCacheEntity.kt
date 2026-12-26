package com.projeto.mamaecontente.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.projeto.mamaecontente.domain.model.ArtesanatoItem

@Entity(tableName = "artesanato_cache")
data class ArtesanatoCacheEntity(
    @PrimaryKey val id: Long,
    val nome: String,
    val descricao: String?,
    val preco: Double,
    val quantidade: Int,
    val urlImagem: String?,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): ArtesanatoItem = ArtesanatoItem(
        id = id,
        nome = nome,
        descricao = descricao.orEmpty(),
        preco = preco,
        quantidade = quantidade,
        urlImagem = urlImagem
    )

    companion object {
        fun fromDomain(item: ArtesanatoItem, now: Long = System.currentTimeMillis()): ArtesanatoCacheEntity? {
            val itemId = item.id ?: return null
            return ArtesanatoCacheEntity(
                id = itemId,
                nome = item.nome,
                descricao = item.descricao.orEmpty(),
                preco = item.preco,
                quantidade = item.quantidade,
                urlImagem = item.urlImagem,
                updatedAt = now
            )
        }
    }
}
