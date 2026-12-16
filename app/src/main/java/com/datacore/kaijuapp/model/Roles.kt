package com.datacore.kaijuapp.model

// Perfiles de Kaiju y su rol equivalente en el backend (ADMIN, ENCARGADO, VENDEDOR).
// Cualquier otro rol (por ejemplo CLIENTE) no tiene acceso a la app.
object Roles {
    const val ADMINISTRADOR = "Administrador"
    const val ENCARGADO = "Encargado"
    const val VENDEDOR = "Vendedor"

    val asignables = listOf(ADMINISTRADOR, ENCARGADO, VENDEDOR)

    fun aApp(rolBackend: String?): String = when (rolBackend?.trim()?.uppercase()?.removePrefix("ROLE_")) {
        "ADMIN" -> ADMINISTRADOR
        "ENCARGADO" -> ENCARGADO
        "VENDEDOR" -> VENDEDOR
        else -> rolBackend ?: "Sin rol"
    }

    fun aBackend(rolApp: String): String = when (rolApp) {
        ADMINISTRADOR -> "ADMIN"
        ENCARGADO -> "ENCARGADO"
        VENDEDOR -> "VENDEDOR"
        else -> rolApp.uppercase()
    }
}