package com.datacore.kaijuapp.viewmodel

import androidx.lifecycle.ViewModel
import com.datacore.kaijuapp.model.FormularioProductoEstado
import com.datacore.kaijuapp.model.Producto
import com.datacore.kaijuapp.repository.InventarioRepository
import com.datacore.kaijuapp.repository.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProductoViewModel(
    private val repo: InventarioRepository = ServiceLocator.inventarioRepository
) : ViewModel() {

    private val _estadoFormulario = MutableStateFlow(FormularioProductoEstado())
    val estadoFormulario: StateFlow<FormularioProductoEstado> = _estadoFormulario.asStateFlow()

    fun actualizarCodigo(valor: String) = _estadoFormulario.update {
        it.copy(codigo = valor, errores = it.errores.copy(errorCodigo = null))
    }
    fun actualizarNombre(valor: String) = _estadoFormulario.update { it.copy(nombre = valor) }
    fun actualizarDescripcion(valor: String) = _estadoFormulario.update { it.copy(descripcion = valor) }
    fun actualizarCategoria(valor: String) = _estadoFormulario.update { it.copy(categoria = valor) }
    fun actualizarPrecio(valor: String) = _estadoFormulario.update { it.copy(precio = valor) }
    fun actualizarStockMin(valor: String) = _estadoFormulario.update { it.copy(stockMin = valor) }
    fun actualizarStockActual(valor: String) = _estadoFormulario.update { it.copy(stockActual = valor) }
    fun actualizarStockMax(valor: String) = _estadoFormulario.update { it.copy(stockMax = valor) }
    fun actualizarTipo(valor: String) = _estadoFormulario.update { it.copy(tipo = valor) }
    fun actualizarDetalle(valor: String) = _estadoFormulario.update { it.copy(detalle = valor) }
    fun actualizarFotoUri(uri: String?) = _estadoFormulario.update { it.copy(fotoUri = uri) }

    fun cargarProducto(p: Producto) {
        _estadoFormulario.value = FormularioProductoEstado(
            codigo = p.codigo,
            nombre = p.nombre,
            descripcion = p.descripcion,
            categoria = p.categoria,
            precio = p.precio.toString(),
            stockMin = p.stockMin.toString(),
            stockActual = p.stockActual.toString(),
            stockMax = p.stockMax.toString(),
            tipo = p.tipo,
            detalle = p.detalle,
            fotoUri = p.fotoUri
        )
    }

    private fun validarCodigo(): Boolean {
        val codigo = _estadoFormulario.value.codigo.trim()
        val error = when {
            codigo.isBlank() -> "El código es obligatorio"
            repo.buscarPorCodigo(codigo) == null -> "No existe un producto con ese código"
            else -> null
        }
        _estadoFormulario.update { it.copy(errores = it.errores.copy(errorCodigo = error)) }
        return error == null
    }

    private fun validarFormulario(): Boolean {
        val estado = _estadoFormulario.value

        val precio = estado.precio.replace(',', '.').toDoubleOrNull()
        val stockMin = estado.stockMin.toIntOrNull()
        val stockMax = estado.stockMax.toIntOrNull()
        val stockActual = estado.stockActual.toIntOrNull()

        val errorNombre = if (estado.nombre.isBlank()) "El nombre es obligatorio" else null
        val errorCategoria = if (estado.categoria.isBlank()) "La categoría es obligatoria" else null
        val errorTipo = if (estado.tipo.isBlank()) "El tipo es obligatorio" else null
        val errorPrecio = when {
            estado.precio.isBlank() -> "El precio es obligatorio"
            precio == null -> "El precio debe ser un número"
            precio.isNaN() || precio.isInfinite() -> "El precio debe ser un número válido"
            precio <= 0.0 -> "El precio debe ser mayor a 0"
            else -> null
        }
        val errorStockMin = when {
            estado.stockMin.isBlank() -> "El stock mínimo es obligatorio"
            stockMin == null -> "Debe ser un número entero"
            stockMin < 0 -> "No puede ser negativo"
            else -> null
        }
        val errorStockMax = when {
            estado.stockMax.isBlank() -> "El stock máximo es obligatorio"
            stockMax == null -> "Debe ser un número entero"
            stockMax < 0 -> "No puede ser negativo"
            stockMin != null && stockMax < stockMin -> "No puede ser menor al stock mínimo"
            else -> null
        }
        val errorStockActual = when {
            estado.stockActual.isBlank() -> "El stock actual es obligatorio"
            stockActual == null -> "Debe ser un número entero"
            stockActual < 0 -> "No puede ser negativo"
            stockMax != null && stockActual > stockMax -> "No puede superar el stock máximo"
            else -> null
        }

        _estadoFormulario.update {
            it.copy(
                errores = it.errores.copy(
                    errorNombre = errorNombre,
                    errorCategoria = errorCategoria,
                    errorPrecio = errorPrecio,
                    errorStockMin = errorStockMin,
                    errorStockActual = errorStockActual,
                    errorStockMax = errorStockMax,
                    errorTipo = errorTipo
                )
            )
        }
        return listOf(
            errorNombre, errorCategoria, errorTipo, errorPrecio,
            errorStockMin, errorStockActual, errorStockMax
        ).all { it == null }
    }

    private fun construirProducto(codigo: String): Producto {
        val estado = _estadoFormulario.value
        return Producto(
            codigo = codigo,
            nombre = estado.nombre.trim(),
            descripcion = estado.descripcion.ifBlank { "Sin descripción" },
            categoria = estado.categoria.trim(),
            precio = estado.precio.replace(',', '.').toDouble(),
            stockMin = estado.stockMin.toInt(),
            stockActual = estado.stockActual.toInt(),
            stockMax = estado.stockMax.toInt(),
            tipo = estado.tipo.trim(),
            detalle = estado.detalle.trim(),
            fotoUri = estado.fotoUri
        )
    }

    fun crearProductoSiEsValido(): Producto? {
        val codigoIngresado = _estadoFormulario.value.codigo.trim()
        if (codigoIngresado.isNotBlank() && repo.buscarPorCodigo(codigoIngresado) != null) {
            _estadoFormulario.update {
                it.copy(errores = it.errores.copy(errorCodigo = "Ya existe un producto con ese código"))
            }
            return null
        }
        if (!validarFormulario()) return null
        val producto = construirProducto(codigo = codigoIngresado)
        _estadoFormulario.value = FormularioProductoEstado()
        return producto
    }

    fun eliminarProductoSiEsValido(): Producto? {
        if (!validarCodigo()) return null

        val codigo = _estadoFormulario.value.codigo.trim()
        val producto = repo.buscarPorCodigo(codigo) ?: return null

        val eliminado = repo.eliminarPorCodigo(codigo)
        if (!eliminado) return null

        _estadoFormulario.value = FormularioProductoEstado()
        return producto
    }

    fun modificarProductoSiEsValido(): Producto? {
        val codigoOk = validarCodigo()
        val formularioOk = validarFormulario()
        if (!codigoOk || !formularioOk) return null
        val producto = construirProducto(codigo = _estadoFormulario.value.codigo.trim())
        _estadoFormulario.value = FormularioProductoEstado()
        return producto
    }

    fun limpiarFormulario() { _estadoFormulario.value = FormularioProductoEstado() }

    fun eliminar(producto: Producto): Boolean = repo.eliminarPorCodigo(producto.codigo)
}
