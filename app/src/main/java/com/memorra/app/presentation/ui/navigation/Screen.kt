package com.memorra.app.presentation.ui.navigation

sealed class Screen(val route: String) {
    object Pin : Screen("pin")
    object Dashboard : Screen("dashboard")
    object RecordMemory : Screen("record_memory")
    object Timeline : Screen("timeline")
    object MapView : Screen("map_view")
    object Capsules : Screen("capsules")
    object CreateCapsule : Screen("create_capsule")
    object Insights : Screen("insights")
    object MemoryDetail : Screen("memory_detail/{memoryId}") {
        fun createRoute(memoryId: Long) = "memory_detail/$memoryId"
    }
}
