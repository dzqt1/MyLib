package com.example.mylib.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylib.data.local.UserPreferences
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

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository()
    private val userPrefs = UserPreferences(application.applicationContext)

    // State
    private val _loginState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val loginState = _loginState.asStateFlow()

    // Kiểm tra xem đã đăng nhập chưa (Auto Login)
    fun checkAutoLogin() {
        viewModelScope.launch {
            userPrefs.isLoggedIn.collect { isLogged ->
                if (isLogged) {
                    // Nếu đã nhớ đăng nhập -> Báo Success ngay lập tức
                    // (Thực tế nên fetch lại User Info từ API)
                    val cachedUser = User("cache", "Cached User", "User")
                    _loginState.value = LoginUiState.Success(cachedUser)
                }
            }
        }
    }

    fun login(username: String, pass: String, rememberMe: Boolean) {
        if (username.isBlank() || pass.isBlank()) {
            _loginState.value = LoginUiState.Error("Nhập thiếu thông tin!")
            return
        }

        viewModelScope.launch {
            _loginState.value = LoginUiState.Loading
            val result = repository.login(username, pass)

            result.onSuccess { user ->
                // Nếu user chọn Remember Me -> Lưu vào DataStore
                if (rememberMe) {
                    userPrefs.saveLoginState(true, username)
                }
                _loginState.value = LoginUiState.Success(user)
            }.onFailure {
                _loginState.value = LoginUiState.Error(it.message ?: "Lỗi đăng nhập")
            }
        }
    }

    fun register(username: String, pass: String, confirmPass: String, fullName: String) {
        if (pass != confirmPass) {
            _loginState.value = LoginUiState.Error("Mật khẩu xác nhận không khớp")
            return
        }

        viewModelScope.launch {
            _loginState.value = LoginUiState.Loading
            val result = repository.register(username, pass, fullName)

            result.onSuccess { user ->
                _loginState.value = LoginUiState.Success(user)
            }.onFailure {
                _loginState.value = LoginUiState.Error(it.message ?: "Lỗi đăng ký")
            }
        }
    }

    // Hàm đăng xuất
    fun logout() {
        viewModelScope.launch {
            userPrefs.clearSession()
            _loginState.value = LoginUiState.Idle
        }
    }

    fun resetState() { _loginState.value = LoginUiState.Idle }
}