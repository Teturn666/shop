package com.example.shop.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.shop.data.model.CommunityPost
import kotlinx.coroutines.launch

/**
 * 社区/发现 ViewModel
 */
class CommunityViewModel(application: Application) : BaseViewModel(application) {

    var posts by mutableStateOf<List<CommunityPost>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadPosts()
    }

    fun loadPosts(page: Int = 1) {
        viewModelScope.launch {
            isLoading = true
            repository.getCommunityPosts(page)
                .onSuccess {
                    posts = it
                    isLoading = false
                }
                .onFailure { error ->
                    errorMessage = error.message
                    isLoading = false
                }
        }
    }
}
