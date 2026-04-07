package com.minimarket.data.model

// =============================================
// MODELOS DE DATOS - MiniMarket (MySQL)
// Patrón: data class para deserializar JSON   
// =============================================

// --- Autenticación ---
data class LoginRequest(
    val username: String,
    val password_hash: String
)

data class LoginResponse(
    val token: String,
    val full_name: String,
    val role_id: Int
)

// --- Producto ---
data class ProductoResponse(
    val product_id: Long,
    val barcode: String,
    val product_name: String,
    val category_id: Int,
    val unit_id: Int,
    val cost_price: Double,
    val selling_price: Double,
    val stock_actual: Int,
    val stock_minimo: Int,
    val stock_maximo: Int,
    val quantity_per_unit: Int,
    val is_active: Boolean,
    // Campos adicionales que podrían venir en un JOIN
    val category_name: String? = null,
    val unit_name: String? = null
)

data class ProductoRequest(
    val barcode: String,
    val product_name: String,
    val category_id: Int,
    val unit_id: Int,
    val cost_price: Double,
    val selling_price: Double,
    val stock_actual: Int,
    val stock_minimo: Int,
    val stock_maximo: Int,
    val quantity_per_unit: Int
)

// --- Categoría ---
data class CategoriaResponse(
    val category_id: Long,
    val category_name: String,
    val description: String?
)

// --- Unidad ---
data class UnidadResponse(
    val unit_id: Long,
    val unit_code: String,
    val unit_name: String,
    val unit_type: String
)

// --- Venta ---
data class VentaResponse(
    val sale_id: Long,
    val cash_drawer_id: Long,
    val user_id: Long,
    val fecha_venta: String,
    val subtotal: Double,
    val tax: Double,
    val total: Double,
    val paid_amount: Double,
    val change_amount: Double,
    val state: String,
    val observaciones: String?,
    val detalle: List<DetalleVentaResponse>
)

data class DetalleVentaResponse(
    val sale_detail_id: Long,
    val product_id: Long,
    val cantidad: Int,
    val precio_unitario: Double,
    val subtotal: Double
)

data class VentaRequest(
    val cash_drawer_id: Long,
    val user_id: Long,
    val subtotal: Double,
    val tax: Double,
    val total: Double,
    val paid_amount: Double,
    val change_amount: Double,
    val observaciones: String?,
    val detalle: List<DetalleVentaRequest>,
    val metodos_pago: List<MetodoPagoRequest>
)

data class DetalleVentaRequest(
    val product_id: Long,
    val cantidad: Int,
    val precio_unitario: Double,
    val subtotal: Double
)

data class MetodoPagoRequest(
    val metodo_pago: String, // 'EFECTIVO', 'YAPE', 'PLIN', 'TARJETA'
    val monto: Double,
    val referencia_pago: String?
)

// --- Inventario (Kardex) ---
data class AjusteInventarioRequest(
    val product_id: Long,
    val tipo_movimiento: String, // 'ENTRADA', 'SALIDA', 'AJUSTE'
    val cantidad: Int,
    val motivo_cambio: String,
    val user_id: Long,
    val observaciones: String?
)

// --- Respuesta genérica ---
data class ApiResponse(
    val mensaje: String,
    val exito: Boolean
)
