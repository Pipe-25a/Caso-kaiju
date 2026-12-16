package com.datacore.kaijuapp.repository

import com.datacore.kaijuapp.data.local.ProductoDao
import com.datacore.kaijuapp.data.local.toEntity
import com.datacore.kaijuapp.data.local.toModel
import com.datacore.kaijuapp.model.Producto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InventarioRepository(
    private val dao: ProductoDao,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {
    private val _productos = MutableStateFlow(DatosDePrueba.productos)
    val productos: StateFlow<List<Producto>> = _productos.asStateFlow()

    fun inicializar() {
        scope.launch {
            val actuales = dao.listarTodos().first()
            if (actuales.isEmpty()) {
                DatosDePrueba.productos.forEach { dao.insertar(it.toEntity()) }
            }
            dao.listarTodos().collect { lista ->
                _productos.value = lista.map { it.toModel() }
            }
        }
    }

    fun buscarPorCodigo(codigo: String): Producto? =
        _productos.value.firstOrNull { it.codigo == codigo }

    fun agregar(p: Producto): Producto {
        val codigoIngresado = p.codigo.trim()
        if (codigoIngresado.isNotBlank() && buscarPorCodigo(codigoIngresado) != null) {
            throw IllegalArgumentException("Código duplicado")
        }
        val codigoFinal = codigoIngresado.ifBlank {
            ((_productos.value.mapNotNull { it.codigo.toIntOrNull() }.maxOrNull() ?: 0) + 1).toString()
        }
        val nuevo = p.copy(codigo = codigoFinal)
        _productos.update { it + nuevo }
        scope.launch { dao.insertar(nuevo.toEntity()) }
        return nuevo
    }

    fun actualizar(p: Producto) {
        _productos.update { lista -> lista.map { if (it.codigo == p.codigo) p else it } }
        scope.launch { dao.actualizar(p.toEntity()) }
    }

    fun eliminarPorCodigo(codigo: String): Boolean {
        val existe = buscarPorCodigo(codigo) != null
        _productos.update { lista -> lista.filterNot { it.codigo == codigo } }
        scope.launch { dao.eliminarPorCodigo(codigo) }
        return existe
    }
}
