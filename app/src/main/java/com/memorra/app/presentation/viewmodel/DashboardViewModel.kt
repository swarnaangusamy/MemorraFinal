package com.memorra.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorra.app.data.repository.MemoryRepository
import com.memorra.app.domain.model.Memory
import com.memorra.app.domain.usecase.GetAccessibleMemoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val recentMemories: List<Memory> = emptyList(),
    val totalMemories: Int = 0,
    val totalCapsules: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: MemoryRepository,
    private val getAccessibleMemories: GetAccessibleMemoriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            combine(
                getAccessibleMemories(),
                repository.getTotalMemoryCount(),
                repository.getTotalCapsuleCount()
            ) { memories, totalCount, capsuleCount ->
                DashboardUiState(
                    recentMemories = memories.take(5),
                    totalMemories = totalCount,
                    totalCapsules = capsuleCount,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
}
