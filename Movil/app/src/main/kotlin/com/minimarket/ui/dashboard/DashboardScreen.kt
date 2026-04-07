package com.minimarket.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimarket.MainViewModel

// =============================================
// DASHBOARD SCREEN - Pantalla principal del menÃº
// PatrÃ³n del .md: LaunchedEffect para cargar datos
//                 navController para navegar
// =============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onIrProductos: () -> Unit,
    onIrVentas: () -> Unit,
    onIrInventario: () -> Unit,
    onLogout: () -> Unit
) {
    // Cargar datos al abrir pantalla (patrÃ³n del .md)
    LaunchedEffect(Unit) {
        viewModel.obtenerProductos()
        viewModel.obtenerCategorias()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ðŸ›’ MiniMarket") },
                actions = {
                    IconButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.Filled.ExitToApp, contentDescription = "Cerrar sesiÃ³n")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Saludo al usuario
            Text(
                text = "Hola, ${viewModel.nombreUsuario} ðŸ‘‹",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Â¿QuÃ© deseas hacer hoy?",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Tarjeta resumen de productos en stock
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Inventory,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${viewModel.listaProductos.size}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Productos registrados",
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "MÃ³dulos",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Fila de mÃ³dulos
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // MÃ³dulo Productos
                TarjetaModulo(
                    icono = Icons.Filled.ShoppingCart,
                    titulo = "Productos",
                    descripcion = "Ver catÃ¡logo",
                    modifier = Modifier.weight(1f),
                    onClick = onIrProductos
                )

                // MÃ³dulo Ventas
                TarjetaModulo(
                    icono = Icons.Filled.PointOfSale,
                    titulo = "Ventas",
                    descripcion = "Registrar ventas",
                    modifier = Modifier.weight(1f),
                    onClick = onIrVentas
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // MÃ³dulo Inventario
                TarjetaModulo(
                    icono = Icons.Filled.Inventory2,
                    titulo = "Inventario",
                    descripcion = "Gestionar stock",
                    modifier = Modifier.weight(1f),
                    onClick = onIrInventario
                )

                // Espaciador para balance visual
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // CategorÃ­as disponibles
            if (viewModel.listaCategorias.isNotEmpty()) {
                Text(
                    text = "CategorÃ­as",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(viewModel.listaCategorias) { categoria ->
                        AssistChip(
                            onClick = { },
                            label = { Text(categoria.category_name) }
                        )
                    }
                }
            }
        }
    }
}

// =============================================
// COMPONENTE: TarjetaModulo
// Reutilizable para cada mÃ³dulo del dashboard
// =============================================
@Composable
fun TarjetaModulo(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    titulo: String,
    descripcion: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(120.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icono,
                contentDescription = titulo,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(titulo, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(descripcion, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

