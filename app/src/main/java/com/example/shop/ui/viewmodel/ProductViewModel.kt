package com.example.shop.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.shop.data.model.Product
import com.example.shop.data.network.ProductDetailResponse
import kotlinx.coroutines.launch

/**
 * 商品详情 ViewModel
 */
class ProductViewModel(application: Application) : BaseViewModel(application) {

    var product by mutableStateOf<ProductDetailResponse?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isAddedToCart by mutableStateOf(false)
        private set

    fun loadProduct(id: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.getProductDetail(id)
                .onSuccess {
                    product = it
                    isLoading = false
                }
                .onFailure { error ->
                    errorMessage = error.message
                    isLoading = false
                }
        }
    }

    fun addToCart(
        productId: String, productName: String, productImage: String,
        price: Double,
        quantity: Int = 1,
        selectedSpec: Map<String, String> = emptyMap(),
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.addToCart(productId, productName, productImage, price, quantity, selectedSpec)
                .onSuccess {
                    isAddedToCart = true
                    onSuccess()
                }
                .onFailure { error ->
                    errorMessage = error.message
                }
        }
    }

    fun resetAddedToCart() {
        isAddedToCart = false
    }
}
