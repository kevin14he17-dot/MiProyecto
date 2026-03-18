package com.minimarket.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimarket.data.repository.CashDrawerRepository
import com.minimarket.data.dto.CashDrawerResponse
import com.minimarket.data.dto.CashSummaryResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

class CashDrawerViewModel : ViewModel() {
    private val cashRepo = CashDrawerRepository()

    private val _currentCash = MutableStateFlow<CashDrawerResponse?>(null)
    val currentCash: StateFlow<CashDrawerResponse?> = _currentCash

    private val _cashSummary = MutableStateFlow<CashSummaryResponse?>(null)
    val cashSummary: StateFlow<CashSummaryResponse?> = _cashSummary

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _cashDrawerId = MutableStateFlow<Int?>(null)

    fun loadCurrentCash() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            val result = cashRepo.getCurrentCashDrawer()
            result.onSuccess { cash ->
                _currentCash.value = cash
                _cashDrawerId.value = cash?.cashDrawerId
                if (cash != null) {
                    loadCashSummary(cash.cashDrawerId)
                }
            }
            result.onFailure { exception ->
                _error.value = exception.message ?: "Error"
            }
            _isLoading.value = false
        }
    }

    fun openCash(montoInicial: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _error.value = null
            val result = cashRepo.openCashDrawer(montoInicial)
            result.onSuccess { cash ->
                _currentCash.value = cash
                _cashDrawerId.value = cash?.cashDrawerId
            }
            result.onFailure { exception ->
                _error.value = exception.message ?: "Error"
            }
            _isLoading.value = false
        }
    }

    fun closeCash(montoEfectivo: String, observaciones: String = "") {
        if (_cashDrawerId.value == null) {
            _error.value = "No hay caja abierta"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _error.value = null
            val result = cashRepo.closeCashDrawer(_cashDrawerId.value ?: 0, montoEfectivo, observaciones)
            result.onSuccess {
                _currentCash.value = null
                _cashDrawerId.value = null
                _cashSummary.value = null
            }
            result.onFailure { exception ->
                _error.value = exception.message ?: "Error"
            }
            _isLoading.value = false
        }
    }

    private fun loadCashSummary(cashDrawerId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = cashRepo.getCashSummary(cashDrawerId)
            result.onSuccess { summary ->
                _cashSummary.value = summary
            }
        }
    }

    init {
        loadCurrentCash()
    }
}
