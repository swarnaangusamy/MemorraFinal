package com.memorra.app.presentation.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.memorra.app.presentation.ui.screens.*

@Composable
fun MerorraNavGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) +
                fadeIn(tween(300))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) +
                fadeOut(tween(300))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) +
                fadeIn(tween(300))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) +
                fadeOut(tween(300))
        }
    ) {
        composable(Screen.Pin.route) {
            PinScreen(
                onPinSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Pin.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToRecord = { navController.navigate(Screen.RecordMemory.route) },
                onNavigateToTimeline = { navController.navigate(Screen.Timeline.route) },
                onNavigateToMap = { navController.navigate(Screen.MapView.route) },
                onNavigateToCapsules = { navController.navigate(Screen.Capsules.route) },
                onNavigateToInsights = { navController.navigate(Screen.Insights.route) },
                onNavigateToMemory = { id ->
                    navController.navigate(Screen.MemoryDetail.createRoute(id))
                }
            )
        }

        composable(Screen.RecordMemory.route) {
            RecordMemoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onMemorySaved = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Timeline.route) {
            TimelineScreen(
                onNavigateBack = { navController.popBackStack() },
                onMemoryClick = { id ->
                    navController.navigate(Screen.MemoryDetail.createRoute(id))
                }
            )
        }

        composable(Screen.MapView.route) {
            MapViewScreen(
                onNavigateBack = { navController.popBackStack() },
                onMemoryClick = { id ->
                    navController.navigate(Screen.MemoryDetail.createRoute(id))
                }
            )
        }

        composable(Screen.Capsules.route) {
            CapsulesScreen(
                onNavigateBack = { navController.popBackStack() },
                onCreateCapsule = { navController.navigate(Screen.CreateCapsule.route) },
                onCapsuleClick = { id ->
                    navController.navigate(Screen.MemoryDetail.createRoute(id))
                }
            )
        }

        composable(Screen.CreateCapsule.route) {
            CreateCapsuleScreen(
                onNavigateBack = { navController.popBackStack() },
                onCapsuleSaved = { navController.popBackStack() }
            )
        }

        composable(Screen.Insights.route) {
            InsightsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.MemoryDetail.route,
            arguments = listOf(navArgument("memoryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val memoryId = backStackEntry.arguments?.getLong("memoryId") ?: 0L
            MemoryDetailScreen(
                memoryId = memoryId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
