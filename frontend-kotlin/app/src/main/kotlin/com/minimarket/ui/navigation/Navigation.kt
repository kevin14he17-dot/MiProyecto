package com.minimarket.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.composable
import com.minimarket.ui.screen.*

@Composable
fun MinimarketNavigation() {
    val navController = rememberNavController()
    val token = remember { mutableStateOf<String?>(null) }

    NavHost(
        navController = navController,
        startDestination = if (token.value == null) "login" else "dashboard"
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = { authToken ->
                    token.value = authToken
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("dashboard") {
            MainView(navController)
        }
    }
}

@Composable
fun MainView(navController: androidx.navigation.NavController) {
    var selectedScreen by remember { mutableStateOf("dashboard") }

    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf(
                    Triple("dashboard", "Dashboard", Icons.Default.Home),
                    Triple("pos", "POS", Icons.Default.ShoppingCart),
                    Triple("cash", "Caja", Icons.Default.AttachMoney),
                    Triple("inventory", "Stock", Icons.Default.Inventory2),
                    Triple("products", "Productos", Icons.Default.Package),
                    Triple("reports", "Reportes", Icons.Default.BarChart),
                    Triple("settings", "Config", Icons.Default.Settings)
                ).forEach { (route, label, icon) ->
                    NavigationBarItem(
                        selected = selectedScreen == route,
                        onClick = { selectedScreen = route },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        icon = { Icon(icon, label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedScreen) {
                "dashboard" -> DashboardScreen()
                "pos" -> POSScreen()
                "cash" -> CashDrawerScreen()
                "inventory" -> InventoryScreen()
                "products" -> ProductManagementScreen()
                "reports" -> ReportsScreen()
                "settings" -> SettingsScreen()
            }
        }
    }
}
