package com.memorra.app.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.memorra.app.data.repository.MemoryRepository
import com.memorra.app.data.service.AudioService
import com.memorra.app.data.service.LocationService
import com.memorra.app.data.worker.CapsuleUnlockWorker
import com.memorra.app.domain.model.Memory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class RecordMemoryUiState(
    val title: String = "",
    val description: String = "",
    val audioPath: String = "",
    val imagePath: String? = null,
    val videoPath: String? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val isRecording: Boolean = false,
    val recordingDuration: Long = 0,
    val hasRecorded: Boolean = false,
    val isCapsule: Boolean = false,
    val unlockDate: Long? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val locationFetched: Boolean = false,
    val amplitude: Float = 0f
)

@HiltViewModel
class RecordMemoryViewModel @Inject constructor(
    application: Application,
    private val repository: MemoryRepository,
    private val audioService: AudioService,
    private val locationService: LocationService
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(RecordMemoryUiState())
    val uiState: StateFlow<RecordMemoryUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        fetchLocation()
    }

    fun onTitleChanged(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun onDescriptionChanged(desc: String) {
        _uiState.value = _uiState.value.copy(description = desc)
    }

    fun startRecording() {
        try {
            val path = audioService.startRecording()
            _uiState.value = _uiState.value.copy(
                isRecording = true,
                audioPath = path,
                recordingDuration = 0,
                error = null
            )
            startTimer()
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(error = "Failed to start recording: ${e.message}")
        }
    }

    fun stopRecording() {
        timerJob?.cancel()
        val path = audioService.stopRecording()
        _uiState.value = _uiState.value.copy(
            isRecording = false,
            audioPath = path,
            hasRecorded = true
        )
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(100)
                _uiState.value = _uiState.value.copy(
                    recordingDuration = _uiState.value.recordingDuration + 100,
                    amplitude = (audioService.getRecordingAmplitude() / 32768f).coerceIn(0f, 1f)
                )
            }
        }
    }

    fun setImagePath(path: String) {
        _uiState.value = _uiState.value.copy(imagePath = path)
    }

    fun setVideoPath(path: String) {
        _uiState.value = _uiState.value.copy(videoPath = path)
    }

    fun setCapsuleMode(isCapsule: Boolean) {
        _uiState.value = _uiState.value.copy(isCapsule = isCapsule)
    }

    fun setUnlockDate(date: Long) {
        _uiState.value = _uiState.value.copy(unlockDate = date)
    }

    private fun fetchLocation() {
        viewModelScope.launch {
            try {
                val location = locationService.getCurrentLocation()
                location?.let {
                    _uiState.value = _uiState.value.copy(
                        latitude = it.latitude,
                        longitude = it.longitude,
                        locationFetched = true
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Could not fetch location"
                )
            }
        }
    }

    fun saveMemory() {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.value = state.copy(error = "Please enter a title")
            return
        }
        if (state.audioPath.isBlank()) {
            _uiState.value = state.copy(error = "Please record audio first")
            return
        }
        if (state.isCapsule && state.unlockDate == null) {
            _uiState.value = state.copy(error = "Please set an unlock date for the capsule")
            return
        }
        if (state.isCapsule && (state.unlockDate ?: 0) <= System.currentTimeMillis()) {
            _uiState.value = state.copy(error = "Unlock date must be in the future")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true)
            try {
                val memory = Memory(
                    title = state.title,
                    description = state.description,
                    audioPath = state.audioPath,
                    imagePath = state.imagePath,
                    videoPath = state.videoPath,
                    latitude = state.latitude,
                    longitude = state.longitude,
                    isCapsule = state.isCapsule,
                    unlockDate = state.unlockDate,
                    isLocked = state.isCapsule
                )
                val id = repository.insertMemory(memory)

                if (state.isCapsule && state.unlockDate != null) {
                    scheduleCapsuleUnlock(id, state.unlockDate)
                }

                _uiState.value = _uiState.value.copy(isSaving = false, isSaved = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = "Failed to save: ${e.message}"
                )
            }
        }
    }

    private fun scheduleCapsuleUnlock(memoryId: Long, unlockDate: Long) {
        val delay = unlockDate - System.currentTimeMillis()
        if (delay <= 0) return

        val workRequest = OneTimeWorkRequestBuilder<CapsuleUnlockWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("memory_id" to memoryId))
            .addTag("capsule_unlock_$memoryId")
            .build()

        WorkManager.getInstance(getApplication())
            .enqueueUniqueWork(
                "capsule_$memoryId",
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
    }

    fun formatDuration(millis: Long): String {
        val seconds = (millis / 1000) % 60
        val minutes = (millis / (1000 * 60)) % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        if (audioService.isRecording) {
            audioService.stopRecording()
        }
    }
}
