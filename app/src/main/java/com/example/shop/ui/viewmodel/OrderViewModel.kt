package com.example.shop.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.shop.data.model.Address
import com.example.shop.data.model.Order
import com.example.shop.data.network.*
import kotlinx.coroutines.launch

/**
 * 订单 ViewModel
 */
class OrderViewModel(application: Application) : BaseViewModel(application) {

    var orders by mutableStateOf<List<Order>>(emptyList())
        private set

    var currentOrder by mutableStateOf<Order?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadOrders(status: String? = null) {
        viewModelScope.launch {
            isLoading = true
            repository.getOrders(status = status)
                .onSuccess {
                    orders = it
                    isLoading = false
                }
                .onFailure { error ->
                    errorMessage = error.message
                    isLoading = false
                }
        }
    }

    fun loadOrderDetail(id: String) {
        viewModelScope.launch {
            isLoading = true
            repository.getOrderDetail(id)
                .onSuccess {
                    currentOrder = it
                    isLoading = false
                }
                .onFailure { error ->
                    errorMessage = error.message
                    isLoading = false
                }
        }
    }

    fun createOrder(
        items: List<OrderItemRequest>,
        address: AddressDto,
        paymentMethod: String,
        deliveryMethod: String = "standard",
        remark: String = "",
        onSuccess: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            isLoading = true
            repository.createOrder(
                CreateOrderRequest(items, address, paymentMethod, deliveryMethod, remark)
            )
                .onSuccess { order ->
                    isLoading = false
                    onSuccess(order.id)
                }
                .onFailure { error ->
                    errorMessage = error.message
                    isLoading = false
                }
        }
    }

    fun payOrder(id: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.payOrder(id)
                .onSuccess {
                    currentOrder = it
                    loadOrders()
                    onSuccess()
                }
                .onFailure { error ->
                    errorMessage = error.message
                }
        }
    }

    fun cancelOrder(id: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.cancelOrder(id)
                .onSuccess {
                    currentOrder = it
                    loadOrders()
                    onSuccess()
                }
                .onFailure { error ->
                    errorMessage = error.message
                }
        }
    }
}
