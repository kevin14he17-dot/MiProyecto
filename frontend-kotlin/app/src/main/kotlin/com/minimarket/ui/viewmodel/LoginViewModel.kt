package com.minimarket.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimarket.data.repository.AuthRepository
import com.minimarket.data.dto.LoginResponse
import com.minimarket.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    private val authRepository = AuthRepository()
    private var tokenManager: TokenManager? = null

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _loginSuccess = MutableStateFlow<LoginResponse?>(null)
    val loginSuccess: StateFlow<LoginResponse?> = _loginSuccess

    private val _hasValidToken = MutableStateFlow(false)
    val hasValidToken: StateFlow<Boolean> = _hasValidToken

    fun initializeTokenManager(context: Context) {
        tokenManager = TokenManager(context)
        checkAutoLogin()
    }

    private fun checkAutoLogin() {
        tokenManager?.let { manager ->
            if (manager.hasToken()) {
                _hasValidToken.value = true
            }
        }
    }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _error.value = "Usuario y contraseña requeridos"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = authRepository.login(username, password)
            result.onSuccess { loginResponse ->
                if (loginResponse != null) {
                    tokenManager?.saveToken(loginResponse.tokens.accessToken)
                    tokenManager?.saveUser(
                        loginResponse.user.userId,
                        loginResponse.user.fullName,
                        loginResponse.user.roleName
                    )
                    _loginSuccess.value = loginResponse
                }
            }
            result.onFailure { exception ->
                _error.value = exception.message ?: "Error al iniciar sesión"
            }

            _isLoading.value = false
        }
    }

    fun logout() {
        tokenManager?.clearAll()
        _hasValidToken.value = false
        _loginSuccess.value = null
    }

    fun clearError() {
        _error.value = null
    }
}
