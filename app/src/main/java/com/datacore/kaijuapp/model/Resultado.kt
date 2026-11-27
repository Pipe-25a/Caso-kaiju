package com.datacore.kaijuapp.model

// Resultado de una llamada al backend: o salió bien (con su valor) o falló (con un mensaje para el usuario)
sealed class Resultado<out T> {
    data class Exito<T>(val valor: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}