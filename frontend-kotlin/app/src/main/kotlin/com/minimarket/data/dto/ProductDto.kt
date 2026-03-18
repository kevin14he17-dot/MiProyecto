package com.minimarket.data.dto

import com.google.gson.annotations.SerializedName

data class DashboardSummaryResponse(
    @SerializedName("totalVentasMoneda")
    val totalVentasMoneda: Double,
    @SerializedName("totalVentas")
    val totalVentas: Int,
    @SerializedName("totalProductos")
    val totalProductos: Int,
    @SerializedName("ticketPromedio")
    val ticketPromedio: Double,
    @SerializedName("productosCriticos")
    val productosCriticos: Int
)

data class ProductResponse(
    @SerializedName("productId")
    val productId: Int,
    @SerializedName("productName")
    val productName: String,
    @SerializedName("barcode")
    val barcode: String,
    @SerializedName("costPrice")
    val costPrice: Double,
    @SerializedName("sellingPrice")
    val sellingPrice: Double,
    @SerializedName("stockActual")
    val stockActual: Int,
    @SerializedName("description")
    val description: String
)

data class ProductRequest(
    val productName: String,
    val barcode: String,
    val costPrice: Double,
    val sellingPrice: Double,
    val stockQuantity: Int,
    val description: String
)

data class InventoryResponse(
    @SerializedName("productId")
    val productId: Int,
    @SerializedName("productName")
    val productName: String,
    @SerializedName("stockActual")
    val stockActual: Int,
    @SerializedName("stockMinimo")
    val stockMinimo: Int,
    @SerializedName("barcode")
    val barcode: String
)
