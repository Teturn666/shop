package com.example.shop.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.shop.data.model.CartItem
import com.example.shop.data.model.Product
import kotlinx.coroutines.launch

class CartViewModel(application: Application) : BaseViewModel(application) {

    var cartItems by mutableStateOf<List<CartItem>>(emptyList())
        private set

    var totalPrice by mutableStateOf(0.0)
        private set

    var totalQuantity by mutableStateOf(0)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadCart()
    }

    fun loadCart() {
        viewModelScope.launch {
            isLoading = true
            repository.getCart()
                .onSuccess { response ->
                    cartItems = response.items.map { dto ->
                        CartItem(
                            product = Product(
                                id = dto.productId,
                                name = dto.productName,
                                description = "",
                                price = dto.price,
                                originalPrice = dto.price,
                                image = dto.productImage,
                                images = listOf(dto.productImage),
                                category = ""
                            ),
                            quantity = dto.quantity,
                            selectedSpec = dto.selectedSpec
                        )
                    }
                    totalPrice = response.totalPrice
                    totalQuantity = response.totalQuantity
                    isLoading = false
                }
                .onFailure { error ->
                    errorMessage = error.message
                    isLoading = false
                }
        }
    }

    fun updateQuantity(item: CartItem, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartItem(item.product.id, quantity, item.selectedSpec)
                .onSuccess { loadCart() }
                .onFailure { error -> errorMessage = error.message }
        }
    }

    fun removeItem(item: CartItem) {
        viewModelScope.launch {
            repository.removeFromCart(item.product.id)
                .onSuccess { loadCart() }
                .onFailure { error -> errorMessage = error.message }
        }
    }
}
