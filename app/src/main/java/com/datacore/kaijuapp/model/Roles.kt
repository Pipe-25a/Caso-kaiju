package com.datacore.kaijuapp.model

// Perfiles de la app Kaiju mapeados a los roles reales de PostgreSQL en AWS (ADMIN, VETERINARIO, CLIENTE)
object Roles {
    const val ADMINISTRADOR = "Administrador"
    const val ENCARGADO = "Encargado"
    const val VENDEDOR = "Vendedor"

    val asignables = listOf(ADMINISTRADOR, ENCARGADO, VENDEDOR)

    fun aApp(rolBackend: String?): String = when (rolBackend?.trim()?.uppercase()?.removePrefix("ROLE_")) {
        "ADMIN" -> ADMINISTRADOR
        "ENCARGADO", "VETERINARIO" -> ENCARGADO
        "VENDEDOR", "CLIENTE" -> VENDEDOR
        else -> rolBackend ?: "Sin rol"
    }

    fun aBackend(rolApp: String): String = when (rolApp) {
        ADMINISTRADOR -> "ADMIN"
        ENCARGADO -> "VETERINARIO"
        VENDEDOR -> "CLIENTE"
        else -> rolApp.uppercase()
    }
}