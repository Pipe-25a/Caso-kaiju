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

object MovimientoRepository {
    private val _movimientos = MutableStateFlow(DatosDePrueba.movimientos)
    val movimientos: StateFlow<List<Movimiento>> = _movimientos.asStateFlow()

    private var dao: MovimientoDao? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun inicializar(movimientoDao: MovimientoDao) {
        if (dao != null) return
        dao = movimientoDao
        scope.launch {
            val actuales = movimientoDao.listarTodos().first()
            if (actuales.isEmpty()) {
                DatosDePrueba.movimientos.forEach { movimientoDao.insertar(it.toEntity()) }
            }
            movimientoDao.listarTodos().collect { lista ->
                _movimientos.value = lista.map { it.toModel() }
            }
        }
    }

    fun obtenerTodo(): List<Movimiento> = _movimientos.value

    fun buscarPorId(id: String): Movimiento? = _movimientos.value.find { it.id == id }

    fun agregar(movimiento: Movimiento) {
        _movimientos.update { it + movimiento }
        dao?.let { d -> scope.launch { d.insertar(movimiento.toEntity()) } }
    }
}