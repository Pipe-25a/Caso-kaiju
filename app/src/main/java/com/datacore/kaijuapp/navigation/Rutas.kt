package com.datacore.kaijuapp.navigation

sealed class Rutas(val ruta: String) {
        object Login       : Rutas("login")
        object Menu        : Rutas("menu")
        object Lista       : Rutas("lista")
        object Agregar     : Rutas("agregar")
        object Eliminar    : Rutas("eliminar")
        object Movimientos : Rutas("movimientos")
        object Usuarios    : Rutas("usuarios")
        object Alertas     : Rutas("alertas")
        object Modificar : Rutas("modificar/{codigo}") {
                fun crear(codigo: String) = "modificar/${android.net.Uri.encode(codigo)}"
        }
        object DetalleProducto : Rutas("detalle_producto/{codigo}") {
                fun crear(codigo: String) = "detalle_producto/${android.net.Uri.encode(codigo)}"
        }
        object DetalleMovimiento : Rutas("detalle_movimiento/{id}") {
                fun crear(id: String) = "detalle_movimiento/$id"
        }
}