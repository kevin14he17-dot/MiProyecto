package com.minimarket.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimarket.data.network.RetrofitClient
import com.minimarket.data.dto.DashboardSummaryResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

class DashboardViewModel : ViewModel() {
    private val api = RetrofitClient.apiService

    private val _summary = MutableStateFlow<DashboardSummaryResponse?>(null)
    val summary: StateFlow<DashboardSummaryResponse?> = _summary

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadDashboard() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _error.value = null

            try {
                val response = api.getDashboardSummary()
                if (response.isSuccessful) {
                    _summary.value = response.body()?.data
                } else {
                    _error.value = "Error al cargar dashboard"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Error de conexión"
            } finally {
                _isLoading.value = false
            }
        }
    }

    init {
        loadDashboard()
    }
}
