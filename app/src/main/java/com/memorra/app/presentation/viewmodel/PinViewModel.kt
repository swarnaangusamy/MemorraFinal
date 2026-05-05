package com.memorra.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorra.app.data.service.PinManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PinUiState(
    val isPinSet: Boolean = false,
    val enteredPin: String = "",
    val confirmedPin: String = "",
    val isSettingUp: Boolean = false,
    val isConfirming: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false
)

@HiltViewModel
class PinViewModel @Inject constructor(
    private val pinManager: PinManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PinUiState())
    val uiState: StateFlow<PinUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = _uiState.value.copy(
            isPinSet = pinManager.isPinSet(),
            isSettingUp = !pinManager.isPinSet()
        )
    }

    fun onDigitEntered(digit: String) {
        val current = _uiState.value
        val newPin = if (current.isConfirming) {
            current.confirmedPin + digit
        } else {
            current.enteredPin + digit
        }

        if (current.isConfirming) {
            _uiState.value = current.copy(confirmedPin = newPin, error = null)
            if (newPin.length == 4) {
                confirmPin(newPin)
            }
        } else {
            _uiState.value = current.copy(enteredPin = newPin, error = null)
            if (newPin.length == 4) {
                if (current.isSettingUp) {
                    _uiState.value = _uiState.value.copy(isConfirming = true)
                } else {
                    validatePin(newPin)
                }
            }
        }
    }

    fun onDeleteDigit() {
        val current = _uiState.value
        if (current.isConfirming && current.confirmedPin.isNotEmpty()) {
            _uiState.value = current.copy(confirmedPin = current.confirmedPin.dropLast(1))
        } else if (current.enteredPin.isNotEmpty()) {
            _uiState.value = current.copy(enteredPin = current.enteredPin.dropLast(1))
        }
    }

    private fun validatePin(pin: String) {
        if (pinManager.validatePin(pin)) {
            _uiState.value = _uiState.value.copy(isAuthenticated = true, error = null)
        } else {
            _uiState.value = _uiState.value.copy(
                enteredPin = "",
                error = "Incorrect PIN. Try again."
            )
        }
    }

    private fun confirmPin(confirmPin: String) {
        val original = _uiState.value.enteredPin
        if (original == confirmPin) {
            pinManager.setPin(original)
            _uiState.value = _uiState.value.copy(isAuthenticated = true, error = null)
        } else {
            _uiState.value = _uiState.value.copy(
                confirmedPin = "",
                enteredPin = "",
                isConfirming = false,
                error = "PINs don't match. Please try again."
            )
        }
    }
}
