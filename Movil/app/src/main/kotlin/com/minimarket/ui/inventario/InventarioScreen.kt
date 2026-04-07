package com.minimarket.ui.inventario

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
import com.minimarket.data.model.ProductoResponse

// =============================================
// INVENTARIO SCREEN - GestiÃ³n de stock
// PatrÃ³n del .md: LaunchedEffect, mutableStateOf
//                 LazyColumn, CircularProgress
// =============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventarioScreen(
    viewModel: MainViewModel,
    onVolver: () -> Unit
) {
    var mostrarDialogoAjuste by remember { mutableStateOf(false) }
    var productoAjustar by remember { mutableStateOf<ProductoResponse?>(null) }
    var filtroCategoria by remember { mutableStateOf("Todos") }

    // Cargar al abrir - patrÃ³n LaunchedEffect(Unit) del .md
    LaunchedEffect(Unit) {
        viewModel.obtenerProductos()
        viewModel.obtenerCategorias()
    }

    // Filtrar por categorÃ­a
    val productosFiltrados = remember(filtroCategoria, viewModel.listaProductos) {
        if (filtroCategoria == "Todos") viewModel.listaProductos
        else viewModel.listaProductos.filter { it.category_name == filtroCategoria }
    }

    // Productos con stock bajo (â‰¤ 5)
    val productosStockBajo = viewModel.listaProductos.count { it.stock <= 5 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventario") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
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

            // Alerta de stock bajo
            if (productosStockBajo > 0) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$productosStockBajo producto(s) con stock bajo",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Filtro por categorÃ­a
            Text(
                text = "Filtrar por categorÃ­a:",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Chips de categorÃ­as - patrÃ³n del .md con LazyRow implÃ­cito en Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filtroCategoria == "Todos",
                    onClick = { filtroCategoria = "Todos" },
                    label = { Text("Todos") }
                )
                viewModel.listaCategorias.take(3).forEach { cat ->
                    FilterChip(
                        selected = filtroCategoria == cat.nombre,
                        onClick = { filtroCategoria = cat.nombre },
                        label = { Text(cat.nombre) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cargando - patrÃ³n del .md
            if (viewModel.cargandoProductos) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Text(
                    text = "${productosFiltrados.size} productos",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Lista LazyColumn - patrÃ³n del .md
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(productosFiltrados) { producto ->
                        TarjetaInventario(
                            producto = producto,
                            onAjustar = {
                                productoAjustar = producto
                                mostrarDialogoAjuste = true
                            }
                        )
                    }
                }
            }
        }
    }

    // DiÃ¡logo de ajuste de stock
    if (mostrarDialogoAjuste && productoAjustar != null) {
        DialogoAjusteStock(
            producto = productoAjustar!!,
            viewModel = viewModel,
            onDismiss = {
                mostrarDialogoAjuste = false
                productoAjustar = null
            }
        )
    }
}

// =============================================
// TARJETA de item de inventario
// =============================================
@Composable
fun TarjetaInventario(
    producto: ProductoResponse,
    onAjustar: () -> Unit
) {
    val colorStock = when {
        producto.stock_actual <= 0 -> MaterialTheme.colorScheme.error
        producto.stock_actual <= 5 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Columna izquierda: info del producto
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = producto.product_name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = producto.category_name ?: "",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Precio: S/ ${"%.2f".format(producto.selling_price)}",
                    fontSize = 12.sp
                )
            }

            // Stock actual con color
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text(
                    text = "${producto.stock_actual}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorStock
                )
                Text(
                    text = "unidades",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // BotÃ³n ajustar
            IconButton(onClick = onAjustar) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = "Ajustar stock",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// =============================================
// DIÃLOGO para ajustar stock de un producto
// =============================================
@Composable
fun DialogoAjusteStock(
    producto: ProductoResponse,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    var cantidadTexto by remember { mutableStateOf("") }
    var motivo by remember { mutableStateOf("Ingreso de mercaderÃ­a") }
    var esIngreso by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajustar Stock") },
        text = {
            Column {
                Text(
                    text = producto.product_name,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Stock actual: ${producto.stock_actual}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Tipo de ajuste
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = esIngreso,
                        onClick = {
                            esIngreso = true
                            motivo = "Ingreso de mercaderÃ­a"
                        }
                    )
                    Text("Ingreso (+)")
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(
                        selected = !esIngreso,
                        onClick = {
                            esIngreso = false
                            motivo = "Ajuste por merma"
                        }
                    )
                    Text("Egreso (-)")
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = cantidadTexto,
                    onValueChange = { cantidadTexto = it.filter { c -> c.isDigit() } },
                    label = { Text("Cantidad") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = motivo,
                    onValueChange = { motivo = it },
                    label = { Text("Motivo") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cantidad = cantidadTexto.toIntOrNull() ?: 0
                    if (cantidad > 0) {
                        val cantidadFinal = if (esIngreso) cantidad else -cantidad
                        viewModel.ajustarInventario(
                            productoId = producto.product_id,
                            cantidad = cantidadFinal,
                              motivo = motivo,
                              onExito = { }
                        )
                        onDismiss()
                    }
                },
                enabled = cantidadTexto.isNotEmpty()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

