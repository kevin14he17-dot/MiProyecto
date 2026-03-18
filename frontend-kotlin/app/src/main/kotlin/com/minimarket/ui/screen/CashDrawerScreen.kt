package com.minimarket.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.minimarket.ui.viewmodel.CashDrawerViewModel
import com.minimarket.ui.components.LoadingSpinner
import com.minimarket.ui.components.ErrorMessage
import com.minimarket.ui.components.SuccessMessage
import com.minimarket.utils.FormatUtils

@Composable
fun CashDrawerScreen(viewModel: CashDrawerViewModel = viewModel()) {
    val currentCash by viewModel.currentCash.collectAsState()
    val cashSummary by viewModel.cashSummary.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val success by viewModel.success.collectAsState()

    var montoInicial by remember { mutableStateOf("") }
    var montoEfectivo by remember { mutableStateOf("") }
    var showCloseDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Gestión de Caja",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (error != null) {
            ErrorMessage(error ?: "Error desconocido")
        }

        if (success != null) {
            SuccessMessage(success ?: "Operación exitosa")
        }

        if (isLoading) {
            LoadingSpinner()
        } else if (currentCash == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Abrir Nueva Caja",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Ingrese el monto inicial en efectivo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    OutlinedTextField(
                        value = montoInicial,
                        onValueChange = { montoInicial = it },
                        label = { Text("Monto Inicial (S/)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Button(
                        onClick = {
                            if (montoInicial.isNotEmpty()) {
                                viewModel.openCash(montoInicial.toDoubleOrNull() ?: 0.0)
                                montoInicial = ""
                            }
                        },
                        enabled = !isLoading && montoInicial.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Abrir Caja")
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Caja Abierta",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Divider()
                    Text(
                        "Monto Inicial:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                    )
                    Text(
                        FormatUtils.formatCurrency(currentCash?.montoInicial ?: 0.0),
                        style = MaterialTheme.typography.headlineSmall
                    )

                    cashSummary?.let {
                        Divider()
                        Text(
                            "Total Ventas:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                        )
                        Text(
                            FormatUtils.formatCurrency(it.totalVentas),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Text(
                            "Total Egresos:",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp),
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                        )
                        Text(
                            FormatUtils.formatCurrency(it.totalEgresos),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Button(
                onClick = { showCloseDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Cerrar Caja", style = MaterialTheme.typography.labelLarge)
            }
        }

        if (showCloseDialog) {
            AlertDialog(
                onDismissRequest = { showCloseDialog = false },
                title = { Text("Cerrar Caja") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Ingrese el monto total en efectivo observado",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = montoEfectivo,
                            onValueChange = { montoEfectivo = it },
                            label = { Text("Monto en Efectivo (S/)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (montoEfectivo.isNotEmpty()) {
                                viewModel.closeCash(montoEfectivo)
                                showCloseDialog = false
                                montoEfectivo = ""
                            }
                        },
                        enabled = montoEfectivo.isNotEmpty()
                    ) {
                        Text("Confirmar")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showCloseDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
