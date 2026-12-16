package com.datacore.kaijuapp

import com.datacore.kaijuapp.data.local.toEntity
import com.datacore.kaijuapp.model.Movimiento
import com.datacore.kaijuapp.model.Producto
import com.datacore.kaijuapp.repository.InventarioRepository
import com.datacore.kaijuapp.repository.MovimientoRepository
import com.datacore.kaijuapp.viewmodel.InventarioViewModel
import com.datacore.kaijuapp.viewmodel.MovimientoViewModel
import com.datacore.kaijuapp.viewmodel.ProductoViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Test

class InventarioLocalTest {
    private val scope = CoroutineScope(Dispatchers.Unconfined)
    private val producto = Producto("A1", "Figura", "d", "Figuras", 10.0, 2, 5, 10, "Figura", "")
    private val movimiento = Movimiento("m1", "A1", "Entrada", 3, "Compra", "16/12/2026", "Admin", 1L)

    @Test fun registrarGuardaMovimientoYStock() {
        val dao = FakeMovimientoDao(listOf(movimiento.toEntity()))
        val repo = MovimientoRepository(dao, scope).apply { inicializar() }
        val nuevo = movimiento.copy(id = "m2", timestamp = 2L)

        repo.registrar(nuevo, 8)

        assertEquals(listOf("m2", "m1"), repo.obtenerTodo().map { it.id })
        assertEquals(8, dao.stock["A1"])
        assertEquals(nuevo, repo.buscarPorId("m2"))
    }

    @Test fun baseVaciaSeCargaConDatosIniciales() {
        val movimientos = FakeMovimientoDao()
        val productos = FakeProductoDao()
        MovimientoRepository(movimientos, scope).inicializar()
        InventarioRepository(productos, scope).inicializar()
        assertTrue(movimientos.datos.value.isNotEmpty())
        assertTrue(productos.datos.value.isNotEmpty())
    }

    @Test fun movimientoViewModelAgregaYBusca() {
        val repo = MovimientoRepository(FakeMovimientoDao(), scope)
        val vm = MovimientoViewModel(repo)
        vm.agregarMovimiento(movimiento)
        vm.registrarMovimiento(movimiento.copy(id = "m2"), producto)
        assertEquals("m1", vm.buscarPorId("m1")?.id)
        assertNull(vm.buscarPorId(null))
    }

    @Test fun movimientoIncompletoMuestraErrores() {
        val vm = MovimientoViewModel(MovimientoRepository(FakeMovimientoDao(), scope))
        assertNull(vm.crearMovimientoSiEsValido())
        assertEquals("La cantidad es obligatoria", vm.estadoFormulario.value.errores.errorCantidad)
        vm.actualizarCantidad("abc")
        vm.crearMovimientoSiEsValido()
        assertEquals("La cantidad debe ser un número entero", vm.estadoFormulario.value.errores.errorCantidad)
        vm.actualizarCantidad("0")
        vm.crearMovimientoSiEsValido()
        assertEquals("La cantidad debe ser mayor a 0", vm.estadoFormulario.value.errores.errorCantidad)
    }

    private fun repoConProducto(dao: FakeProductoDao = FakeProductoDao(listOf(producto.toEntity()))) =
        InventarioRepository(dao, scope).apply { inicializar() }

    @Test(expected = IllegalArgumentException::class)
    fun codigoDuplicadoSeRechaza() {
        repoConProducto().agregar(producto)
    }

    @Test fun inventarioViewModelAgregaActualizaYElimina() {
        val dao = FakeProductoDao(listOf(producto.toEntity()))
        val vm = InventarioViewModel(repoConProducto(dao))
        val nuevo = vm.agregar(producto.copy(codigo = "B2"))
        vm.actualizar(nuevo.copy(nombre = "Otro"))
        assertEquals("Otro", dao.datos.value.first { it.codigo == "B2" }.nombre)
        assertTrue(vm.eliminar(nuevo))
        assertFalse(vm.eliminar(nuevo))
        assertEquals(listOf("A1"), vm.productos.value.map { it.codigo })
    }

    @Test fun formularioRechazaPrecioCeroYCodigoDuplicado() {
        val vm = ProductoViewModel(repoConProducto())
        vm.cargarProducto(producto)
        assertNull(vm.crearProductoSiEsValido())
        assertEquals("Ya existe un producto con ese código", vm.estadoFormulario.value.errores.errorCodigo)
        vm.actualizarPrecio("0")
        assertNull(vm.modificarProductoSiEsValido())
        assertEquals("El precio debe ser mayor a 0", vm.estadoFormulario.value.errores.errorPrecio)
    }

    @Test fun formularioModificaYElimina() {
        val vm = ProductoViewModel(repoConProducto())
        vm.cargarProducto(producto)
        vm.actualizarDescripcion("")
        vm.actualizarDetalle("x")
        vm.actualizarFotoUri(null)
        assertEquals("Sin descripción", vm.modificarProductoSiEsValido()?.descripcion)

        assertNull(vm.eliminarProductoSiEsValido())
        vm.actualizarCodigo("ZZ")
        assertNull(vm.eliminarProductoSiEsValido())
        vm.actualizarCodigo("A1")
        assertEquals("Figura", vm.eliminarProductoSiEsValido()?.nombre)
        assertFalse(vm.eliminar(producto))
        vm.limpiarFormulario()
        assertEquals("", vm.estadoFormulario.value.codigo)
    }
}
