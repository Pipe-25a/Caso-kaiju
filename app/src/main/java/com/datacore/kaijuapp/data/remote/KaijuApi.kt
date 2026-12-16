package com.datacore.kaijuapp.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// ---- Objetos que viajan entre la app y el backend de usuarios ----

data class LoginRequest(val identifier: String, val password: String)

data class AuthResponse(
    val accessToken: String,
    val tokenType: String? = null,
    val expiresIn: Long? = null,
    val userId: String,
    val username: String,
    val email: String? = null,
    val role: String? = null
)

// password solo se envía al crear o al cambiarla; el backend nunca la devuelve
data class UsuarioDto(
    val idUser: String? = null,
    val username: String,
    val password: String? = null,
    val email: String,
    val active: Boolean? = null,
    val roleId: String? = null
)

data class RolDto(val idRole: String, val name: String)

// ---- Endpoints del backend (base: http://<host>:8080/api/v1/) ----
interface KaijuApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @GET("users")
    suspend fun listarUsuarios(): Response<List<UsuarioDto>>

    @POST("users")
    suspend fun crearUsuario(@Body usuario: UsuarioDto): Response<UsuarioDto>

    @PUT("users/{id}")
    suspend fun actualizarUsuario(@Path("id") id: String, @Body usuario: UsuarioDto): Response<UsuarioDto>

    @DELETE("users/{id}")
    suspend fun eliminarUsuario(@Path("id") id: String): Response<Unit>

    @GET("roles")
    suspend fun listarRoles(): Response<List<RolDto>>
}