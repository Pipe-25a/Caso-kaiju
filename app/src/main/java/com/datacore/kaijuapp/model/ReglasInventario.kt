package com.datacore.kaijuapp.model

object ReglasInventario {
    fun validarMovimiento(
        tipo: String,
        cantidad: Int?,
        stockActual: Int,
        motivo: String
    ): String? = when {
        cantidad == null || (tipo != "Ajuste" && cantidad <= 0) || (tipo == "Ajuste" && cantidad < 0) ->
            "Ingresa una cantidad válida"
        tipo == "Ajuste" && motivo.isBlank() ->
            "El motivo es obligatorio para un ajuste"
        tipo == "Salida" && cantidad > stockActual ->
            "Stock insuficiente (disponible: $stockActual)"
        else -> null
    }

    fun calcularNuevoStock(tipo: String, stockActual: Int, cantidad: Int): Int = when (tipo) {
        "Entrada" -> stockActual + cantidad
        "Salida" -> stockActual - cantidad
        "Ajuste" -> cantidad
        else -> stockActual
    }

    fun esStockBajo(stockActual: Int, stockMin: Int): Boolean = stockActual <= stockMin
}
