package com.minimarket.ui.ventas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.minimarket.data.model.DetalleVentaRequest

// =============================================
// VENTAS SCREEN - Punto de venta (POS)
// PatrÃ³n del .md: mutableStateOf para estado
//                 LaunchedEffect para cargar
//                 LazyColumn para listas
// =============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VentasScreen(
    viewModel: MainViewModel,
    onVolver: () -> Unit
) {
    // Estado local del POS - patrÃ³n del .md
    var clienteNombre by remember { mutableStateOf("") }
    var mostrarDialogoAgregar by remember { mutableStateOf(false) }
    var mostrarConfirmacion by remember { mutableStateOf(false) }

    // Cargar productos disponibles - LaunchedEffect(Unit) patrÃ³n del .md
    LaunchedEffect(Unit) {
        viewModel.obtenerProductos()
        viewModel.vaciarCarrito()
    }

    // Calcular total del carrito
    val totalVenta = remember(viewModel.carrito, viewModel.listaProductos) {
        viewModel.carrito.sumOf { item ->
            val producto = viewModel.listaProductos.find { it.id == item.product_id }
            (producto?.precio ?: 0.0) * item.cantidad
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Punto de Venta") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    // BotÃ³n limpiar carrito
                    if (viewModel.carrito.isNotEmpty()) {
                        IconButton(onClick = { viewModel.vaciarCarrito() }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Limpiar")
                        }
                    }
                }
            )
        },
        bottomBar = {
            // Barra inferior con total y botÃ³n vender
            if (viewModel.carrito.isNotEmpty()) {
                BottomAppBar {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Total",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "S/ ${"%.2f".format(totalVenta)}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = { mostrarConfirmacion = true },
                            enabled = !viewModel.cargando
                        ) {
                            if (viewModel.cargando) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Registrar Venta")
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarDialogoAgregar = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar producto")
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            // Campo cliente (opcional)
            OutlinedTextField(
                value = clienteNombre,
                onValueChange = { clienteNombre = it },
                label = { Text("Cliente (opcional)") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Mensaje de Ã©xito - patrÃ³n del .md
            if (viewModel.mensajeExito.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "âœ… ${viewModel.mensajeExito}",
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Mensaje de error - patrÃ³n del .md
            if (viewModel.mensajeError.isNotEmpty()) {
                Text(
                    text = viewModel.mensajeError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // TÃ­tulo carrito
            Text(
                text = "Carrito (${viewModel.carrito.size} items)",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (viewModel.carrito.isEmpty()) {
                // Estado vacÃ­o
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Presiona + para agregar productos",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Lista del carrito - LazyColumn patrÃ³n del .md
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(viewModel.carrito) { item ->
                        val producto = viewModel.listaProductos.find { it.id == item.product_id }
                        if (producto != null) {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = producto.product_name,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "S/ ${"%.2f".format(producto.selling_price)} Ã— ${item.cantidad}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "S/ ${"%.2f".format(producto.selling_price * item.cantidad)}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = { viewModel.quitarDelCarrito(item.product_id) }
                                    ) {
                                        Icon(
                                            Icons.Filled.Remove,
                                            contentDescription = "Quitar",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // DiÃ¡logo: agregar producto al carrito
    if (mostrarDialogoAgregar) {
        DialogoAgregarProducto(
            viewModel = viewModel,
            onDismiss = { mostrarDialogoAgregar = false }
        )
    }

    // DiÃ¡logo: confirmar venta
    if (mostrarConfirmacion) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacion = false },
            title = { Text("Confirmar Venta") },
            text = {
                Text(
                    "Total: S/ ${"%.2f".format(totalVenta)}\n" +
                    "${viewModel.carrito.size} productos\n\n" +
                    "Â¿Registrar esta venta?"
                )
            },
            confirmButton = {
                Button(onClick = {
                    mostrarConfirmacion = false
                    viewModel.registrarVenta(cliente = clienteNombre.ifEmpty { null }, onExito = { })
                    clienteNombre = ""
                }) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmacion = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// =============================================
// DIÃLOGO para agregar producto al carrito
// =============================================
@Composable
fun DialogoAgregarProducto(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    var cantidadTexto by remember { mutableStateOf("1") }
    var productoSeleccionadoId by remember { mutableStateOf<Long?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar al carrito") },
        text = {
            Column {
                Text(
                    text = "Selecciona un producto:",
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.height(200.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(viewModel.listaProductos.filter { it.stock > 0 }) { producto ->
                        val seleccionado = productoSeleccionadoId == producto.product_id
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (seleccionado)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surface
                            ),
                            onClick = { productoSeleccionadoId = producto.product_id }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = producto.product_name,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "S/ ${"%.2f".format(producto.selling_price)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = cantidadTexto,
                    onValueChange = { cantidadTexto = it.filter { c -> c.isDigit() } },
                    label = { Text("Cantidad") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val id = productoSeleccionadoId
                    val cantidad = cantidadTexto.toIntOrNull() ?: 1
                    if (id != null && cantidad > 0) {
                        viewModel.agregarAlCarrito(
                            DetalleVentaRequest(
                                productoId = id,
                                cantidad = cantidad
                            )
                        )
                        onDismiss()
                    }
                },
                enabled = productoSeleccionadoId != null
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}


