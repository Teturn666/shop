package com.example.shop.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.shop.data.model.User
import com.example.shop.data.network.AuthResponse
import kotlinx.coroutines.launch

/**
 * 认证 ViewModel - 管理登录/注册状态
 */
class AuthViewModel(application: Application) : BaseViewModel(application) {

    var isLoggedIn by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var currentUser by mutableStateOf<User?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        // 检查是否已登录
        viewModelScope.launch {
            isLoggedIn = repository.isLoggedIn()
        }
    }

    fun login(phone: String, password: String, onSuccess: () -> Unit = {}) {
        if (phone.isBlank() || password.isBlank()) {
            errorMessage = "请输入手机号和密码"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.login(phone, password)
                .onSuccess { authResponse ->
                    isLoggedIn = true
                    currentUser = authResponse.user
                    isLoading = false
                    onSuccess()
                }
                .onFailure { error ->
                    errorMessage = error.message
                    isLoading = false
                }
        }
    }

    fun register(phone: String, password: String, username: String?, onSuccess: () -> Unit = {}) {
        if (phone.isBlank() || password.isBlank()) {
            errorMessage = "请输入手机号和密码"
            return
        }
        if (password.length < 6) {
            errorMessage = "密码至少6位"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.register(phone, password, username)
                .onSuccess { authResponse ->
                    isLoggedIn = true
                    currentUser = authResponse.user
                    isLoading = false
                    onSuccess()
                }
                .onFailure { error ->
                    errorMessage = error.message
                    isLoading = false
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            isLoggedIn = false
            currentUser = null
        }
    }

    fun clearError() {
        errorMessage = null
    }
}
