package com.memorra.app.presentation.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.memorra.app.presentation.components.*
import com.memorra.app.presentation.ui.theme.*
import com.memorra.app.presentation.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToRecord: () -> Unit,
    onNavigateToTimeline: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToCapsules: () -> Unit,
    onNavigateToInsights: () -> Unit,
    onNavigateToMemory: (Long) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToRecord,
                containerColor = PrimaryLight,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Record Memory",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    PrimaryLight.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                        .statusBarsPadding()
                ) {
                    Column {
                        Text(
                            text = "Good ${getGreeting()} 👋",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Your Memories",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Stats Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = "Memories",
                        value = "${uiState.totalMemories}",
                        icon = Icons.Rounded.AutoAwesome,
                        color = PrimaryLight,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = "Capsules",
                        value = "${uiState.totalCapsules}",
                        icon = Icons.Rounded.Lock,
                        color = SecondaryLight,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Feature Grid
            item {
                SectionHeader(title = "Explore")
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardFeatureCard(
                        title = "Timeline",
                        subtitle = "View all",
                        icon = Icons.Rounded.ViewTimeline,
                        gradientColors = listOf(GradientPurpleStart, GradientPurpleEnd),
                        onClick = onNavigateToTimeline,
                        modifier = Modifier
                            .weight(1f)
                            .height(130.dp)
                    )
                    DashboardFeatureCard(
                        title = "Map",
                        subtitle = "Explore",
                        icon = Icons.Rounded.Map,
                        gradientColors = listOf(GradientMintStart, GradientMintEnd),
                        onClick = onNavigateToMap,
                        modifier = Modifier
                            .weight(1f)
                            .height(130.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardFeatureCard(
                        title = "Capsules",
                        subtitle = "Time-locked",
                        icon = Icons.Rounded.Timer,
                        gradientColors = listOf(GradientPinkStart, GradientPinkEnd),
                        onClick = onNavigateToCapsules,
                        modifier = Modifier
                            .weight(1f)
                            .height(130.dp)
                    )
                    DashboardFeatureCard(
                        title = "Insights",
                        subtitle = "Analytics",
                        icon = Icons.Rounded.Insights,
                        gradientColors = listOf(AccentBlue, AccentBlue.copy(alpha = 0.6f)),
                        onClick = onNavigateToInsights,
                        modifier = Modifier
                            .weight(1f)
                            .height(130.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Recent Memories
            item {
                SectionHeader(
                    title = "Recent Memories",
                    action = {
                        TextButton(onClick = onNavigateToTimeline) {
                            Text("See All", color = PrimaryLight)
                        }
                    }
                )
            }

            if (uiState.recentMemories.isEmpty() && !uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🎙️", style = MaterialTheme.typography.displayLarge)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No memories yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Tap the mic button to record your first memory",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondaryLight
                            )
                        }
                    }
                }
            }

            items(uiState.recentMemories) { memory ->
                MemoryCard(
                    memory = memory,
                    onClick = { onNavigateToMemory(memory.memoryId) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun getGreeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Morning"
        hour < 17 -> "Afternoon"
        else -> "Evening"
    }
}
