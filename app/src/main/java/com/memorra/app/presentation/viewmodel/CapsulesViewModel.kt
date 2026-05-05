package com.memorra.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorra.app.domain.model.Memory
import com.memorra.app.domain.usecase.GetCapsulesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CapsulesUiState(
    val lockedCapsules: List<Memory> = emptyList(),
    val unlockedCapsules: List<Memory> = emptyList(),
    val selectedTab: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class CapsulesViewModel @Inject constructor(
    private val getCapsulesUseCase: GetCapsulesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CapsulesUiState())
    val uiState: StateFlow<CapsulesUiState> = _uiState.asStateFlow()

    init {
        loadCapsules()
    }

    private fun loadCapsules() {
        viewModelScope.launch {
            combine(
                getCapsulesUseCase.getLocked(),
                getCapsulesUseCase.getUnlocked()
            ) { locked, unlocked ->
                CapsulesUiState(
                    lockedCapsules = locked,
                    unlockedCapsules = unlocked,
                    selectedTab = _uiState.value.selectedTab,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun onTabSelected(tab: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }
}
