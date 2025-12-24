package com.example.mylib.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylib.data.model.User
import com.example.mylib.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Các trạng thái của màn hình Login
sealed interface LoginUiState {
    data object Idle : LoginUiState
    data object Loading : LoginUiState
    data class Success(val user: User) : LoginUiState
    data class Error(val message: String) : LoginUiState
}

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _loginState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val loginState = _loginState.asStateFlow()

    fun login(username: String, password: String) {
        // Validate cơ bản
        if (username.isBlank() || password.isBlank()) {
            _loginState.value = LoginUiState.Error("Vui lòng nhập đủ thông tin")
            return
        }

        viewModelScope.launch {
            _loginState.value = LoginUiState.Loading

            // Gọi Repository
            val result = repository.login(username, password)

            result.onSuccess { user ->
                _loginState.value = LoginUiState.Success(user)
            }.onFailure { error ->
                _loginState.value = LoginUiState.Error(error.message ?: "Lỗi đăng nhập")
            }
        }
    }

    // Reset state khi rời màn hình hoặc khi cần thiết
    fun resetState() {
        _loginState.value = LoginUiState.Idle
    }
}