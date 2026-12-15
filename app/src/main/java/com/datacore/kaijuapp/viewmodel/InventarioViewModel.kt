package com.datacore.kaijuapp.viewmodel

import androidx.lifecycle.ViewModel
import com.datacore.kaijuapp.model.Producto
import com.datacore.kaijuapp.repository.InventarioRepository
import com.datacore.kaijuapp.repository.ServiceLocator
import kotlinx.coroutines.flow.StateFlow

class InventarioViewModel(
    private val repo: InventarioRepository = ServiceLocator.inventarioRepository
) : ViewModel() {

    val productos: StateFlow<List<Producto>> = repo.productos

    fun agregar(producto: Producto): Producto = repo.agregar(producto)

    fun actualizar(producto: Producto) = repo.actualizar(producto)

    fun eliminar(producto: Producto): Boolean = repo.eliminarPorCodigo(producto.codigo)
}
