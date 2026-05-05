package com.memorra.app.di

import android.content.Context
import androidx.room.Room
import com.memorra.app.data.local.dao.MemoryDao
import com.memorra.app.data.local.database.MerorraDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MerorraDatabase {
        return Room.databaseBuilder(
            context,
            MerorraDatabase::class.java,
            "memorra_database"
        ).fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideMemoryDao(database: MerorraDatabase): MemoryDao {
        return database.memoryDao()
    }
}
