package com.datacore.kaijuapp.model

data class ErroresUsuarioForm(
    val nombre: String? = null,
    val email: String? = null,
    val clave: String? = null
) {
    val hayErrores: Boolean get() = nombre != null || email != null || clave != null
}

// Mismas reglas que el backend: contraseña de 8 a 72 caracteres, correo válido
object ValidadorUsuario {
    private val formatoCorreo = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun validar(nombre: String, email: String, clave: String, esNuevo: Boolean): ErroresUsuarioForm {
        val errorNombre = if (nombre.isBlank()) "Ingresa el nombre de usuario" else null
        val errorEmail = when {
            email.isBlank() -> "Ingresa el correo"
            !formatoCorreo.matches(email.trim()) -> "El correo no es válido"
            else -> null
        }
        // Al editar, dejar la contraseña vacía significa "no cambiarla"
        val errorClave = when {
            !esNuevo && clave.isEmpty() -> null
            clave.length < 8 || clave.length > 72 -> "La contraseña debe tener entre 8 y 72 caracteres"
            else -> null
        }
        return ErroresUsuarioForm(errorNombre, errorEmail, errorClave)
    }
}