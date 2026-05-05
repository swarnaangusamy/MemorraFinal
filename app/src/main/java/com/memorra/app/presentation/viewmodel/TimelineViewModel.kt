package com.memorra.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorra.app.domain.model.Memory
import com.memorra.app.domain.usecase.GetTimelineMemoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class TimelineUiState(
    val groupedMemories: Map<String, List<Memory>> = emptyMap(),
    val isLoading: Boolean = true
)

@HiltViewModel
class TimelineViewModel @Inject constructor(
    private val getTimelineMemories: GetTimelineMemoriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimelineUiState())
    val uiState: StateFlow<TimelineUiState> = _uiState.asStateFlow()

    init {
        loadTimeline()
    }

    private fun loadTimeline() {
        viewModelScope.launch {
            getTimelineMemories().collect { memories ->
                val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
                val grouped = memories.groupBy { dateFormat.format(Date(it.createdAt)) }
                _uiState.value = TimelineUiState(
                    groupedMemories = grouped,
                    isLoading = false
                )
            }
        }
    }
}
