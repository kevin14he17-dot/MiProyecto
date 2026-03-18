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
import com.minimarket.ui.viewmodel.ProductViewModel
import com.minimarket.ui.components.*

@Composable
fun ProductManagementScreen(viewModel: ProductViewModel = viewModel()) {
    val products by viewModel.products.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val success by viewModel.success.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<Int?>(null) }
    var searchTerm by remember { mutableStateOf("") }

    var name by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var costPrice by remember { mutableStateOf("") }
    var sellingPrice by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val filteredProducts = products.filter { product ->
        product.productName.contains(searchTerm, ignoreCase = true) ||
        product.barcode.contains(searchTerm, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Productos", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = { showDialog = true }) {
                Text("+ Nuevo")
            }
        }

        TextField(
            value = searchTerm,
            onValueChange = { searchTerm = it },
            label = { Text("Buscar...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            singleLine = true
        )

        if (error != null) ErrorMessage(error ?: "Error")
        if (success != null) SuccessMessage(success ?: "Éxito")

        if (isLoading) {
            LoadingSpinner()
        } else {
            LazyColumn {
                items(filteredProducts) { product ->
                    Card(modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.productName, style = MaterialTheme.typography.bodyLarge)
                                Text("S/. ${String.format("%.2f", product.sellingPrice)}", style = MaterialTheme.typography.bodySmall)
                                Text("Stock: ${product.stockActual}", style = MaterialTheme.typography.labelSmall)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(onClick = { }, modifier = Modifier.size(36.dp)) {
                                    Text("✎")
                                }
                                Button(
                                    onClick = {
                                        productToDelete = product.productId
                                        showDeleteDialog = true
                                    },
                                    modifier = Modifier.size(36.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Text("✕")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Nuevo Producto") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextField(
                        value = barcode,
                        onValueChange = { barcode = it },
                        label = { Text("Código") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextField(
                        value = costPrice,
                        onValueChange = { costPrice = it },
                        label = { Text("Costo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextField(
                        value = sellingPrice,
                        onValueChange = { sellingPrice = it },
                        label = { Text("Precio Venta") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextField(
                        value = stock,
                        onValueChange = { stock = it },
                        label = { Text("Stock") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.createProduct(
                        name,
                        barcode,
                        costPrice.toDoubleOrNull() ?: 0.0,
                        sellingPrice.toDoubleOrNull() ?: 0.0,
                        stock.toIntOrNull() ?: 0,
                        description
                    )
                    showDialog = false
                    name = ""
                    barcode = ""
                    costPrice = ""
                    sellingPrice = ""
                    stock = ""
                    description = ""
                }) {
                    Text("Crear")
                }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showDeleteDialog && productToDelete != null) {
        ConfirmDeleteModal(
            itemName = filteredProducts.find { it.productId == productToDelete }?.productName ?: "Producto",
            onConfirm = {
                viewModel.deleteProduct(productToDelete ?: 0)
                showDeleteDialog = false
                productToDelete = null
            },
            onDismiss = {
                showDeleteDialog = false
                productToDelete = null
            }
        )
    }
}

@Composable
private fun rememberScrollState(): androidx.compose.foundation.ScrollState {
    return remember { androidx.compose.foundation.ScrollState(0) }
}
