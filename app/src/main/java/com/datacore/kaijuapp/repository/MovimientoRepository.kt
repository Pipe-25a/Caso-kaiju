package com.datacore.kaijuapp.repository

import com.datacore.kaijuapp.data.local.MovimientoDao
import com.datacore.kaijuapp.data.local.toEntity
import com.datacore.kaijuapp.data.local.toModel
import com.datacore.kaijuapp.model.Movimiento
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MovimientoRepository(
    private val dao: MovimientoDao,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {
    private val _movimientos = MutableStateFlow(DatosDePrueba.movimientos.sortedByDescending { it.timestamp })
    val movimientos: StateFlow<List<Movimiento>> = _movimientos.asStateFlow()

    fun inicializar() {
        scope.launch {
            val actuales = dao.listarTodos().first()
            if (actuales.isEmpty()) {
                DatosDePrueba.movimientos.forEach { dao.insertar(it.toEntity()) }
            }
            dao.listarTodos().collect { lista ->
                _movimientos.value = lista.map { it.toModel() }.sortedByDescending { it.timestamp }
            }
        }
    }

    fun obtenerTodo(): List<Movimiento> = _movimientos.value

    fun buscarPorId(id: String): Movimiento? = _movimientos.value.find { it.id == id }

    fun agregar(movimiento: Movimiento) {
        _movimientos.update { (it + movimiento).sortedByDescending { m -> m.timestamp } }
        scope.launch { dao.insertar(movimiento.toEntity()) }
    }

    fun registrar(movimiento: Movimiento, nuevoStock: Int) {
        _movimientos.update { (it + movimiento).sortedByDescending { m -> m.timestamp } }
        scope.launch {
            dao.registrarYActualizarStock(movimiento.toEntity(), movimiento.codigoProducto, nuevoStock)
        }
    }
}
