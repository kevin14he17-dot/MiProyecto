package com.minimarket.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PaymentModal(
    totalAmount: Double,
    onConfirm: (paidAmount: Double, change: Double) -> Unit,
    onDismiss: () -> Unit
) {
    var paidAmount by remember { mutableStateOf("") }
    var change by remember { mutableStateOf(0.0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Procesar Pago") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Total: S/. ${String.format("%.2f", totalAmount)}")

                TextField(
                    value = paidAmount,
                    onValueChange = { newValue ->
                        paidAmount = newValue
                        val paid = newValue.toDoubleOrNull() ?: 0.0
                        change = paid - totalAmount
                    },
                    label = { Text("Monto Pagado") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (paidAmount.isNotEmpty()) {
                    Text("Vuelto: S/. ${String.format("%.2f", change)}")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val paid = paidAmount.toDoubleOrNull() ?: 0.0
                    if (paid >= totalAmount) {
                        onConfirm(paid, change)
                        onDismiss()
                    }
                },
                enabled = paidAmount.isNotEmpty() && (paidAmount.toDoubleOrNull() ?: 0.0) >= totalAmount
            ) {
                Text("Confirmar Pago")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun ProductDetailsModal(
    productName: String,
    productBarcode: String,
    costPrice: Double,
    sellingPrice: Double,
    stockActual: Int,
    description: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Detalles del Producto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Nombre: $productName")
                Text("Código: $productBarcode")
                Text("Costo: S/. ${String.format("%.2f", costPrice)}")
                Text("Precio: S/. ${String.format("%.2f", sellingPrice)}")
                Text("Stock: $stockActual")
                Text("Descripción: $description")
            }
        },
        confirmButton = {
            Button(onClick = onEdit) {
                Text("Editar")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
fun SearchModal(
    onSearch: (searchTerm: String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchTerm by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buscar Producto") },
        text = {
            TextField(
                value = searchTerm,
                onValueChange = { searchTerm = it },
                label = { Text("Nombre o código") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onSearch(searchTerm)
                    onDismiss()
                }
            ) {
                Text("Buscar")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun ConfirmDeleteModal(
    itemName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirmar Eliminación") },
        text = { Text("¿Eliminar '$itemName'?") },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun LoadingSpinner() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorMessage(message: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Text(
            message,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun SuccessMessage(message: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Text(
            message,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(16.dp)
        )
    }
}
