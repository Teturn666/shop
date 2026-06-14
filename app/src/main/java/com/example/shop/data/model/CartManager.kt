package com.example.shop.data.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CartManager {
    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    fun addItem(product: Product, quantity: Int = 1, specs: Map<String, String> = emptyMap()) {
        val currentItems = _items.value.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.product.id == product.id && it.selectedSpec == specs }

        if (existingIndex >= 0) {
            val existingItem = currentItems[existingIndex]
            currentItems[existingIndex] = existingItem.copy(quantity = existingItem.quantity + quantity)
        } else {
            currentItems.add(CartItem(product = product, quantity = quantity, selectedSpec = specs))
        }
        _items.value = currentItems
    }

    fun removeItem(productId: String) {
        _items.value = _items.value.filter { it.product.id != productId }
    }

    fun removeItemByIndex(index: Int) {
        if (index in _items.value.indices) {
            val currentItems = _items.value.toMutableList()
            currentItems.removeAt(index)
            _items.value = currentItems
        }
    }

    fun updateQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            removeItem(productId)
            return
        }
        val currentItems = _items.value.toMutableList()
        val index = currentItems.indexOfFirst { it.product.id == productId }
        if (index >= 0) {
            currentItems[index] = currentItems[index].copy(quantity = quantity.coerceIn(1, 99))
            _items.value = currentItems
        }
    }

    fun clearCart() {
        _items.value = emptyList()
    }

    fun getSelectedItems(selectedIds: Set<String>): List<CartItem> {
        return _items.value.filter { selectedIds.contains(it.product.id) }
    }

    fun calculateTotal(items: List<CartItem>): Double {
        return items.sumOf { it.product.price * it.quantity }
    }

    fun calculateTotalByIds(selectedIds: Set<String>): Double {
        return getSelectedItems(selectedIds).sumOf { it.product.price * it.quantity }
    }

    fun getItemCount(): Int {
        return _items.value.size
    }

    fun getTotalQuantity(): Int {
        return _items.value.sumOf { it.quantity }
    }

    fun isInCart(productId: String): Boolean {
        return _items.value.any { it.product.id == productId }
    }

    fun getItemQuantity(productId: String): Int {
        return _items.value.find { it.product.id == productId }?.quantity ?: 0
    }
}
