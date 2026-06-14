package com.example.shop.data.network

/**
 * API 基础配置
 * 部署后端后替换 BASE_URL 为实际地址
 */
object ApiConfig {
    // 本地开发地址
    const val BASE_URL_LOCAL = "http://10.0.2.2:3000/api/"

    // CloudStudio 部署地址（部署后替换）
    const val BASE_URL_REMOTE = "http://10.0.2.2:3000/api/"

    // 当前使用的 BASE_URL
    var BASE_URL: String = BASE_URL_LOCAL
}
