package com.minimarket

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.minimarket.ui.dashboard.DashboardScreen
import com.minimarket.ui.inventario.InventarioScreen
import com.minimarket.ui.login.LoginScreen
import com.minimarket.ui.productos.ProductosScreen
import com.minimarket.ui.ventas.VentasScreen

// =============================================
// MAIN ACTIVITY - Punto de entrada de la app
// Patrón EXACTO del .md de referencia:
//   - setContent { } con Compose
//   - NavHost con rutas
//   - ViewModel compartido entre pantallas
// =============================================

class MainActivity : ComponentActivity() {

    // ViewModel compartido - patrón del .md
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface {
                    // NavController - patrón del .md
                    val navController = rememberNavController()

                    // NavHost define todas las rutas - patrón del .md
                    NavHost(
                        navController = navController,
                        startDestination = "login"
                    ) {

                        // Ruta: Login
                        composable("login") {
                            LoginScreen(
                                viewModel = viewModel,
                                onLoginExitoso = {
                                    navController.navigate("dashboard") {
                                        // Limpiar back stack - no volver al login
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // Ruta: Dashboard (menú principal)
                        composable("dashboard") {
                            DashboardScreen(
                                viewModel = viewModel,
                                onIrProductos = { navController.navigate("productos") },
                                onIrVentas = { navController.navigate("ventas") },
                                onIrInventario = { navController.navigate("inventario") },
                                onLogout = {
                                    navController.navigate("login") {
                                        popUpTo("dashboard") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // Ruta: Productos
                        composable("productos") {
                            ProductosScreen(
                                viewModel = viewModel,
                                onVolver = { navController.popBackStack() },
                                onAgregarAlCarrito = { id, cantidad ->
                                    viewModel.agregarAlCarrito(id, cantidad)
                                }
                        composable("ventas") {
                            VentasScreen(
                                viewModel = viewModel,
                                onVolver = { navController.popBackStack() }
                            )
                        }

                        // Ruta: Inventario
                        composable("inventario") {
                            InventarioScreen(
                                viewModel = viewModel,
                                onVolver = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
