package com.memorra.app.data.repository

import com.memorra.app.data.local.dao.MemoryDao
import com.memorra.app.data.local.entity.MemoryEntity
import com.memorra.app.domain.model.Memory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryRepository @Inject constructor(
    private val memoryDao: MemoryDao
) {

    fun getAllMemories(): Flow<List<Memory>> {
        return memoryDao.getAllMemories().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getAccessibleMemories(): Flow<List<Memory>> {
        return memoryDao.getAccessibleMemories().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getNonCapsuleMemories(): Flow<List<Memory>> {
        return memoryDao.getNonCapsuleMemories().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getAllCapsules(): Flow<List<Memory>> {
        return memoryDao.getAllCapsules().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getLockedCapsules(): Flow<List<Memory>> {
        return memoryDao.getLockedCapsules().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getUnlockedCapsules(): Flow<List<Memory>> {
        return memoryDao.getUnlockedCapsules().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getMemoryById(id: Long): Memory? {
        return memoryDao.getMemoryById(id)?.toDomain()
    }

    fun getMemoryByIdFlow(id: Long): Flow<Memory?> {
        return memoryDao.getMemoryByIdFlow(id).map { it?.toDomain() }
    }

    suspend fun insertMemory(memory: Memory): Long {
        return memoryDao.insertMemory(memory.toEntity())
    }

    suspend fun updateMemory(memory: Memory) {
        memoryDao.updateMemory(memory.toEntity())
    }

    suspend fun deleteMemory(memory: Memory) {
        memoryDao.deleteMemory(memory.toEntity())
    }

    suspend fun unlockMemory(id: Long) {
        memoryDao.unlockMemory(id)
    }

    suspend fun unlockExpiredCapsules() {
        memoryDao.unlockExpiredCapsules(System.currentTimeMillis())
    }

    suspend fun getMemoriesNearLocation(lat: Double, lng: Double, radius: Double = 0.01): List<Memory> {
        return memoryDao.getMemoriesNearLocation(lat, lng, radius).map { it.toDomain() }
    }

    fun getTotalMemoryCount(): Flow<Int> = memoryDao.getTotalMemoryCount()

    fun getTotalCapsuleCount(): Flow<Int> = memoryDao.getTotalCapsuleCount()

    fun getMemoriesBetweenDates(startTime: Long, endTime: Long): Flow<List<Memory>> {
        return memoryDao.getMemoriesBetweenDates(startTime, endTime).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getAllLocations(): List<Pair<Double, Double>> {
        return memoryDao.getAllLocations().map { it.latitude to it.longitude }
    }

    suspend fun getMemoryCountAtLocation(lat: Double, lng: Double): Int {
        return memoryDao.getMemoryCountAtLocation(lat, lng)
    }

    private fun MemoryEntity.toDomain(): Memory {
        return Memory(
            memoryId = memoryId,
            title = title,
            description = description,
            audioPath = audioPath,
            imagePath = imagePath,
            videoPath = videoPath,
            latitude = latitude,
            longitude = longitude,
            createdAt = createdAt,
            isCapsule = isCapsule,
            unlockDate = unlockDate,
            isLocked = isLocked,
            isSynced = isSynced
        )
    }

    private fun Memory.toEntity(): MemoryEntity {
        return MemoryEntity(
            memoryId = memoryId,
            title = title,
            description = description,
            audioPath = audioPath,
            imagePath = imagePath,
            videoPath = videoPath,
            latitude = latitude,
            longitude = longitude,
            createdAt = createdAt,
            isCapsule = isCapsule,
            unlockDate = unlockDate,
            isLocked = isLocked,
            isSynced = isSynced
        )
    }
}
