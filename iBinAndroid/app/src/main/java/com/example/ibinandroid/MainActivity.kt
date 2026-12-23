package com.example.ibinandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ibinandroid.ui.auth.LoginScreen
import com.example.ibinandroid.ui.dashboard.DashboardScreen
import com.example.ibinandroid.ui.history.HistoryScreen
import com.example.ibinandroid.ui.profile.ProfileScreen
import com.example.ibinandroid.ui.stats.StatisticsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    AppRoot()
                }
            }
        }
    }
}

@Composable
fun AppRoot() {
    var isLoggedIn by remember { mutableStateOf(false) }

    if (!isLoggedIn) {
        LoginScreen(onLoginSuccess = { isLoggedIn = true })
    } else {
        AppNavigation(onLogout = { isLoggedIn = false })
    }
}

@Composable
fun AppNavigation(onLogout: () -> Unit) {
    val navController = rememberNavController()
    val items = listOf(
        NavItem("Home", "dashboard"),
        NavItem("History", "history"),
        NavItem("Profile", "profile")
    )
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in items.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    items.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(item.label.take(1)) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") { DashboardScreen() }
            composable("history") {
                HistoryScreen(onOpenStats = { navController.navigate("stats") })
            }
            composable("stats") {
                StatisticsScreen(onBack = { navController.popBackStack() })
            }
            composable("profile") {
                ProfileScreen(onLogout = onLogout)
            }
        }
    }
}

data class NavItem(val label: String, val route: String)