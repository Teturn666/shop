package com.example.shop.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.shop.data.model.Address
import com.example.shop.data.network.AddressRequest
import kotlinx.coroutines.launch

/**
 * 地址 ViewModel
 */
class AddressViewModel(application: Application) : BaseViewModel(application) {

    var addresses by mutableStateOf<List<Address>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadAddresses()
    }

    fun loadAddresses() {
        viewModelScope.launch {
            isLoading = true
            repository.getAddresses()
                .onSuccess {
                    addresses = it
                    isLoading = false
                }
                .onFailure { error ->
                    errorMessage = error.message
                    isLoading = false
                }
        }
    }

    fun addAddress(
        name: String, phone: String, province: String,
        city: String, district: String, detail: String,
        isDefault: Boolean, onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.addAddress(
                AddressRequest(name, phone, province, city, district, detail, isDefault)
            )
                .onSuccess {
                    loadAddresses()
                    onSuccess()
                }
                .onFailure { error ->
                    errorMessage = error.message
                }
        }
    }

    fun updateAddress(
        id: String, name: String, phone: String, province: String,
        city: String, district: String, detail: String,
        isDefault: Boolean, onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateAddress(
                id, AddressRequest(name, phone, province, city, district, detail, isDefault)
            )
                .onSuccess {
                    loadAddresses()
                    onSuccess()
                }
                .onFailure { error ->
                    errorMessage = error.message
                }
        }
    }

    fun deleteAddress(id: String) {
        viewModelScope.launch {
            repository.deleteAddress(id)
                .onSuccess { loadAddresses() }
                .onFailure { error -> errorMessage = error.message }
        }
    }
}
