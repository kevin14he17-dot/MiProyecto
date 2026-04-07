package com.minimarket.ui.productos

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
// PRODUCTOS SCREEN - Lista de productos
// PatrÃ³n del .md: LaunchedEffect â†’ ViewModel
//                 LazyColumn con LazyColumn
//                 cargandoProductos â†’ CircularProgressIndicator
// =============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductosScreen(
    viewModel: MainViewModel,
    onVolver: () -> Unit,
    onAgregarAlCarrito: (Long, Int) -> Unit
) {
    // Estado local del buscador
    var busqueda by remember { mutableStateOf("") }

    // Al abrir esta pantalla â†’ cargar productos
    // (PatrÃ³n EXACTO del .md: LaunchedEffect(Unit))
    LaunchedEffect(Unit) {
        viewModel.obtenerProductos()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Productos") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Filled.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Buscador de productos
            OutlinedTextField(
                value = busqueda,
                onValueChange = {
                    busqueda = it
                    if (it.length >= 2) {
                        viewModel.buscarProductos(it)
                    } else if (it.isEmpty()) {
                        viewModel.obtenerProductos()
                    }
                },
                label = { Text("Buscar producto") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Indicador de carga (patrÃ³n del .md)
            if (viewModel.cargandoProductos) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (viewModel.listaProductos.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay productos disponibles")
                }
            } else {
                // Lista de productos (patrÃ³n del .md: LazyColumn)
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(viewModel.listaProductos) { producto ->
                        TarjetaProducto(
                            producto = producto,
                            onAgregarAlCarrito = onAgregarAlCarrito
                        )
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

// =============================================
// COMPONENTE: TarjetaProducto
// =============================================
@Composable
fun TarjetaProducto(
    producto: ProductoResponse,
    onAgregarAlCarrito: (Long, Int) -> Unit
) {
    var cantidad by remember { mutableStateOf(1) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono de producto
            Icon(
                Icons.Filled.ShoppingBag,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(12.dp))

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
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "S/ ${String.format("%.2f", producto.selling_price)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Stock: ${producto.stock_actual} unid.",
                    fontSize = 12.sp,
                    color = if (producto.stock_actual < 5)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                // Selector de cantidad
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (cantidad > 1) cantidad-- },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Filled.Remove, null, modifier = Modifier.size(16.dp))
                    }
                    Text("$cantidad", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    IconButton(
                        onClick = { if (cantidad < producto.stock_actual) cantidad++ },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { onAgregarAlCarrito(producto.product_id, cantidad) },
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    enabled = producto.stock_actual > 0
                ) {
                    Text("Agregar", fontSize = 12.sp)
                }
            }
        }
    }
}

