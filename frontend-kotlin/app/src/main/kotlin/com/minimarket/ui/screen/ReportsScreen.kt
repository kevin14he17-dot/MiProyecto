package com.minimarket.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.minimarket.ui.viewmodel.ReportsViewModel
import com.minimarket.ui.components.LoadingSpinner
import com.minimarket.ui.components.ErrorMessage

@Composable
fun ReportsScreen(viewModel: ReportsViewModel = viewModel()) {
    val salesReport by viewModel.salesReport.collectAsState()
    val topProducts by viewModel.topProducts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    var selectedDays by remember { mutableStateOf(7) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            "Reportes",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(7 to "7 días", 30 to "30 días", 365 to "1 año").forEach { (days, label) ->
                Button(
                    onClick = { 
                        selectedDays = days
                        viewModel.loadReports(days)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedDays == days) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text(label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        if (isLoading) {
            LoadingSpinner()
        } else if (error != null) {
            ErrorMessage(error ?: "Error desconocido")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Text(
                        "Productos Más Vendidos",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(topProducts.take(5)) { product ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(product.productName, style = MaterialTheme.typography.bodySmall)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Cantidad: ${product.totalVendido}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    "Total: S/. ${String.format("%.2f", product.montoTotal)}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }

                if (topProducts.isEmpty()) {
                    item {
                        Text(
                            "Sin datos disponibles",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
