package com.minimarket.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimarket.data.network.RetrofitClient
import com.minimarket.data.dto.SalesReportResponse
import com.minimarket.data.dto.TopProductResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

class ReportsViewModel : ViewModel() {
    private val api = RetrofitClient.apiService

    private val _salesReport = MutableStateFlow<List<SalesReportResponse>>(emptyList())
    val salesReport: StateFlow<List<SalesReportResponse>> = _salesReport

    private val _topProducts = MutableStateFlow<List<TopProductResponse>>(emptyList())
    val topProducts: StateFlow<List<TopProductResponse>> = _topProducts

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadReports(days: Int = 7) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true

            try {
                val salesResult = api.getSalesReport(days)
                val productsResult = api.getTopProducts(10)

                if (salesResult.isSuccessful) {
                    _salesReport.value = salesResult.body()?.data ?: emptyList()
                }
                if (productsResult.isSuccessful) {
                    _topProducts.value = productsResult.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Error"
            }

            _isLoading.value = false
        }
    }

    init {
        loadReports()
    }
}
