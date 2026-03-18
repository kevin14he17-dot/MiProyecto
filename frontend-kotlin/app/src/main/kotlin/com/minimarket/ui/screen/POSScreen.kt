package com.minimarket.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.minimarket.ui.viewmodel.POSViewModel
import com.minimarket.ui.components.PaymentModal
import com.minimarket.ui.components.LoadingSpinner
import com.minimarket.ui.components.ErrorMessage
import com.minimarket.ui.components.SuccessMessage

@Composable
fun POSScreen(viewModel: POSViewModel = viewModel()) {
    val products by viewModel.products.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    var showPaymentModal by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier
            .weight(2f)
            .padding(16.dp)) {
            Text(
                "Productos",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (isLoading) {
                LoadingSpinner()
            } else if (error != null) {
                ErrorMessage(error ?: "Error desconocido")
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(products.size) { index ->
                        val product = products[index]
                        Button(
                            onClick = { viewModel.addToCart(product) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(product.productName, style = MaterialTheme.typography.bodySmall)
                                Text("S/. ${String.format("%.2f", product.sellingPrice)}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        Divider(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
        )

        Column(modifier = Modifier
            .weight(1f)
            .padding(16.dp)) {
            Text(
                "Carrito",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(cartItems.size) { index ->
                    val item = cartItems[index]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                        .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(item.product.productName, style = MaterialTheme.typography.bodySmall)
                            Text("x${item.cantidad}", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { viewModel.removeFromCart(item.product.productId) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text("X")
                        }
                    }
                }
            }

            Divider()

            Text("Subtotal: S/. ${String.format("%.2f", viewModel.getSubtotal())}")
            Text("IGV (18%): S/. ${String.format("%.2f", viewModel.getTax())}")
            Text("Total: S/. ${String.format("%.2f", viewModel.getTotal())}", style = MaterialTheme.typography.bodyLarge)

            successMessage?.let {
                SuccessMessage(it)
            }

            Button(
                onClick = { showPaymentModal = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                enabled = cartItems.isNotEmpty()
            ) {
                Text("Cobrar")
            }
        }
    }

    if (showPaymentModal) {
        PaymentModal(
            totalAmount = viewModel.getTotal(),
            onConfirm = { paid, change ->
                viewModel.completeSale(paid)
                successMessage = "Venta registrada. Vuelto: S/. ${String.format("%.2f", change)}"
                showPaymentModal = false
            },
            onDismiss = { showPaymentModal = false }
        )
    }
}
