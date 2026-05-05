package com.memorra.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MerorraApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val capsuleChannel = NotificationChannel(
                CAPSULE_CHANNEL_ID,
                "Memory Capsules",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications when time-locked memory capsules are unlocked"
            }

            val recallChannel = NotificationChannel(
                RECALL_CHANNEL_ID,
                "Memory Recall",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications when you revisit a location with saved memories"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(capsuleChannel)
            notificationManager.createNotificationChannel(recallChannel)
        }
    }

    companion object {
        const val CAPSULE_CHANNEL_ID = "capsule_unlock_channel"
        const val RECALL_CHANNEL_ID = "memory_recall_channel"
    }
}
