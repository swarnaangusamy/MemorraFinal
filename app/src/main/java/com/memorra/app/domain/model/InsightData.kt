package com.memorra.app.domain.model

data class InsightData(
    val totalMemories: Int = 0,
    val totalCapsules: Int = 0,
    val unlockedCapsules: Int = 0,
    val lockedCapsules: Int = 0,
    val uniqueLocations: Int = 0,
    val memoriesThisWeek: Int = 0,
    val memoriesThisMonth: Int = 0,
    val frequencyByDay: Map<String, Int> = emptyMap(),
    val locationDistribution: Map<String, Int> = emptyMap(),
    val blindSpots: List<BlindSpot> = emptyList()
)

data class BlindSpot(
    val latitude: Double,
    val longitude: Double,
    val visitCount: Int,
    val memoryCount: Int
)
