package com.memorra.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorra.app.data.service.AudioService
import com.memorra.app.domain.model.Memory
import com.memorra.app.domain.usecase.DeleteMemoryUseCase
import com.memorra.app.domain.usecase.GetMemoryByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MemoryDetailUiState(
    val memory: Memory? = null,
    val isPlaying: Boolean = false,
    val playbackProgress: Float = 0f,
    val playbackPosition: String = "00:00",
    val playbackDuration: String = "00:00",
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false
)

@HiltViewModel
class MemoryDetailViewModel @Inject constructor(
    private val getMemoryById: GetMemoryByIdUseCase,
    private val deleteMemory: DeleteMemoryUseCase,
    private val audioService: AudioService
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemoryDetailUiState())
    val uiState: StateFlow<MemoryDetailUiState> = _uiState.asStateFlow()

    private var progressJob: Job? = null

    fun loadMemory(memoryId: Long) {
        viewModelScope.launch {
            getMemoryById.asFlow(memoryId).collect { memory ->
                _uiState.value = _uiState.value.copy(
                    memory = memory,
                    isLoading = false
                )
            }
        }
    }

    fun togglePlayback() {
        val memory = _uiState.value.memory ?: return

        if (_uiState.value.isPlaying) {
            audioService.pausePlayback()
            progressJob?.cancel()
            _uiState.value = _uiState.value.copy(isPlaying = false)
        } else {
            if (audioService.isPlaying) {
                audioService.resumePlayback()
            } else {
                audioService.startPlayback(memory.audioPath) {
                    _uiState.value = _uiState.value.copy(
                        isPlaying = false,
                        playbackProgress = 0f,
                        playbackPosition = "00:00"
                    )
                    progressJob?.cancel()
                }
            }
            _uiState.value = _uiState.value.copy(isPlaying = true)
            startProgressTracking()
        }
    }

    private fun startProgressTracking() {
        progressJob = viewModelScope.launch {
            while (true) {
                delay(200)
                val position = audioService.getPlaybackPosition()
                val duration = audioService.getPlaybackDuration()
                val progress = if (duration > 0) position.toFloat() / duration else 0f

                _uiState.value = _uiState.value.copy(
                    playbackProgress = progress,
                    playbackPosition = formatTime(position),
                    playbackDuration = formatTime(duration)
                )
            }
        }
    }

    fun seekTo(progress: Float) {
        val duration = audioService.getPlaybackDuration()
        audioService.seekTo((progress * duration).toInt())
    }

    fun deleteCurrentMemory() {
        val memory = _uiState.value.memory ?: return
        viewModelScope.launch {
            deleteMemory(memory)
            _uiState.value = _uiState.value.copy(isDeleted = true)
        }
    }

    private fun formatTime(millis: Int): String {
        val seconds = (millis / 1000) % 60
        val minutes = (millis / (1000 * 60)) % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onCleared() {
        super.onCleared()
        progressJob?.cancel()
        audioService.stopPlayback()
    }
}
