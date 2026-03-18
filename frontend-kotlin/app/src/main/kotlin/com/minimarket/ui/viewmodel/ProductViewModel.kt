package com.minimarket.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimarket.data.repository.ProductRepository
import com.minimarket.data.dto.ProductRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

class ProductViewModel : ViewModel() {
    private val productRepo = ProductRepository()

    private val _products = MutableStateFlow<List<com.minimarket.data.dto.ProductResponse>>(emptyList())
    val products: StateFlow<List<com.minimarket.data.dto.ProductResponse>> = _products

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _success = MutableStateFlow<String?>(null)
    val success: StateFlow<String?> = _success

    fun loadProducts() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            val result = productRepo.getProducts()
            result.onSuccess { products ->
                _products.value = products
            }
            result.onFailure { exception ->
                _error.value = exception.message ?: "Error"
            }
            _isLoading.value = false
        }
    }

    fun createProduct(
        name: String,
        barcode: String,
        costPrice: Double,
        sellingPrice: Double,
        stock: Int,
        description: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _error.value = null

            val product = ProductRequest(
                productName = name,
                barcode = barcode,
                costPrice = costPrice,
                sellingPrice = sellingPrice,
                stockQuantity = stock,
                description = description
            )

            val result = productRepo.createProduct(product)
            result.onSuccess {
                _success.value = "Producto creado"
                loadProducts()
            }
            result.onFailure { exception ->
                _error.value = exception.message ?: "Error"
            }
            _isLoading.value = false
        }
    }

    fun updateProduct(
        productId: Int,
        name: String,
        barcode: String,
        costPrice: Double,
        sellingPrice: Double,
        stock: Int,
        description: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _error.value = null

            val product = ProductRequest(
                productName = name,
                barcode = barcode,
                costPrice = costPrice,
                sellingPrice = sellingPrice,
                stockQuantity = stock,
                description = description
            )

            val result = productRepo.updateProduct(productId, product)
            result.onSuccess {
                _success.value = "Producto actualizado"
                loadProducts()
            }
            result.onFailure { exception ->
                _error.value = exception.message ?: "Error"
            }
            _isLoading.value = false
        }
    }

    fun deleteProduct(productId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = productRepo.deleteProduct(productId)
            result.onSuccess {
                _success.value = "Producto eliminado"
                loadProducts()
            }
            result.onFailure { exception ->
                _error.value = exception.message ?: "Error"
            }
        }
    }

    init {
        loadProducts()
    }
}
