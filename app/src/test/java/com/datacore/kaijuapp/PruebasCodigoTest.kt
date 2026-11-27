package com.datacore.kaijuapp

import com.datacore.kaijuapp.model.Producto
import com.datacore.kaijuapp.repository.InventarioRepository
import com.datacore.kaijuapp.repository.UsuarioRepository
import com.datacore.kaijuapp.viewmodel.MovimientoViewModel
import com.datacore.kaijuapp.viewmodel.ProductoViewModel
import com.datacore.kaijuapp.viewmodel.SesionViewModel
import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas de código (unitarias) del proyecto KaijuApp.
 * Incluye 8 pruebas unitarias evaluando Repositorios y ViewModels.
 */
class PruebasCodigoTest {

    // --- Pruebas de UsuarioRepository ---

    @Test
    fun test01_usuarioRepository_autenticarExitoso() {
        val usuario = UsuarioRepository.autenticar("Admin", "admin1")
        assertNotNull("El usuario Admin debería ser encontrado", usuario)
        assertEquals("Admin", usuario?.nombre)
        assertEquals("Administrador", usuario?.rol)
    }

    @Test
    fun test02_usuarioRepository_autenticarFallido() {
        val usuario = UsuarioRepository.autenticar("UsuarioInexistente", "claveErronea")
        assertNull("Debería retornar null para credenciales inválidas", usuario)
    }

    // --- Pruebas de SesionViewModel ---

    @Test
    fun test03_sesionViewModel_iniciarSesionCamposVacios_guardaErrores() {
        val viewModel = SesionViewModel()
        viewModel.iniciarSesion { }

        assertNull("El usuario actual debe ser null", viewModel.usuarioActual.value)
        assertNotNull("El error de usuario no debe ser null", viewModel.formulario.value.errores.errorUsuario)
        assertNotNull("El error de clave no debe ser null", viewModel.formulario.value.errores.errorClave)
        assertEquals("Ingresa tu usuario", viewModel.formulario.value.errores.errorUsuario)
        assertEquals("Ingresa tu contraseña", viewModel.formulario.value.errores.errorClave)
    }

    @Test
    fun test04_usuarioRepository_autenticarLocal_validarUsuarioYClaveIncorrecta() {
        val usuarioValido = UsuarioRepository.autenticar("Admin", "admin1")
        assertNotNull("Debería encontrar al usuario Admin con clave correcta", usuarioValido)
        assertEquals("Admin", usuarioValido?.nombre)

        val usuarioClaveIncorrecta = UsuarioRepository.autenticar("Admin", "claveFalsa")
        assertNull("Debería retornar null para clave incorrecta", usuarioClaveIncorrecta)
    }

    // --- Pruebas de ProductoViewModel ---

    @Test
    fun test05_productoViewModel_validarFormularioConDatosInvalidos() {
        val viewModel = ProductoViewModel()
        viewModel.actualizarNombre("")
        viewModel.actualizarPrecio("abc") // precio no numérico
        viewModel.actualizarStockMin("10")
        viewModel.actualizarStockMax("5")  // max < min
        viewModel.actualizarStockActual("20") // actual > max

        val producto = viewModel.crearProductoSiEsValido()

        assertNull("No debe crear producto si el formulario es inválido", producto)
        assertEquals("El nombre es obligatorio", viewModel.estadoFormulario.value.errores.errorNombre)
        assertEquals("El precio debe ser un número", viewModel.estadoFormulario.value.errores.errorPrecio)
        assertEquals("No puede ser menor al stock mínimo", viewModel.estadoFormulario.value.errores.errorStockMax)
    }

    @Test
    fun test06_productoViewModel_crearProductoValidoExitoso() {
        val viewModel = ProductoViewModel()
        viewModel.actualizarNombre("Polera Kaiju")
        viewModel.actualizarCategoria("Ropa")
        viewModel.actualizarTipo("Polera")
        viewModel.actualizarPrecio("19.99")
        viewModel.actualizarStockMin("2")
        viewModel.actualizarStockActual("5")
        viewModel.actualizarStockMax("10")

        val producto = viewModel.crearProductoSiEsValido()

        assertNotNull("El producto creado no debe ser null", producto)
        assertEquals("Polera Kaiju", producto?.nombre)
        assertEquals(19.99, producto?.precio ?: 0.0, 0.001)
    }

    // --- Pruebas de MovimientoViewModel ---

    @Test
    fun test07_movimientoViewModel_crearMovimientoValido() {
        val viewModel = MovimientoViewModel()
        viewModel.actualizarCodigoProducto("1")
        viewModel.actualizarTipo("Entrada")
        viewModel.actualizarCantidad("5")
        viewModel.actualizarMotivo("Reabastecimiento")
        viewModel.actualizarFecha("20/10/2026")
        viewModel.actualizarUsuario("Admin")

        val movimiento = viewModel.crearMovimientoSiEsValido()

        assertNotNull("El movimiento creado no debe ser null", movimiento)
        assertEquals("1", movimiento?.codigoProducto)
        assertEquals(5, movimiento?.cantidad)
        assertEquals("Entrada", movimiento?.tipo)
    }

    // --- Pruebas de InventarioRepository ---

    @Test
    fun test08_inventarioRepository_agregarYBuscarProducto() {
        val nuevoProd = Producto(
            codigo = "",
            nombre = "Prueba Unit Test",
            descripcion = "Desc",
            categoria = "Testing",
            precio = 100.0,
            stockMin = 1,
            stockActual = 5,
            stockMax = 10,
            tipo = "Test",
            detalle = ""
        )

        val guardado = InventarioRepository.agregar(nuevoProd)

        assertNotNull("El código asignado no debe estar vacío", guardado.codigo)
        val encontrado = InventarioRepository.buscarPorCodigo(guardado.codigo)
        assertNotNull("El producto guardado debe ser encontrado", encontrado)
        assertEquals("Prueba Unit Test", encontrado?.nombre)
    }
}
