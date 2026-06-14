package com.example.shop.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.shop.data.model.Banner
import com.example.shop.data.model.Category
import com.example.shop.data.model.Product
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

/**
 * 首页 ViewModel - 管理首页数据加载
 */
class HomeViewModel(application: Application) : BaseViewModel(application) {

    var banners by mutableStateOf<List<Banner>>(emptyList())
        private set

    var categories by mutableStateOf<List<Category>>(emptyList())
        private set

    var flashSaleProducts by mutableStateOf<List<Product>>(emptyList())
        private set

    var rankingProducts by mutableStateOf<List<Product>>(emptyList())
        private set

    var recommendProducts by mutableStateOf<List<Product>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            kotlinx.coroutines.coroutineScope {
                val bannerDeferred = async { repository.getBanners() }
                val categoryDeferred = async { repository.getCategories() }
                val flashDeferred = async { repository.getFlashSaleProducts() }
                val rankDeferred = async { repository.getRankingProducts() }
                val recommendDeferred = async { repository.getRecommendProducts() }

                bannerDeferred.await().onSuccess { banners = it }
                categoryDeferred.await().onSuccess { categories = it }
                flashDeferred.await().onSuccess { flashSaleProducts = it }
                rankDeferred.await().onSuccess { rankingProducts = it }
                recommendDeferred.await().onSuccess { recommendProducts = it }
            }

            isLoading = false
        }
    }

    fun searchProducts(query: String, onResult: (List<Product>) -> Unit) {
        viewModelScope.launch {
            repository.getProducts(search = query)
                .onSuccess { onResult(it) }
                .onFailure { onResult(emptyList()) }
        }
    }
}
