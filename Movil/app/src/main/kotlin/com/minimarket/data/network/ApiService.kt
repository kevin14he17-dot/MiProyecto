package com.minimarket.data.network

import com.minimarket.data.model.*
import retrofit2.http.*

// =============================================
// API SERVICE - Define todos los endpoints HTTP
// Patrón EXACTO del .md de referencia
// =============================================

interface ApiService {

    // ---- AUTENTICACIÓN ----
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // ---- PRODUCTOS ----
    @GET("api/productos")
    suspend fun obtenerProductos(): List<ProductoResponse>

    @GET("api/productos/{id}")
    suspend fun obtenerProductoPorId(@Path("id") id: Long): ProductoResponse

    @GET("api/productos/buscar")
    suspend fun buscarProductos(@Query("nombre") nombre: String): List<ProductoResponse>

    @GET("api/productos/categoria/{categoria}")
    suspend fun obtenerProductosPorCategoria(
        @Path("categoria") categoria: String
    ): List<ProductoResponse>

    @POST("api/productos")
    suspend fun crearProducto(
        @Header("Authorization") token: String,
        @Body producto: ProductoRequest
    ): ProductoResponse

    @PUT("api/productos/{id}")
    suspend fun actualizarProducto(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body producto: ProductoRequest
    ): ProductoResponse

    // ---- CATEGORÍAS ----
    @GET("api/categorias")
    suspend fun obtenerCategorias(): List<CategoriaResponse>

    // ---- VENTAS ----
    @GET("api/ventas")
    suspend fun obtenerVentas(
        @Header("Authorization") token: String
    ): List<VentaResponse>

    @POST("api/ventas")
    suspend fun crearVenta(
        @Header("Authorization") token: String,
        @Body venta: VentaRequest
    ): VentaResponse

    // ---- INVENTARIO ----
    @POST("api/inventario/ajuste")
    suspend fun ajustarInventario(
        @Header("Authorization") token: String,
        @Body ajuste: AjusteInventarioRequest
    ): ApiResponse
}
