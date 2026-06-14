package com.example.shop.data.model

import com.google.gson.annotations.SerializedName

data class Product(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val originalPrice: Double,
    val image: String,
    val images: List<String>,
    val category: String,
    @SerializedName("categoryId")
    val categoryId: String = "",
    val sales: Int = 0,
    val rating: Double = 5.0,
    val reviews: Int = 0,
    val stock: Int = 100,
    val specs: List<ProductSpec> = emptyList()
)

data class ProductSpec(
    val name: String,
    val options: List<String>
)

data class Category(
    val id: String,
    val name: String,
    val icon: String,
    val subCategories: List<SubCategory> = emptyList()
)

data class SubCategory(
    val id: String,
    val name: String
)

data class CartItem(
    val product: Product,
    var quantity: Int,
    val selectedSpec: Map<String, String> = emptyMap()
)

data class Order(
    val id: String,
    val items: List<OrderItem>,
    val totalPrice: Double,
    val status: String,
    @SerializedName("orderTime")
    val orderTimeStr: String = "",
    val address: Address,
    val paymentMethod: String = "",
    @SerializedName("productPrice")
    val productPrice: Double = 0.0,
    @SerializedName("deliveryFee")
    val deliveryFee: Double = 0.0,
    @SerializedName("deliveryMethod")
    val deliveryMethod: String = "standard",
    val remark: String = ""
) {
    // 为了兼容原有代码中的 OrderStatus 枚举
    fun getOrderStatus(): OrderStatus {
        return try {
            OrderStatus.valueOf(status)
        } catch (e: Exception) {
            OrderStatus.PENDING_PAYMENT
        }
    }

    // 兼容原有代码中的 Long 类型 orderTime
    fun getOrderTimeMillis(): Long {
        return try {
            if (orderTimeStr.isNotEmpty()) {
                java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
                    .parse(orderTimeStr)?.time ?: System.currentTimeMillis()
            } else System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }
}

data class OrderItem(
    @SerializedName("productId")
    val productId: String = "",
    @SerializedName("productName")
    val productName: String = "",
    @SerializedName("productImage")
    val productImage: String = "",
    val price: Double = 0.0,
    val quantity: Int = 1,
    @SerializedName("selectedSpec")
    val selectedSpec: Map<String, String> = emptyMap()
)

enum class OrderStatus {
    PENDING_PAYMENT,
    PAID,
    SHIPPED,
    DELIVERED,
    COMPLETED,
    CANCELLED
}

data class Address(
    val id: String,
    val name: String,
    val phone: String,
    val province: String,
    val city: String,
    val district: String,
    val detail: String,
    val isDefault: Boolean = false
)

data class User(
    val id: String,
    val username: String,
    val phone: String = "",
    val email: String = "",
    val avatar: String = "",
    val level: Int = 1,
    val points: Int = 0,
    @SerializedName("balance")
    val balance: Double = 0.0
)

data class Banner(
    val id: String,
    val image: String,
    val title: String,
    val link: String
)

data class CommunityPost(
    val id: String,
    @SerializedName("authorId")
    val authorId: String = "",
    @SerializedName("authorName")
    val authorName: String = "",
    @SerializedName("authorAvatar")
    val authorAvatar: String = "",
    val author: User? = null,
    val images: List<String>,
    val content: String,
    val likes: Int = 0,
    val comments: Int = 0,
    @SerializedName("publishTime")
    val publishTimeStr: String = "",
    val tags: List<String> = emptyList()
) {
    // 获取作者信息（兼容两种格式）
    fun getAuthorUser(): User {
        return author ?: User(
            id = authorId,
            username = authorName,
            avatar = authorAvatar
        )
    }

    fun getPublishTimeMillis(): Long {
        return try {
            if (publishTimeStr.isNotEmpty()) {
                java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
                    .parse(publishTimeStr)?.time ?: System.currentTimeMillis()
            } else System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }
}
