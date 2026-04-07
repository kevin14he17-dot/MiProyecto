package com.minimarket

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimarket.data.model.*
import com.minimarket.data.network.RetrofitClient
import kotlinx.coroutines.launch

// =============================================
// MAIN VIEW MODEL - LÃ³gica compartida de la app
// PatrÃ³n EXACTO del .md de referencia:
//   mutableStateOf â†’ UI se actualiza automÃ¡ticamente
//   viewModelScope.launch â†’ llamadas asÃ­ncronas
//   try/catch â†’ manejo de errores
// =============================================

class MainViewModel : ViewModel() {

    // ---- Estado de autenticaciÃ³n ----
    var token by mutableStateOf("")
    var nombreUsuario by mutableStateOf("")
    var estaLogueado by mutableStateOf(false)
    var mensajeError by mutableStateOf("")

    // ---- Estado de productos ----
    var listaProductos by mutableStateOf<List<ProductoResponse>>(emptyList())
    var cargandoProductos by mutableStateOf(false)

    // ---- Estado de categorÃ­as ----
    var listaCategorias by mutableStateOf<List<CategoriaResponse>>(emptyList())

    // ---- Estado de ventas ----
    var listaVentas by mutableStateOf<List<VentaResponse>>(emptyList())
    var cargandoVentas by mutableStateOf(false)

    // ---- Carrito de venta ----
    var carrito by mutableStateOf<List<DetalleVentaRequest>>(emptyList())

    // ---- Estado general de carga ----
    var cargando by mutableStateOf(false)
    var mensajeExito by mutableStateOf("")

    // =========================================
    // FUNCIÃ“N: login
    // PatrÃ³n del .md: cargando=true â†’ llamada API
    //                 â†’ cargando=false â†’ resultado
    // =========================================
    fun login(usuario: String, contrasena: String) {
        viewModelScope.launch {
            cargando = true
            mensajeError = ""
            try {
                val respuesta = RetrofitClient.apiService.login(
                    LoginRequest(username = usuario, password_hash = contrasena)
                )
                token = respuesta.token
                nombreUsuario = respuesta.full_name
                estaLogueado = true
            } catch (e: Exception) {
                mensajeError = "Credenciales incorrectas o sin conexiÃ³n"
            } finally {
                cargando = false
            }
        }
    }

    // =========================================
    // FUNCIÃ“N: obtenerProductos
    // PatrÃ³n del .md: cargando â†’ API â†’ resultado
    // =========================================
    fun obtenerProductos() {
        viewModelScope.launch {
            cargandoProductos = true
            try {
                listaProductos = RetrofitClient.apiService.obtenerProductos()
            } catch (e: Exception) {
                mensajeError = "Error al cargar productos"
            } finally {
                cargandoProductos = false
            }
        }
    }

    // =========================================
    // FUNCIÃ“N: buscarProductos
    // =========================================
    fun buscarProductos(nombre: String) {
        viewModelScope.launch {
            cargandoProductos = true
            try {
                listaProductos = RetrofitClient.apiService.buscarProductos(nombre)
            } catch (e: Exception) {
                mensajeError = "Error al buscar productos"
            } finally {
                cargandoProductos = false
            }
        }
    }

    // =========================================
    // FUNCIÃ“N: obtenerCategorias
    // =========================================
    fun obtenerCategorias() {
        viewModelScope.launch {
            try {
                listaCategorias = RetrofitClient.apiService.obtenerCategorias()
            } catch (e: Exception) {
                mensajeError = "Error al cargar categorÃ­as"
            }
        }
    }

    // =========================================
    // FUNCIÃ“N: obtenerVentas
    // =========================================
    fun obtenerVentas() {
        viewModelScope.launch {
            cargandoVentas = true
            try {
                listaVentas = RetrofitClient.apiService.obtenerVentas("Bearer $token")
            } catch (e: Exception) {
                mensajeError = "Error al cargar ventas"
            } finally {
                cargandoVentas = false
            }
        }
    }

    // =========================================
    // FUNCIONES: manejo del carrito
    // =========================================
    fun agregarAlCarrito(productoId: Long, cantidad: Int) {
        val carritoActual = carrito.toMutableList()
        val existente = carritoActual.find { it.product_id == productoId }
        if (existente != null) {
            val index = carritoActual.indexOf(existente)
            carritoActual[index] = existente.copy(cantidad = existente.cantidad + cantidad)
        } else {
            carritoActual.add(DetalleVentaRequest(productoId, cantidad, 0.0, 0.0))
        }
        carrito = carritoActual
    }

    fun quitarDelCarrito(productoId: Long) {
        carrito = carrito.filter { it.product_id != productoId }
    }

    fun vaciarCarrito() {
        carrito = emptyList()
    }

    fun calcularTotal(productos: List<ProductoResponse>): Double {
        return carrito.sumOf { item ->
            val producto = productos.find { it.product_id == item.product_id }
            (producto?.selling_price ?: 0.0) * item.cantidad
        }
    }

    // =========================================
    // FUNCIÃ“N: registrarVenta
    // =========================================
    fun registrarVenta(cliente: String?, onExito: () -> Unit) {
        viewModelScope.launch {
            cargando = true
            mensajeError = ""
            try {
                RetrofitClient.apiService.crearVenta(
                    "Bearer $token",
                    VentaRequest(cash_drawer_id = 1, user_id = 1, subtotal = 0.0, tax = 0.0, total = 0.0, paid_amount = 0.0, change_amount = 0.0, observaciones = cliente, detalle = carrito, metodos_pago = emptyList())
                )
                vaciarCarrito()
                mensajeExito = "Venta registrada correctamente"
                obtenerVentas()
                onExito()
            } catch (e: Exception) {
                mensajeError = "Error al registrar la venta"
            } finally {
                cargando = false
            }
        }
    }

    // =========================================    // FUNCIÃ“N: ajustarInventario
    // =========================================
    fun ajustarInventario(productoId: Long, cantidad: Int, motivo: String, onExito: () -> Unit) {
        viewModelScope.launch {
            cargando = true
            mensajeError = ""
            try {
                RetrofitClient.apiService.ajustarInventario(
                    "Bearer $token",
                    AjusteInventarioRequest(product_id = productoId, tipo_movimiento = "AJUSTE", cantidad = cantidad, motivo_cambio = motivo, user_id = 1, observaciones = null)
                )
                mensajeExito = "Inventario ajustado correctamente"
                obtenerProductos()
                onExito()
            } catch (e: Exception) {
                mensajeError = "Error al ajustar inventario"
            } finally {
                cargando = false
            }
        }
    }

    // =========================================    // FUNCIÃ“N: logout
    // =========================================
    fun logout() {
        token = ""
        nombreUsuario = ""
        estaLogueado = false
        listaProductos = emptyList()
        listaVentas = emptyList()
        vaciarCarrito()
    }
}

