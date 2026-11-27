package com.datacore.kaijuapp.model

// Usuario de la app. Vive en el backend: aquí solo se muestra y se edita.
// "clave" solo se usa en la base local antigua (UsuarioEntity); con el backend queda vacía.
data class Usuario(
    val id: String,
    val nombre: String,
    val rol: String,
    val clave: String = "",
    val email: String = "",
    val activo: Boolean = true
)