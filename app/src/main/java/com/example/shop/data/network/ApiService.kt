package com.example.shop.data.network

import com.example.shop.data.model.*
import retrofit2.http.*

/**
 * REST API 接口定义
 * 所有与后端通信的接口都在这里声明
 */
interface ApiService {

    // ==================== 认证模块 ====================

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthResponse>

    @GET("auth/profile")
    suspend fun getProfile(): ApiResponse<User>

    @PUT("auth/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): ApiResponse<User>

    @POST("auth/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): ApiResponse<Unit>

    // ==================== 商品模块 ====================

    @GET("products")
    suspend fun getProducts(
        @Query("category") category: String? = null,
        @Query("categoryId") categoryId: String? = null,
        @Query("search") search: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20,
        @Query("sort") sort: String? = null
    ): ApiResponse<PagedResponse<Product>>

    @GET("products/{id}")
    suspend fun getProductDetail(@Path("id") id: String): ApiResponse<ProductDetailResponse>

    @GET("products/flash-sale")
    suspend fun getFlashSaleProducts(): ApiResponse<FlashSaleResponse>

    @GET("products/recommend")
    suspend fun getRecommendProducts(): ApiResponse<List<Product>>

    @GET("products/ranking")
    suspend fun getRankingProducts(): ApiResponse<List<Product>>

    // ==================== 分类模块 ====================

    @GET("categories")
    suspend fun getCategories(): ApiResponse<List<Category>>

    @GET("categories/banners")
    suspend fun getBanners(): ApiResponse<List<Banner>>

    // ==================== 购物车模块 ====================

    @GET("cart")
    suspend fun getCart(): ApiResponse<CartResponse>

    @POST("cart/add")
    suspend fun addToCart(@Body request: AddToCartRequest): ApiResponse<CartResponse>

    @PUT("cart/update")
    suspend fun updateCartItem(@Body request: UpdateCartRequest): ApiResponse<CartResponse>

    @DELETE("cart/remove/{productId}")
    suspend fun removeFromCart(@Path("productId") productId: String): ApiResponse<CartResponse>

    @DELETE("cart/clear")
    suspend fun clearCart(): ApiResponse<Unit>

    // ==================== 订单模块 ====================

    @GET("orders")
    suspend fun getOrders(
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): ApiResponse<PagedResponse<Order>>

    @GET("orders/{id}")
    suspend fun getOrderDetail(@Path("id") id: String): ApiResponse<Order>

    @POST("orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): ApiResponse<Order>

    @PUT("orders/{id}/pay")
    suspend fun payOrder(@Path("id") id: String): ApiResponse<Order>

    @PUT("orders/{id}/cancel")
    suspend fun cancelOrder(@Path("id") id: String): ApiResponse<Order>

    @DELETE("orders/{id}")
    suspend fun deleteOrder(@Path("id") id: String): ApiResponse<Unit>

    // ==================== 地址模块 ====================

    @GET("addresses")
    suspend fun getAddresses(): ApiResponse<List<Address>>

    @GET("addresses/{id}")
    suspend fun getAddressDetail(@Path("id") id: String): ApiResponse<Address>

    @POST("addresses")
    suspend fun addAddress(@Body request: AddressRequest): ApiResponse<Address>

    @PUT("addresses/{id}")
    suspend fun updateAddress(@Path("id") id: String, @Body request: AddressRequest): ApiResponse<Address>

    @DELETE("addresses/{id}")
    suspend fun deleteAddress(@Path("id") id: String): ApiResponse<Unit>

    // ==================== 社区模块 ====================

    @GET("community")
    suspend fun getCommunityPosts(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): ApiResponse<PagedResponse<CommunityPost>>
}

// ==================== 请求/响应数据类 ====================

data class LoginRequest(
    val phone: String? = null,
    val email: String? = null,
    val password: String
)

data class RegisterRequest(
    val phone: String,
    val password: String,
    val username: String? = null,
    val email: String? = null,
    val code: String? = null
)

data class AuthResponse(
    val token: String,
    val user: User
)

data class UpdateProfileRequest(
    val username: String? = null,
    val email: String? = null,
    val avatar: String? = null
)

data class ChangePasswordRequest(
    val oldPassword: String,
    val newPassword: String
)

data class PagedResponse<T>(
    val items: List<T>,
    val total: Int,
    val page: Int,
    val pageSize: Int,
    val totalPages: Int? = null
)

data class ProductDetailResponse(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val originalPrice: Double = 0.0,
    val image: String = "",
    val images: List<String> = emptyList(),
    val category: String = "",
    val categoryId: String = "",
    val sales: Int = 0,
    val rating: Double = 5.0,
    val reviews: Int = 0,
    val stock: Int = 100,
    val specs: List<ProductSpec> = emptyList(),
    val related: List<Product> = emptyList()
)

data class FlashSaleResponse(
    val items: List<Product>? = null,
    val endTime: String? = null
) {
    fun getProducts(): List<Product> = items ?: emptyList()
}

data class CartResponse(
    val id: String = "",
    val userId: String = "",
    val items: List<CartItemDto> = emptyList(),
    val totalPrice: Double = 0.0,
    val totalQuantity: Int = 0
)

data class CartItemDto(
    val productId: String,
    val productName: String,
    val productImage: String,
    val price: Double,
    val quantity: Int,
    val selectedSpec: Map<String, String> = emptyMap(),
    val addedAt: String? = null
)

data class AddToCartRequest(
    val productId: String,
    val productName: String,
    val productImage: String,
    val price: Double,
    val quantity: Int = 1,
    val selectedSpec: Map<String, String> = emptyMap()
)

data class UpdateCartRequest(
    val productId: String,
    val quantity: Int,
    val selectedSpec: Map<String, String> = emptyMap()
)

data class CreateOrderRequest(
    val items: List<OrderItemRequest>,
    val address: AddressDto,
    val paymentMethod: String,
    val deliveryMethod: String = "standard",
    val remark: String = ""
)

data class OrderItemRequest(
    val productId: String,
    val productName: String,
    val productImage: String,
    val price: Double,
    val quantity: Int,
    val selectedSpec: Map<String, String> = emptyMap()
)

data class AddressDto(
    val id: String? = null,
    val name: String,
    val phone: String,
    val province: String,
    val city: String,
    val district: String,
    val detail: String,
    val isDefault: Boolean = false
)

data class AddressRequest(
    val name: String,
    val phone: String,
    val province: String,
    val city: String,
    val district: String,
    val detail: String,
    val isDefault: Boolean = false
)

// 通用API响应包装
data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null
)
