package com.example.proff.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proff.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AuthStep {
    ENTER_EMAIL,
    ENTER_CODE
}

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _code = MutableStateFlow("")
    val code: StateFlow<String> = _code.asStateFlow()

    private val _currentStep = MutableStateFlow(AuthStep.ENTER_EMAIL)
    val currentStep: StateFlow<AuthStep> = _currentStep.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _authSuccess = MutableStateFlow(false)
    val authSuccess: StateFlow<Boolean> = _authSuccess.asStateFlow()

    fun onEmailChanged(newEmail: String) {
        _email.value = newEmail
        _error.value = null
    }

    fun backToEmail() {
        _currentStep.value = AuthStep.ENTER_EMAIL
        _code.value = ""
        _error.value = null
    }

    fun onCodeChanged(newCode: String) {
        // limit code to 4 chars
        if (newCode.length <= 4 && newCode.all { it.isDigit() }) {
            _code.value = newCode
            _error.value = null
            
            if (newCode.length == 4) {
                verifyCode()
            }
        }
    }

    fun sendCode() {
        if (_email.value.isBlank() || !_email.value.contains("@")) {
            _error.value = "Введите корректный email"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            val result = repository.sendCode(_email.value)
            
            _isLoading.value = false
            
            result.onSuccess {
                _currentStep.value = AuthStep.ENTER_CODE
            }.onFailure {
                _error.value = "Ошибка при отправке кода. Попробуйте еще раз."
            }
        }
    }

    private fun verifyCode() {
        if (_code.value.length < 4) return
        
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            val result = repository.verifyCode(_email.value, _code.value)
            
            _isLoading.value = false
            
            result.onSuccess {
                _authSuccess.value = true
            }.onFailure {
                _error.value = "Неверный код"
                _code.value = "" // clear code on error
            }
        }
    }
}
