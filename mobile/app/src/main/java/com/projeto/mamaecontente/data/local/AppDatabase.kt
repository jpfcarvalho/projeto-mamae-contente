package com.projeto.mamaecontente.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ArtesanatoCacheEntity::class, PendingVendaEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun artesanatoCacheDao(): ArtesanatoCacheDao
    abstract fun pendingVendaDao(): PendingVendaDao
}
