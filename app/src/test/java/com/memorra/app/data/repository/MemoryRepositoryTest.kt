package com.memorra.app.data.repository

import com.memorra.app.data.local.dao.MemoryDao
import com.memorra.app.data.local.entity.MemoryEntity
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MemoryRepositoryTest {

    private lateinit var memoryDao: MemoryDao
    private lateinit var repository: MemoryRepository

    private val testEntity = MemoryEntity(
        memoryId = 1,
        title = "Test Memory",
        description = "Test description",
        audioPath = "/path/to/audio.m4a",
        imagePath = null,
        videoPath = null,
        latitude = 12.9716,
        longitude = 77.5946,
        createdAt = System.currentTimeMillis(),
        isCapsule = false,
        unlockDate = null,
        isLocked = false,
        isSynced = false
    )

    @Before
    fun setup() {
        memoryDao = mockk(relaxed = true)
        repository = MemoryRepository(memoryDao)
    }

    @Test
    fun `getAllMemories returns mapped domain objects`() = runTest {
        every { memoryDao.getAllMemories() } returns flowOf(listOf(testEntity))

        val result = repository.getAllMemories().first()

        assertEquals(1, result.size)
        assertEquals("Test Memory", result[0].title)
        assertEquals(12.9716, result[0].latitude, 0.0001)
    }

    @Test
    fun `insertMemory calls dao insert`() = runTest {
        coEvery { memoryDao.insertMemory(any()) } returns 1L

        val memory = com.memorra.app.domain.model.Memory(
            title = "New Memory",
            description = "Desc",
            audioPath = "/audio.m4a",
            latitude = 10.0,
            longitude = 20.0
        )

        val id = repository.insertMemory(memory)

        assertEquals(1L, id)
        coVerify { memoryDao.insertMemory(any()) }
    }

    @Test
    fun `getMemoryById returns null for non-existent memory`() = runTest {
        coEvery { memoryDao.getMemoryById(999) } returns null

        val result = repository.getMemoryById(999)
        assertNull(result)
    }

    @Test
    fun `unlockMemory calls dao unlock`() = runTest {
        repository.unlockMemory(1)
        coVerify { memoryDao.unlockMemory(1) }
    }

    @Test
    fun `getMemoriesNearLocation returns nearby memories`() = runTest {
        coEvery { memoryDao.getMemoriesNearLocation(any(), any(), any()) } returns listOf(testEntity)

        val result = repository.getMemoriesNearLocation(12.97, 77.59)

        assertEquals(1, result.size)
        assertEquals("Test Memory", result[0].title)
    }

    @Test
    fun `getCapsules returns capsule memories`() = runTest {
        val capsuleEntity = testEntity.copy(isCapsule = true, isLocked = true, unlockDate = System.currentTimeMillis() + 86400000)
        every { memoryDao.getAllCapsules() } returns flowOf(listOf(capsuleEntity))

        val result = repository.getAllCapsules().first()

        assertEquals(1, result.size)
        assertTrue(result[0].isCapsule)
        assertTrue(result[0].isLocked)
    }
}
