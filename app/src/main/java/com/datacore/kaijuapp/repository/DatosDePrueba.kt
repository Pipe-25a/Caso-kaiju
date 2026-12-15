package com.datacore.kaijuapp.repository

import com.datacore.kaijuapp.model.Movimiento
import com.datacore.kaijuapp.model.Producto

object DatosDePrueba {
    val productos: List<Producto> = listOf(
        Producto(
            codigo = "1",
            nombre = "Camiseta Kaiju",
            descripcion = "Camiseta de algodón con estampado exclusivo",
            categoria = "Ropa",
            precio = 17990.0,
            stockMin = 1,
            stockActual = 5,
            stockMax = 20,
            tipo = "Camiseta",
            detalle = "Talla M"
        ),
        Producto(
            codigo = "2",
            nombre = "Pantalón Urbano",
            descripcion = "Pantalón cómodo y resistente",
            categoria = "Ropa",
            precio = 24990.0,
            stockMin = 1,
            stockActual = 6,
            stockMax = 15,
            tipo = "Pantalón",
            detalle = "Talla 42"
        ),
        Producto(
            codigo = "3",
            nombre = "Polerón con Gorro",
            descripcion = "Polerón cálido de lana sintética",
            categoria = "Ropa",
            precio = 29990.0,
            stockMin = 1,
            stockActual = 9,
            stockMax = 15,
            tipo = "Polerón",
            detalle = "Color negro"
        ),
        Producto(
            codigo = "4",
            nombre = "Guantes de Nieve",
            descripcion = "Guantes térmicos e impermeables",
            categoria = "Ropa",
            precio = 13990.0,
            stockMin = 1,
            stockActual = 8,
            stockMax = 20,
            tipo = "Guantes",
            detalle = "Talla única"
        ),
        Producto(
            codigo = "5",
            nombre = "Calcetines Deportivos",
            descripcion = "Pack de 3 pares de calcetines",
            categoria = "Ropa",
            precio = 5990.0,
            stockMin = 2,
            stockActual = 7,
            stockMax = 30,
            tipo = "Calcetines",
            detalle = "Algodón"
        ),
        Producto(
            codigo = "6",
            nombre = "Shorts de Verano",
            descripcion = "Short liviano para deporte y playa",
            categoria = "Ropa",
            precio = 15990.0,
            stockMin = 1,
            stockActual = 5,
            stockMax = 20,
            tipo = "Shorts",
            detalle = "Talla L"
        ),
        Producto(
            codigo = "7",
            nombre = "Zapatillas Deportivas",
            descripcion = "Zapatillas para running con amortiguación",
            categoria = "Calzado",
            precio = 39990.0,
            stockMin = 1,
            stockActual = 9,
            stockMax = 15,
            tipo = "Zapatillas",
            detalle = "Talla 41"
        ),
        Producto(
            codigo = "8",
            nombre = "Zapatos Formales",
            descripcion = "Zapatos de cuero para eventos formales",
            categoria = "Calzado",
            precio = 34990.0,
            stockMin = 1,
            stockActual = 7,
            stockMax = 12,
            tipo = "Zapatos",
            detalle = "Color café"
        ),
        Producto(
            codigo = "9",
            nombre = "Bufanda Larga",
            descripcion = "Bufanda suave para invierno",
            categoria = "Accesorios",
            precio = 8990.0,
            stockMin = 1,
            stockActual = 6,
            stockMax = 20,
            tipo = "Bufanda",
            detalle = "Lana"
        ),
        Producto(
            codigo = "10",
            nombre = "Gorro de Invierno",
            descripcion = "Gorro tejido estilo beanie",
            categoria = "Accesorios",
            precio = 6990.0,
            stockMin = 1,
            stockActual = 4,
            stockMax = 25,
            tipo = "Gorro",
            detalle = "Gris"
        )
    )

    val movimientos: List<Movimiento> = listOf(
        Movimiento(
            id = "1",
            codigoProducto = "1",
            tipo = "Entrada",
            cantidad = 5,
            motivo = "Reabastecimiento inicial",
            fecha = "12/10/2026",
            usuario = "Admin",
            timestamp = 1760270400000L
        ),
        Movimiento(
            id = "2",
            codigoProducto = "2",
            tipo = "Salida",
            cantidad = 2,
            motivo = "Venta en tienda",
            fecha = "13/10/2026",
            usuario = "Vendedor",
            timestamp = 1760356800000L
        )
    )
}
