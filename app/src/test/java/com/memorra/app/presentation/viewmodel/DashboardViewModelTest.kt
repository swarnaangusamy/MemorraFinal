package com.memorra.app.presentation.viewmodel

import com.memorra.app.data.repository.MemoryRepository
import com.memorra.app.domain.model.Memory
import com.memorra.app.domain.usecase.GetAccessibleMemoriesUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private lateinit var repository: MemoryRepository
    private lateinit var getAccessibleMemories: GetAccessibleMemoriesUseCase
    private val testDispatcher = StandardTestDispatcher()

    private val testMemories = listOf(
        Memory(memoryId = 1, title = "Memory 1", description = "Desc 1", audioPath = "/a.m4a", latitude = 10.0, longitude = 20.0),
        Memory(memoryId = 2, title = "Memory 2", description = "Desc 2", audioPath = "/b.m4a", latitude = 11.0, longitude = 21.0)
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        getAccessibleMemories = mockk()
        every { getAccessibleMemories() } returns flowOf(testMemories)
        every { repository.getTotalMemoryCount() } returns flowOf(2)
        every { repository.getTotalCapsuleCount() } returns flowOf(0)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `dashboard loads memories and counts`() = runTest {
        val viewModel = DashboardViewModel(repository, getAccessibleMemories)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.recentMemories.size)
        assertEquals(2, state.totalMemories)
        assertEquals(0, state.totalCapsules)
    }

    @Test
    fun `dashboard limits recent memories to 5`() = runTest {
        val manyMemories = (1..10L).map {
            Memory(memoryId = it, title = "M$it", description = "", audioPath = "/a.m4a", latitude = 10.0, longitude = 20.0)
        }
        every { getAccessibleMemories() } returns flowOf(manyMemories)
        every { repository.getTotalMemoryCount() } returns flowOf(10)

        val viewModel = DashboardViewModel(repository, getAccessibleMemories)
        advanceUntilIdle()

        assertEquals(5, viewModel.uiState.value.recentMemories.size)
    }
}
