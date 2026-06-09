package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.UzhavanViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: UzhavanViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Read continuous user account status from SQLite local repository
                val user by viewModel.userState.collectAsState()
                var currentScreen by remember { mutableStateOf("dashboard") }

                if (user == null) {
                    // Onboarding process is active for unregistered devices
                    OnboardingScreen(viewModel = viewModel) {
                        currentScreen = "dashboard"
                    }
                } else {
                    val isTamil = user?.preferredLanguage == "Tamil"

                    // Multi screen selection template with Scaffold edge handling
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            NavigationBar(
                                modifier = Modifier.testTag("app_navigation_bar")
                            ) {
                                NavigationBarItem(
                                    selected = currentScreen == "dashboard",
                                    onClick = { currentScreen = "dashboard" },
                                    icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                                    label = { Text(if (isTamil) "முகப்பு" else "Home") },
                                    modifier = Modifier.testTag("nav_tab_dashboard")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "prices",
                                    onClick = { currentScreen = "prices" },
                                    icon = { Icon(Icons.Filled.TrendingUp, contentDescription = "Prices") },
                                    label = { Text(if (isTamil) "விலை" else "Price") },
                                    modifier = Modifier.testTag("nav_tab_prices")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "assistant",
                                    onClick = { currentScreen = "assistant" },
                                    icon = { Icon(Icons.Filled.Mic, contentDescription = "Voice Assistant") },
                                    label = { Text(if (isTamil) "குரல் AI" else "Voice AI") },
                                    modifier = Modifier.testTag("nav_tab_assistant")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "map",
                                    onClick = { currentScreen = "map" },
                                    icon = { Icon(Icons.Filled.Map, contentDescription = "Demand Map") },
                                    label = { Text(if (isTamil) "வரைபடம்" else "Map") },
                                    modifier = Modifier.testTag("nav_tab_map")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "buyers",
                                    onClick = { currentScreen = "buyers" },
                                    icon = { Icon(Icons.Filled.People, contentDescription = "Buyers") },
                                    label = { Text(if (isTamil) "வியாபாரி" else "Buyers") },
                                    modifier = Modifier.testTag("nav_tab_buyers")
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            AnimatedContent(
                                targetState = currentScreen,
                                transitionSpec = {
                                    (fadeIn() + slideInVertically { it / 3 }) togetherWith (fadeOut() + slideOutVertically { -it / 3 })
                                },
                                label = "sub_hubs_navigation"
                            ) { screen ->
                                when (screen) {
                                    "dashboard" -> DashboardScreen(
                                        viewModel = viewModel,
                                        onNavigateToPrices = { currentScreen = "prices" },
                                        onNavigateToAssistant = { currentScreen = "assistant" },
                                        onNavigateToBuyers = { currentScreen = "buyers" },
                                        onNavigateToMap = { currentScreen = "map" },
                                        onNavigateToNotifications = { currentScreen = "notifications" },
                                        onNavigateToProfile = { currentScreen = "profile" }
                                    )
                                    "prices" -> PriceScreen(viewModel = viewModel)
                                    "assistant" -> AssistantScreen(viewModel = viewModel)
                                    "map" -> MapScreen(viewModel = viewModel)
                                    "buyers" -> BuyerScreen(viewModel = viewModel)
                                    "notifications" -> NotificationsScreen(viewModel = viewModel)
                                    "profile" -> ProfileScreen(
                                        viewModel = viewModel,
                                        onLogout = { currentScreen = "dashboard" }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
