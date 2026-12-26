package com.projeto.mamaecontente.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ArtesanatoCacheEntity::class,
        PendingVendaEntity::class,
        EventoBazarCacheEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun artesanatoCacheDao(): ArtesanatoCacheDao
    abstract fun pendingVendaDao(): PendingVendaDao
    abstract fun eventoBazarCacheDao(): EventoBazarCacheDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `evento_bazar_cache` (
                        `id` INTEGER NOT NULL,
                        `nome` TEXT NOT NULL,
                        `dataInicio` TEXT NOT NULL,
                        `dataFim` TEXT,
                        `local` TEXT,
                        `status` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
