package com.memorra.app.data.local.dao

import androidx.room.*
import com.memorra.app.data.local.entity.MemoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: MemoryEntity): Long

    @Update
    suspend fun updateMemory(memory: MemoryEntity)

    @Delete
    suspend fun deleteMemory(memory: MemoryEntity)

    @Query("SELECT * FROM memories ORDER BY created_at DESC")
    fun getAllMemories(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories WHERE memory_id = :id")
    suspend fun getMemoryById(id: Long): MemoryEntity?

    @Query("SELECT * FROM memories WHERE memory_id = :id")
    fun getMemoryByIdFlow(id: Long): Flow<MemoryEntity?>

    @Query("SELECT * FROM memories WHERE is_capsule = 1 ORDER BY unlock_date ASC")
    fun getAllCapsules(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories WHERE is_capsule = 1 AND is_locked = 1 ORDER BY unlock_date ASC")
    fun getLockedCapsules(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories WHERE is_capsule = 1 AND is_locked = 0 ORDER BY unlock_date DESC")
    fun getUnlockedCapsules(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories WHERE is_capsule = 0 ORDER BY created_at DESC")
    fun getNonCapsuleMemories(): Flow<List<MemoryEntity>>

    @Query("UPDATE memories SET is_locked = 0 WHERE memory_id = :id")
    suspend fun unlockMemory(id: Long)

    @Query("UPDATE memories SET is_locked = 0 WHERE unlock_date <= :currentTime AND is_locked = 1")
    suspend fun unlockExpiredCapsules(currentTime: Long)

    @Query("""
        SELECT * FROM memories 
        WHERE latitude BETWEEN :lat - :radius AND :lat + :radius 
        AND longitude BETWEEN :lng - :radius AND :lng + :radius
        AND is_locked = 0
        ORDER BY created_at DESC
    """)
    suspend fun getMemoriesNearLocation(lat: Double, lng: Double, radius: Double = 0.01): List<MemoryEntity>

    @Query("SELECT * FROM memories WHERE is_locked = 0 ORDER BY created_at DESC")
    fun getAccessibleMemories(): Flow<List<MemoryEntity>>

    @Query("SELECT COUNT(*) FROM memories")
    fun getTotalMemoryCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM memories WHERE is_capsule = 1")
    fun getTotalCapsuleCount(): Flow<Int>

    @Query("""
        SELECT * FROM memories 
        WHERE created_at >= :startTime AND created_at <= :endTime
        ORDER BY created_at DESC
    """)
    fun getMemoriesBetweenDates(startTime: Long, endTime: Long): Flow<List<MemoryEntity>>

    @Query("SELECT DISTINCT latitude, longitude FROM memories")
    suspend fun getAllLocations(): List<LocationPoint>

    @Query("SELECT COUNT(*) FROM memories WHERE latitude BETWEEN :lat - 0.005 AND :lat + 0.005 AND longitude BETWEEN :lng - 0.005 AND :lng + 0.005")
    suspend fun getMemoryCountAtLocation(lat: Double, lng: Double): Int
}

data class LocationPoint(
    val latitude: Double,
    val longitude: Double
)
