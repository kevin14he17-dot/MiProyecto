package com.minimarket.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimarket.data.network.RetrofitClient
import com.minimarket.data.dto.InventoryResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

class InventoryViewModel : ViewModel() {
    private val api = RetrofitClient.apiService

    private val _inventory = MutableStateFlow<List<InventoryResponse>>(emptyList())
    val inventory: StateFlow<List<InventoryResponse>> = _inventory

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadInventory() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            try {
                val response = api.getInventory()
                if (response.isSuccessful) {
                    _inventory.value = response.body()?.data ?: emptyList()
                } else {
                    _error.value = "Error al cargar inventario"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Error"
            }
            _isLoading.value = false
        }
    }

    init {
        loadInventory()
    }
}
