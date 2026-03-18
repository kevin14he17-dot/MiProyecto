package com.minimarket.data.dto

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val error: ErrorResponse?
)

data class ErrorResponse(
    val message: String,
    val code: String?
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    @SerializedName("user")
    val user: UserDto,
    @SerializedName("tokens")
    val tokens: TokenResponse
)

data class TokenResponse(
    @SerializedName("accessToken")
    val accessToken: String,
    @SerializedName("refreshToken")
    val refreshToken: String?
)

data class UserDto(
    @SerializedName("userId")
    val userId: Int,
    @SerializedName("full_name")
    val fullName: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("role_name")
    val roleName: String
)
