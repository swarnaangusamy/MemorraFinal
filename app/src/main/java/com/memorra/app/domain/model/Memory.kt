package com.memorra.app.domain.model

data class Memory(
    val memoryId: Long = 0,
    val title: String,
    val description: String,
    val audioPath: String,
    val imagePath: String? = null,
    val videoPath: String? = null,
    val latitude: Double,
    val longitude: Double,
    val createdAt: Long = System.currentTimeMillis(),
    val isCapsule: Boolean = false,
    val unlockDate: Long? = null,
    val isLocked: Boolean = false,
    val isSynced: Boolean = false
) {
    val isAccessible: Boolean
        get() = !isLocked || (unlockDate != null && unlockDate <= System.currentTimeMillis())

    val formattedDate: String
        get() {
            val sdf = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
            return sdf.format(java.util.Date(createdAt))
        }

    val formattedTime: String
        get() {
            val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
            return sdf.format(java.util.Date(createdAt))
        }

    val formattedUnlockDate: String?
        get() = unlockDate?.let {
            val sdf = java.text.SimpleDateFormat("MMM dd, yyyy hh:mm a", java.util.Locale.getDefault())
            sdf.format(java.util.Date(it))
        }

    val daysUntilUnlock: Long?
        get() = unlockDate?.let {
            val diff = it - System.currentTimeMillis()
            if (diff > 0) diff / (1000 * 60 * 60 * 24) else 0
        }
}
