package com.memorra.app.domain.usecase

import com.memorra.app.data.repository.MemoryRepository
import com.memorra.app.domain.model.InsightData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

class GetInsightsUseCase @Inject constructor(
    private val repository: MemoryRepository
) {
    operator fun invoke(): Flow<InsightData> {
        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance()

        // Start of this week (Monday)
        calendar.timeInMillis = now
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val weekStart = calendar.timeInMillis

        // Start of this month
        calendar.timeInMillis = now
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val monthStart = calendar.timeInMillis

        return combine(
            repository.getAllMemories(),
            repository.getAllCapsules(),
            repository.getMemoriesBetweenDates(weekStart, now),
            repository.getMemoriesBetweenDates(monthStart, now)
        ) { allMemories, capsules, weekMemories, monthMemories ->
            val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
            val frequencyByDay = allMemories.groupBy { dayFormat.format(Date(it.createdAt)) }
                .mapValues { it.value.size }

            val locationDistribution = allMemories.groupBy {
                String.format(Locale.US, "%.2f,%.2f", it.latitude, it.longitude)
            }.mapValues { it.value.size }

            InsightData(
                totalMemories = allMemories.size,
                totalCapsules = capsules.size,
                unlockedCapsules = capsules.count { !it.isLocked },
                lockedCapsules = capsules.count { it.isLocked },
                uniqueLocations = locationDistribution.size,
                memoriesThisWeek = weekMemories.size,
                memoriesThisMonth = monthMemories.size,
                frequencyByDay = frequencyByDay,
                locationDistribution = locationDistribution
            )
        }
    }
}
