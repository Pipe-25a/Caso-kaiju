package com.datacore.kaijuapp.repository

import com.datacore.kaijuapp.api.RetrofitClient
import com.datacore.kaijuapp.dto.LoginRequest
import com.datacore.kaijuapp.model.Usuario

//esto es un autenticardor de contraseña de usuarios
object UsuarioRepository {

    // Login local (el que ya tenías, queda de respaldo)
    fun autenticar(nombre: String, clave: String): Usuario? =
        DatosDePrueba.usuarios.find {
            it.nombre.equals(nombre.trim(),) && it.clave == clave
        }

    // Login contra el backend.
    // null = credenciales incorrectas (401). Si no hay conexión lanza excepción
    // y la captura SesionViewModel.
    suspend fun autenticarRemoto(nombre: String, clave: String): Usuario? {
        val resp = RetrofitClient.api.login(LoginRequest(nombre.trim(), clave))
        if (!resp.isSuccessful) return null
        val body = resp.body() ?: return null

        return Usuario(
            id = body.userId ?: return null,
            nombre = body.username ?: nombre.trim(),
            rol = traducirRol(body.role),
            clave = ""  // nunca guardamos la contraseña
        )
    }

    private fun traducirRol(rolBackend: String?): String = when (rolBackend) {
        "ADMIN" -> "Administrador"
        "VETERINARIO" -> "Encargado"
        else -> "Vendedor"
    }
}