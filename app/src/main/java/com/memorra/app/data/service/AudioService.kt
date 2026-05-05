package com.memorra.app.data.service

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioService @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var currentFilePath: String? = null
    var isRecording: Boolean = false
        private set
    var isPlaying: Boolean = false
        private set

    private var onPlaybackComplete: (() -> Unit)? = null

    fun startRecording(): String {
        val audioDir = File(context.filesDir, "audio")
        if (!audioDir.exists()) audioDir.mkdirs()

        val fileName = "memory_${System.currentTimeMillis()}.m4a"
        val file = File(audioDir, fileName)
        currentFilePath = file.absolutePath

        recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(44100)
            setAudioEncodingBitRate(128000)
            setOutputFile(currentFilePath)
            try {
                prepare()
                start()
                isRecording = true
            } catch (e: IOException) {
                e.printStackTrace()
                isRecording = false
            }
        }

        return currentFilePath ?: ""
    }

    fun stopRecording(): String {
        try {
            recorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        recorder = null
        isRecording = false
        return currentFilePath ?: ""
    }

    fun startPlayback(filePath: String, onComplete: (() -> Unit)? = null) {
        stopPlayback()
        onPlaybackComplete = onComplete

        player = MediaPlayer().apply {
            try {
                setDataSource(filePath)
                prepare()
                start()
                this@AudioService.isPlaying = true
                setOnCompletionListener {
                    this@AudioService.isPlaying = false
                    onPlaybackComplete?.invoke()
                }
            } catch (e: IOException) {
                e.printStackTrace()
                this@AudioService.isPlaying = false
            }
        }
    }

    fun stopPlayback() {
        try {
            player?.apply {
                if (isPlaying) {
                    stop()
                }
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        player = null
        isPlaying = false
    }

    fun pausePlayback() {
        try {
            player?.pause()
            isPlaying = false
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun resumePlayback() {
        try {
            player?.start()
            isPlaying = true
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getPlaybackPosition(): Int = player?.currentPosition ?: 0

    fun getPlaybackDuration(): Int = player?.duration ?: 0

    fun seekTo(position: Int) {
        player?.seekTo(position)
    }

    fun getRecordingAmplitude(): Int {
        return try {
            recorder?.maxAmplitude ?: 0
        } catch (_: Exception) {
            0
        }
    }

    fun release() {
        stopRecording()
        stopPlayback()
    }
}
