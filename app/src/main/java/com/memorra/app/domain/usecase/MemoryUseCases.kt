package com.memorra.app.domain.usecase

import com.memorra.app.data.repository.MemoryRepository
import com.memorra.app.domain.model.Memory
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllMemoriesUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    operator fun invoke(): Flow<List<Memory>> = repository.getAllMemories()
}

class GetAccessibleMemoriesUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    operator fun invoke(): Flow<List<Memory>> = repository.getAccessibleMemories()
}

class GetMemoryByIdUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    suspend operator fun invoke(id: Long): Memory? = repository.getMemoryById(id)
    fun asFlow(id: Long): Flow<Memory?> = repository.getMemoryByIdFlow(id)
}

class SaveMemoryUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    suspend operator fun invoke(memory: Memory): Long = repository.insertMemory(memory)
}

class UpdateMemoryUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    suspend operator fun invoke(memory: Memory) = repository.updateMemory(memory)
}

class DeleteMemoryUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    suspend operator fun invoke(memory: Memory) = repository.deleteMemory(memory)
}

class GetCapsulesUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    fun getAll(): Flow<List<Memory>> = repository.getAllCapsules()
    fun getLocked(): Flow<List<Memory>> = repository.getLockedCapsules()
    fun getUnlocked(): Flow<List<Memory>> = repository.getUnlockedCapsules()
}

class UnlockMemoryUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    suspend operator fun invoke(id: Long) = repository.unlockMemory(id)
}

class GetNearbyMemoriesUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    suspend operator fun invoke(lat: Double, lng: Double, radius: Double = 0.01): List<Memory> {
        return repository.getMemoriesNearLocation(lat, lng, radius)
    }
}

class GetTimelineMemoriesUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    operator fun invoke(): Flow<List<Memory>> = repository.getNonCapsuleMemories()
}
