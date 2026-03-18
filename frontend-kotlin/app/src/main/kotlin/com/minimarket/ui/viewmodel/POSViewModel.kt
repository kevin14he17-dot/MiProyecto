package com.minimarket.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimarket.data.repository.ProductRepository
import com.minimarket.data.repository.SalesRepository
import com.minimarket.data.repository.CashDrawerRepository
import com.minimarket.data.dto.ProductResponse
import com.minimarket.data.dto.SaleRequest
import com.minimarket.data.dto.SaleItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

data class CartItem(
    val product: ProductResponse,
    val cantidad: Int
)

class POSViewModel : ViewModel() {
    private val productRepo = ProductRepository()
    private val salesRepo = SalesRepository()
    private val cashRepo = CashDrawerRepository()

    private val _products = MutableStateFlow<List<ProductResponse>>(emptyList())
    val products: StateFlow<List<ProductResponse>> = _products

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _cashDrawerId = MutableStateFlow<Int?>(null)
    val cashDrawerId: StateFlow<Int?> = _cashDrawerId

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

    fun addToCart(product: ProductResponse) {
        val current = _cartItems.value
        val existingItem = current.find { it.product.productId == product.productId }

        if (existingItem != null) {
            _cartItems.value = current.map { item ->
                if (item.product.productId == product.productId) {
                    item.copy(cantidad = item.cantidad + 1)
                } else {
                    item
                }
            }
        } else {
            _cartItems.value = current + CartItem(product, 1)
        }
    }

    fun updateQuantity(productId: Int, cantidad: Int) {
        if (cantidad <= 0) {
            removeFromCart(productId)
        } else {
            _cartItems.value = _cartItems.value.map { item ->
                if (item.product.productId == productId) {
                    item.copy(cantidad = cantidad)
                } else {
                    item
                }
            }
        }
    }

    fun removeFromCart(productId: Int) {
        _cartItems.value = _cartItems.value.filter { it.product.productId != productId }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    fun getSubtotal(): Double {
        return _cartItems.value.sumOf { it.product.sellingPrice * it.cantidad }
    }

    fun getTax(): Double {
        return getSubtotal() * 0.18
    }

    fun getTotal(): Double {
        return getSubtotal() + getTax()
    }

    fun checkCashDrawer() {
        viewModelScope.launch(Dispatchers.IO) {
            val result = cashRepo.getCurrentCashDrawer()
            result.onSuccess { drawer ->
                _cashDrawerId.value = drawer?.cashDrawerId
            }
        }
    }

    fun completeSale(paidAmount: Double) {
        if (_cartItems.value.isEmpty() || _cashDrawerId.value == null) {
            _error.value = "Error: carrito vacío o caja cerrada"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true

            val saleItems = _cartItems.value.map { cartItem ->
                SaleItem(
                    productId = cartItem.product.productId,
                    cantidad = cartItem.cantidad,
                    precioUnitario = cartItem.product.sellingPrice
                )
            }

            val subtotal = getSubtotal()
            val tax = getTax()
            val total = getTotal()
            val change = paidAmount - total

            val saleRequest = SaleRequest(
                cashDrawerId = _cashDrawerId.value ?: 0,
                items = saleItems,
                subtotal = subtotal,
                tax = tax,
                total = total,
                paidAmount = paidAmount,
                change = change
            )

            val result = salesRepo.createSale(saleRequest)
            result.onSuccess {
                clearCart()
                _error.value = null
            }
            result.onFailure { exception ->
                _error.value = exception.message ?: "Error al completar venta"
            }

            _isLoading.value = false
        }
    }

    init {
        loadProducts()
        checkCashDrawer()
    }
}
