package com.memorra.app.presentation.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.memorra.app.presentation.ui.navigation.MerorraNavGraph
import com.memorra.app.presentation.ui.navigation.Screen
import com.memorra.app.presentation.ui.theme.MemorraTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MemorraTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MerorraApp()
                }
            }
        }
    }
}

@Composable
fun MerorraApp() {
    val navController = rememberNavController()
    MerorraNavGraph(
        navController = navController,
        startDestination = Screen.Pin.route
    )
}
