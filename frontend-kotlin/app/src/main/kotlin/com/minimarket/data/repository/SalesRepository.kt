package com.minimarket.data.repository

import com.minimarket.data.network.RetrofitClient
import com.minimarket.data.dto.SaleRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SalesRepository {
    private val api = RetrofitClient.apiService

    suspend fun createSale(saleRequest: SaleRequest) = withContext(Dispatchers.IO) {
        try {
            val response = api.createSale(saleRequest)
            if (response.isSuccessful) {
                Result.success(response.body()?.data)
            } else {
                Result.failure(Exception("Error al registrar venta"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
