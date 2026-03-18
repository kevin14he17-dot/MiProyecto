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
import com.minimarket.ui.viewmodel.InventoryViewModel
import com.minimarket.ui.components.LoadingSpinner
import com.minimarket.ui.components.ErrorMessage

@Composable
fun InventoryScreen(viewModel: InventoryViewModel = viewModel()) {
    val inventory by viewModel.inventory.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    var searchTerm by remember { mutableStateOf("") }
    var currentPage by remember { mutableStateOf(1) }
    val itemsPerPage = 10

    val filteredInventory = inventory.filter { item ->
        item.productName.contains(searchTerm, ignoreCase = true) ||
        item.barcode.contains(searchTerm, ignoreCase = true)
    }

    val paginatedInventory = filteredInventory.drop((currentPage - 1) * itemsPerPage)
        .take(itemsPerPage)

    val totalPages = (filteredInventory.size + itemsPerPage - 1) / itemsPerPage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            "Stock de Inventario",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        TextField(
            value = searchTerm,
            onValueChange = { newSearch ->
                searchTerm = newSearch
                currentPage = 1
            },
            label = { Text("Buscar por nombre o código") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            singleLine = true
        )

        if (isLoading) {
            LoadingSpinner()
        } else if (error != null) {
            ErrorMessage(error ?: "Error desconocido")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(paginatedInventory) { item ->
                    val status = when {
                        item.stockActual == 0 -> "AGOTADO"
                        item.stockActual <= item.stockMinimo -> "CRÍTICO"
                        else -> "NORMAL"
                    }

                    val statusColor = when(status) {
                        "AGOTADO" -> MaterialTheme.colorScheme.error
                        "CRÍTICO" -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.primary
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.productName, style = MaterialTheme.typography.bodyLarge)
                                Text("Código: ${item.barcode}", style = MaterialTheme.typography.bodySmall)
                                Row(
                                    modifier = Modifier.padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text("Stock: ${item.stockActual}", style = MaterialTheme.typography.labelSmall)
                                    Text("Mín: ${item.stockMinimo}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Text(
                                status,
                                color = statusColor,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { currentPage = (currentPage - 1).coerceAtLeast(1) },
                    enabled = currentPage > 1
                ) {
                    Text("◀ Anterior")
                }

                Text(
                    "Página $currentPage de $totalPages",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Button(
                    onClick = { currentPage = (currentPage + 1).coerceAtMost(totalPages) },
                    enabled = currentPage < totalPages
                ) {
                    Text("Siguiente ▶")
                }
            }
        }
    }
}
