package com.memorra.app.data.worker

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.memorra.app.MerorraApplication
import com.memorra.app.R
import com.memorra.app.data.repository.MemoryRepository
import com.memorra.app.presentation.ui.MainActivity
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class CapsuleUnlockWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: MemoryRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val memoryId = inputData.getLong("memory_id", -1)
        if (memoryId == -1L) return Result.failure()

        try {
            // Unlock the memory
            repository.unlockMemory(memoryId)

            // Also unlock any other expired capsules
            repository.unlockExpiredCapsules()

            // Get memory details for notification
            val memory = repository.getMemoryById(memoryId)

            // Send notification
            memory?.let {
                sendUnlockNotification(it.title, it.memoryId)
            }

            return Result.success()
        } catch (e: Exception) {
            return Result.retry()
        }
    }

    private fun sendUnlockNotification(title: String, memoryId: Long) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to_memory", memoryId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, memoryId.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, MerorraApplication.CAPSULE_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("🔓 Memory Capsule Unlocked!")
            .setContentText("Your memory \"$title\" is now available to revisit.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(memoryId.toInt(), notification)
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }
}
