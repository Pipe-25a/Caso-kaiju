package com.datacore.kaijuapp.dto

data class LoginResponse(
    val accessToken: String?,
    val tokenType: String?,
    val expiresIn: Long?,
    val userId: String?,
    val username: String?,
    val email: String?,
    val role: String?
)