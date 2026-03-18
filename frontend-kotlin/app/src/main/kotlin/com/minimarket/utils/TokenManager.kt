package com.minimarket.utils

import android.content.Context
import android.content.SharedPreferences

class TokenManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        AppConstants.PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun saveToken(token: String) {
        prefs.edit().putString(AppConstants.TOKEN_KEY, token).apply()
    }

    fun getToken(): String? {
        return prefs.getString(AppConstants.TOKEN_KEY, null)
    }

    fun hasToken(): Boolean {
        return getToken() != null
    }

    fun deleteToken() {
        prefs.edit().remove(AppConstants.TOKEN_KEY).apply()
    }

    fun saveUser(userId: Int, userName: String, userRole: String) {
        prefs.edit().apply {
            putInt("user_id", userId)
            putString("user_name", userName)
            putString("user_role", userRole)
        }.apply()
    }

    fun getUser(): Triple<Int, String, String>? {
        val userId = prefs.getInt("user_id", -1)
        val userName = prefs.getString("user_name", "") ?: ""
        val userRole = prefs.getString("user_role", "") ?: ""

        return if (userId != -1) {
            Triple(userId, userName, userRole)
        } else {
            null
        }
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
