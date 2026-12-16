package com.datacore.kaijuapp

import com.datacore.kaijuapp.model.ReglasInventario.calcularNuevoStock
import com.datacore.kaijuapp.model.ReglasInventario.esStockBajo
import com.datacore.kaijuapp.model.ReglasInventario.validarMovimiento
import org.junit.Assert.*
import org.junit.Test

class ReglasInventarioTest {
    @Test fun entradaValida() {
        assertNull(validarMovimiento("Entrada", 5, 10, ""))
        assertEquals(15, calcularNuevoStock("Entrada", 10, 5))
    }

    @Test fun entradaConCantidadInvalida() {
        listOf(null, 0, -1).forEach {
            assertEquals("Ingresa una cantidad válida", validarMovimiento("Entrada", it, 10, ""))
        }
    }

    @Test fun salidaValidaHastaDejarStockCero() {
        assertNull(validarMovimiento("Salida", 10, 10, ""))
        assertEquals(0, calcularNuevoStock("Salida", 10, 10))
    }

    @Test fun salidaMayorAlStockSeRechaza() {
        assertEquals("Stock insuficiente (disponible: 10)", validarMovimiento("Salida", 11, 10, ""))
    }

    @Test fun ajusteConMotivoReemplazaElStock() {
        assertNull(validarMovimiento("Ajuste", 0, 10, "Conteo físico"))
        assertEquals(3, calcularNuevoStock("Ajuste", 10, 3))
    }

    @Test fun ajusteSinMotivoSeRechaza() {
        assertEquals("El motivo es obligatorio para un ajuste", validarMovimiento("Ajuste", 3, 10, "  "))
    }

    @Test fun ajusteNegativoSeRechaza() {
        assertEquals("Ingresa una cantidad válida", validarMovimiento("Ajuste", -1, 10, "x"))
    }

    @Test fun tipoDesconocidoNoCambiaElStock() {
        assertEquals(10, calcularNuevoStock("Otro", 10, 5))
    }

    @Test fun stockBajoIncluyeElMinimo() {
        assertTrue(esStockBajo(1, 2))
        assertTrue(esStockBajo(2, 2))
        assertFalse(esStockBajo(3, 2))
    }
}
