package com.minimarket.data.repository

import com.minimarket.data.network.RetrofitClient
import com.minimarket.data.dto.OpenCashRequest
import com.minimarket.data.dto.CloseCashRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CashDrawerRepository {
    private val api = RetrofitClient.apiService

    suspend fun getCurrentCashDrawer() = withContext(Dispatchers.IO) {
        try {
            val response = api.getCurrentCashDrawer()
            if (response.isSuccessful) {
                Result.success(response.body()?.data)
            } else {
                Result.failure(Exception("No hay caja abierta"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun openCashDrawer(montoInicial: Double) = withContext(Dispatchers.IO) {
        try {
            val response = api.openCashDrawer(OpenCashRequest(montoInicial))
            if (response.isSuccessful) {
                Result.success(response.body()?.data)
            } else {
                Result.failure(Exception("Error al abrir caja"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun closeCashDrawer(
        cashDrawerId: Int,
        montoEfectivo: String,
        observaciones: String
    ) = withContext(Dispatchers.IO) {
        try {
            val response = api.closeCashDrawer(
                CloseCashRequest(cashDrawerId, montoEfectivo, "0", "0", observaciones)
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.data)
            } else {
                Result.failure(Exception("Error al cerrar caja"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCashSummary(cashDrawerId: Int) = withContext(Dispatchers.IO) {
        try {
            val response = api.getCashSummary(cashDrawerId)
            if (response.isSuccessful) {
                Result.success(response.body()?.data)
            } else {
                Result.failure(Exception("Error al cargar resumen"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
