package com.example.shop.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

/**
 * Token 本地存储管理
 * 使用 DataStore 安全存储 JWT Token 和用户信息
 */
class TokenManager(private val context: Context) {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shop_auth")

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("auth_token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_PHONE = stringPreferencesKey("user_phone")
        private val KEY_USER_AVATAR = stringPreferencesKey("user_avatar")
    }

    // 保存 Token
    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
        }
    }

    // 获取 Token (Flow)
    suspend fun getToken(): String {
        return context.dataStore.data.map { prefs ->
            prefs[KEY_TOKEN] ?: ""
        }.first()
    }

    // 获取 Token (同步，用于拦截器)
    fun getTokenSync(): String {
        return runBlocking {
            getToken()
        }
    }

    // 保存用户信息
    suspend fun saveUserInfo(userId: String, userName: String, phone: String, avatar: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USER_NAME] = userName
            prefs[KEY_USER_PHONE] = phone
            prefs[KEY_USER_AVATAR] = avatar
        }
    }

    // 获取用户信息
    suspend fun getUserId(): String {
        return context.dataStore.data.map { prefs -> prefs[KEY_USER_ID] ?: "" }.first()
    }

    suspend fun getUserName(): String {
        return context.dataStore.data.map { prefs -> prefs[KEY_USER_NAME] ?: "" }.first()
    }

    suspend fun getUserPhone(): String {
        return context.dataStore.data.map { prefs -> prefs[KEY_USER_PHONE] ?: "" }.first()
    }

    suspend fun getUserAvatar(): String {
        return context.dataStore.data.map { prefs -> prefs[KEY_USER_AVATAR] ?: "" }.first()
    }

    // 是否已登录
    suspend fun isLoggedIn(): Boolean {
        return getToken().isNotEmpty()
    }

    // 清除登录信息（退出登录）
    suspend fun clearAll() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
