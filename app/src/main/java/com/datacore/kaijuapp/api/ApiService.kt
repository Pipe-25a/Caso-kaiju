package com.datacore.kaijuapp.api

import com.datacore.kaijuapp.dto.LoginRequest
import com.datacore.kaijuapp.dto.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
}