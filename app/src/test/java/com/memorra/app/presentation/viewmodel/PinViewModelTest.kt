package com.memorra.app.presentation.viewmodel

import com.memorra.app.data.service.PinManager
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PinViewModelTest {

    private lateinit var pinManager: PinManager
    private lateinit var viewModel: PinViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        pinManager = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state when no pin is set should show setup mode`() {
        every { pinManager.isPinSet() } returns false
        viewModel = PinViewModel(pinManager)

        val state = viewModel.uiState.value
        assertFalse(state.isPinSet)
        assertTrue(state.isSettingUp)
        assertFalse(state.isAuthenticated)
    }

    @Test
    fun `initial state when pin is set should show validate mode`() {
        every { pinManager.isPinSet() } returns true
        viewModel = PinViewModel(pinManager)

        val state = viewModel.uiState.value
        assertTrue(state.isPinSet)
        assertFalse(state.isSettingUp)
    }

    @Test
    fun `entering correct pin should authenticate`() {
        every { pinManager.isPinSet() } returns true
        every { pinManager.validatePin("1234") } returns true
        viewModel = PinViewModel(pinManager)

        "1234".forEach { viewModel.onDigitEntered(it.toString()) }

        assertTrue(viewModel.uiState.value.isAuthenticated)
    }

    @Test
    fun `entering incorrect pin should show error`() {
        every { pinManager.isPinSet() } returns true
        every { pinManager.validatePin("1111") } returns false
        viewModel = PinViewModel(pinManager)

        "1111".forEach { viewModel.onDigitEntered(it.toString()) }

        assertNotNull(viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isAuthenticated)
        assertEquals("", viewModel.uiState.value.enteredPin)
    }

    @Test
    fun `setting up pin with matching confirmation should succeed`() {
        every { pinManager.isPinSet() } returns false
        every { pinManager.setPin("1234") } returns true
        viewModel = PinViewModel(pinManager)

        // Enter PIN
        "1234".forEach { viewModel.onDigitEntered(it.toString()) }
        assertTrue(viewModel.uiState.value.isConfirming)

        // Confirm PIN
        "1234".forEach { viewModel.onDigitEntered(it.toString()) }
        assertTrue(viewModel.uiState.value.isAuthenticated)
        verify { pinManager.setPin("1234") }
    }

    @Test
    fun `setting up pin with mismatched confirmation should show error`() {
        every { pinManager.isPinSet() } returns false
        viewModel = PinViewModel(pinManager)

        "1234".forEach { viewModel.onDigitEntered(it.toString()) }
        "5678".forEach { viewModel.onDigitEntered(it.toString()) }

        assertNotNull(viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isConfirming)
    }

    @Test
    fun `delete digit should remove last entered digit`() {
        every { pinManager.isPinSet() } returns true
        viewModel = PinViewModel(pinManager)

        viewModel.onDigitEntered("1")
        viewModel.onDigitEntered("2")
        assertEquals("12", viewModel.uiState.value.enteredPin)

        viewModel.onDeleteDigit()
        assertEquals("1", viewModel.uiState.value.enteredPin)
    }
}
