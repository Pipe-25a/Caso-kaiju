package com.datacore.kaijuapp.model

data class Movimiento(
    val id: String,
    val codigoProducto: String,
    val tipo: String,
    val cantidad: Int,
    val motivo: String,
    val fecha: String,
    val usuario: String,
    val timestamp: Long = 0L
)
