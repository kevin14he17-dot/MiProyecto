package com.minimarket.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.minimarket.ui.viewmodel.DashboardViewModel
import com.minimarket.ui.components.LoadingSpinner
import com.minimarket.ui.components.ErrorMessage
import com.minimarket.utils.FormatUtils

@Composable
fun DashboardScreen(viewModel: DashboardViewModel = viewModel()) {
    val summary by viewModel.summary.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            "Dashboard",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        if (isLoading) {
            LoadingSpinner()
        } else if (error != null) {
            ErrorMessage(error ?: "Error desconocido")
        } else {
            summary?.let { data ->
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        KpiCard(
                            title = "Total Ventas",
                            value = FormatUtils.formatCurrency(data.totalVentasMoneda),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    item {
                        KpiCard(
                            title = "Transacciones",
                            value = data.totalVentas.toString(),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    item {
                        KpiCard(
                            title = "Productos",
                            value = data.totalProductos.toString(),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    item {
                        KpiCard(
                            title = "Stock Crítico",
                            value = data.productosCriticos.toString(),
                            color = if (data.productosCriticos > 0) 
                                MaterialTheme.colorScheme.error 
                            else 
                                MaterialTheme.colorScheme.surface
                        )
                    }
                    item {
                        KpiCard(
                            title = "Ticket Promedio",
                            value = FormatUtils.formatCurrency(data.ticketPromedio),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KpiCard(title: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                color = color,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
