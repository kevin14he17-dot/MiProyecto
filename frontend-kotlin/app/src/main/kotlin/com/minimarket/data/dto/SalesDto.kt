package com.minimarket.data.dto

import com.google.gson.annotations.SerializedName

data class SaleRequest(
    val cashDrawerId: Int,
    val items: List<SaleItem>,
    val subtotal: Double,
    val tax: Double,
    val total: Double,
    val paidAmount: Double,
    val change: Double
)

data class SaleItem(
    val productId: Int,
    val cantidad: Int,
    val precioUnitario: Double
)

data class SaleResponse(
    @SerializedName("saleId")
    val saleId: Int,
    val total: Double,
    val timestamp: String
)

data class CashDrawerResponse(
    @SerializedName("cashDrawerId")
    val cashDrawerId: Int,
    @SerializedName("montoInicial")
    val montoInicial: Double,
    @SerializedName("estado")
    val estado: String
)

data class OpenCashRequest(
    val montoInicial: Double
)

data class CloseCashRequest(
    val cashDrawerId: Int,
    val montoEfectivo: String,
    val montoTarjeta: String,
    val montoQR: String,
    val observaciones: String
)

data class CashSummaryResponse(
    @SerializedName("montoInicial")
    val montoInicial: Double,
    @SerializedName("totalVentas")
    val totalVentas: Double,
    @SerializedName("totalEgresos")
    val totalEgresos: Double,
    @SerializedName("estado")
    val estado: String
)

data class SalesReportResponse(
    @SerializedName("fechaVenta")
    val fechaVenta: String,
    val total: Double,
    val cantidad: Int
)

data class TopProductResponse(
    @SerializedName("productName")
    val productName: String,
    @SerializedName("totalVendido")
    val totalVendido: Int,
    @SerializedName("montoTotal")
    val montoTotal: Double
)
