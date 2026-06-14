package com.example.shop.data.repository

import com.example.shop.data.local.TokenManager
import com.example.shop.data.model.*
import com.example.shop.data.network.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 主数据仓库 - 统一管理所有 API 调用
 * 对外提供简洁的数据访问接口，屏蔽网络细节
 */
class ShopRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    // ==================== 认证 ====================

    suspend fun login(phone: String, password: String): Result<AuthResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.login(LoginRequest(phone = phone, password = password))
            if (response.success && response.data != null) {
                // 保存 Token 和用户信息
                tokenManager.saveToken(response.data.token)
                tokenManager.saveUserInfo(
                    userId = response.data.user.id,
                    userName = response.data.user.username,
                    phone = response.data.user.phone,
                    avatar = response.data.user.avatar
                )
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "登录失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun register(phone: String, password: String, username: String?): Result<AuthResponse> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.register(
                    RegisterRequest(phone = phone, password = password, username = username)
                )
                if (response.success && response.data != null) {
                    tokenManager.saveToken(response.data.token)
                    tokenManager.saveUserInfo(
                        userId = response.data.user.id,
                        userName = response.data.user.username,
                        phone = response.data.user.phone,
                        avatar = response.data.user.avatar
                    )
                    Result.success(response.data)
                } else {
                    Result.failure(Exception(response.message ?: "注册失败"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("网络错误: ${e.localizedMessage}"))
            }
        }

    suspend fun getProfile(): Result<User> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getProfile()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "获取用户信息失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    suspend fun logout() {
        tokenManager.clearAll()
    }

    // ==================== 商品 ====================

    suspend fun getProducts(
        category: String? = null,
        search: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
        sort: String? = null
    ): Result<List<Product>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getProducts(
                category = category, search = search, page = page,
                pageSize = pageSize, sort = sort
            )
            if (response.success && response.data != null) {
                Result.success(response.data.items)
            } else {
                Result.failure(Exception(response.message ?: "获取商品失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun getProductDetail(id: String): Result<ProductDetailResponse> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.getProductDetail(id)
                if (response.success && response.data != null) {
                    Result.success(response.data)
                } else {
                    Result.failure(Exception(response.message ?: "获取商品详情失败"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("网络错误: ${e.localizedMessage}"))
            }
        }

    suspend fun getFlashSaleProducts(): Result<List<Product>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getFlashSaleProducts()
            if (response.success && response.data != null) {
                Result.success(response.data.getProducts())
            } else {
                Result.failure(Exception(response.message ?: "获取抢购商品失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun getRecommendProducts(): Result<List<Product>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getRecommendProducts()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "获取推荐商品失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun getRankingProducts(): Result<List<Product>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getRankingProducts()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "获取排行榜失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    // ==================== 分类 ====================

    suspend fun getCategories(): Result<List<Category>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getCategories()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "获取分类失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun getBanners(): Result<List<Banner>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getBanners()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "获取轮播图失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    // ==================== 购物车 ====================

    suspend fun getCart(): Result<CartResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getCart()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "获取购物车失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun addToCart(
        productId: String, productName: String, productImage: String,
        price: Double, quantity: Int = 1, selectedSpec: Map<String, String> = emptyMap()
    ): Result<CartResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.addToCart(
                AddToCartRequest(productId, productName, productImage, price, quantity, selectedSpec)
            )
            if (response.success) {
                Result.success(response.data ?: CartResponse())
            } else {
                Result.failure(Exception(response.message ?: "添加失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun updateCartItem(productId: String, quantity: Int, selectedSpec: Map<String, String> = emptyMap()): Result<CartResponse> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.updateCartItem(UpdateCartRequest(productId, quantity, selectedSpec))
                if (response.success) {
                    Result.success(response.data ?: CartResponse())
                } else {
                    Result.failure(Exception(response.message ?: "更新失败"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("网络错误: ${e.localizedMessage}"))
            }
        }

    suspend fun removeFromCart(productId: String): Result<CartResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.removeFromCart(productId)
            if (response.success) {
                Result.success(response.data ?: CartResponse())
            } else {
                Result.failure(Exception(response.message ?: "删除失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    // ==================== 订单 ====================

    suspend fun getOrders(status: String? = null, page: Int = 1): Result<List<Order>> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.getOrders(status = status, page = page)
                if (response.success && response.data != null) {
                    Result.success(response.data.items)
                } else {
                    Result.failure(Exception(response.message ?: "获取订单失败"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("网络错误: ${e.localizedMessage}"))
            }
        }

    suspend fun getOrderDetail(id: String): Result<Order> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getOrderDetail(id)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "获取订单详情失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun createOrder(request: CreateOrderRequest): Result<Order> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createOrder(request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "创建订单失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun payOrder(id: String): Result<Order> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.payOrder(id)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "支付失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun cancelOrder(id: String): Result<Order> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.cancelOrder(id)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "取消失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    // ==================== 地址 ====================

    suspend fun getAddresses(): Result<List<Address>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAddresses()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "获取地址失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun addAddress(request: AddressRequest): Result<Address> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.addAddress(request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "添加地址失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    suspend fun updateAddress(id: String, request: AddressRequest): Result<Address> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.updateAddress(id, request)
                if (response.success && response.data != null) {
                    Result.success(response.data)
                } else {
                    Result.failure(Exception(response.message ?: "更新地址失败"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("网络错误: ${e.localizedMessage}"))
            }
        }

    suspend fun deleteAddress(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteAddress(id)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message ?: "删除地址失败"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("网络错误: ${e.localizedMessage}"))
        }
    }

    // ==================== 社区 ====================

    suspend fun getCommunityPosts(page: Int = 1): Result<List<CommunityPost>> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.getCommunityPosts(page = page)
                if (response.success && response.data != null) {
                    Result.success(response.data.items)
                } else {
                    Result.failure(Exception(response.message ?: "获取社区帖子失败"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("网络错误: ${e.localizedMessage}"))
            }
        }
}
