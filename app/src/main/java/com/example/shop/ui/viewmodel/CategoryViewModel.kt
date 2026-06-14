package com.example.shop.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.shop.data.model.Category
import com.example.shop.data.model.Product
import kotlinx.coroutines.launch

/**
 * 分类 ViewModel
 */
class CategoryViewModel(application: Application) : BaseViewModel(application) {

    var categories by mutableStateOf<List<Category>>(emptyList())
        private set

    var selectedCategory by mutableStateOf<Category?>(null)
        private set

    var products by mutableStateOf<List<Product>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadCategories()
    }

    fun loadCategories() {
        viewModelScope.launch {
            isLoading = true
            repository.getCategories()
                .onSuccess {
                    categories = it
                    if (it.isNotEmpty() && selectedCategory == null) {
                        selectCategory(it.first())
                    }
                    isLoading = false
                }
                .onFailure { error ->
                    errorMessage = error.message
                    isLoading = false
                }
        }
    }

    fun selectCategory(category: Category) {
        selectedCategory = category
        loadProductsByCategory(category.name)
    }

    private fun loadProductsByCategory(category: String) {
        viewModelScope.launch {
            repository.getProducts(category = category)
                .onSuccess { products = it }
                .onFailure { products = emptyList() }
        }
    }
}
