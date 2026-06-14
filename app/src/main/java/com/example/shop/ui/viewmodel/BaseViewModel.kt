package com.example.shop.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.shop.data.local.TokenManager
import com.example.shop.data.network.ApiClient
import com.example.shop.data.network.ApiService
import com.example.shop.data.repository.ShopRepository

/**
 * ViewModel 基类
 * 提供 Repository 和 ApiService 的统一创建方式
 */
open class BaseViewModel(application: Application) : AndroidViewModel(application) {

    protected val tokenManager = TokenManager(application)

    protected val apiService: ApiService by lazy {
        ApiClient.create(tokenManager)
    }

    protected val repository: ShopRepository by lazy {
        ShopRepository(apiService, tokenManager)
    }
}
