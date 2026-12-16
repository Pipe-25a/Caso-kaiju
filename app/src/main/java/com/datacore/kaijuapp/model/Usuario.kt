package com.datacore.kaijuapp.model

// Usuario de la app. Vive en el backend: aquí solo se muestra y se edita.
// "clave" no se usa con el backend (la contraseña nunca vuelve del servidor).
data class Usuario(
    val id: String,
    val nombre: String,
    val rol: String,
    val clave: String = "",
    val email: String = "",
    val activo: Boolean = true
)