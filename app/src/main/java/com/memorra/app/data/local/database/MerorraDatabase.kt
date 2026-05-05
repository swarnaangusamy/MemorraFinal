package com.memorra.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.memorra.app.data.local.dao.MemoryDao
import com.memorra.app.data.local.entity.MemoryEntity

@Database(
    entities = [MemoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MerorraDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao
}
