package com.datacore.kaijuapp

import com.datacore.kaijuapp.model.Producto
import com.datacore.kaijuapp.model.Roles
import com.datacore.kaijuapp.model.ValidadorUsuario
import com.datacore.kaijuapp.repository.InventarioRepository
import com.datacore.kaijuapp.repository.MovimientoRepository
import com.datacore.kaijuapp.viewmodel.MovimientoViewModel
import com.datacore.kaijuapp.viewmodel.ProductoViewModel
import com.datacore.kaijuapp.viewmodel.SesionViewModel
import io.mockk.mockk
import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas de código (unitarias) del proyecto KaijuApp.
 * Evalúa Modelos, Validadores, Repositorios y ViewModels.
 */
class PruebasCodigoTest {

    // --- Pruebas de ValidadorUsuario y Mapeo de Roles ---

    @Test
    fun test01_validadorUsuario_camposVaciosOClaveCorta_detectaErrores() {
        val errores = ValidadorUsuario.validar(
            nombre = "",
            email = "correo-invalido",
            clave = "1234567", // menos de 8 caracteres
            esNuevo = true
        )

        assertTrue("Debería detectar errores en el formulario de usuario", errores.hayErrores)
        assertEquals("Ingresa el nombre de usuario", errores.nombre)
        assertEquals("El correo no es válido", errores.email)
        assertEquals("La contraseña debe tener entre 8 y 72 caracteres", errores.clave)
    }

    @Test
    fun test02_validadorUsuario_datosValidos_sinErrores() {
        val errores = ValidadorUsuario.validar(
            nombre = "AdminKaiju",
            email = "admin@kaiju.cl",
            clave = "password123",
            esNuevo = true
        )

        assertFalse("No debería haber errores con datos válidos", errores.hayErrores)
        assertNull(errores.nombre)
        assertNull(errores.email)
        assertNull(errores.clave)
    }

    @Test
    fun test03_roles_mapeoCorrectoEntreAppYBackend() {
        // Backend -> App
        assertEquals("Administrador", Roles.aApp("ADMIN"))
        assertEquals("Encargado", Roles.aApp("VETERINARIO"))
        assertEquals("Vendedor", Roles.aApp("CLIENTE"))

        // App -> Backend
        assertEquals("ADMIN", Roles.aBackend("Administrador"))
        assertEquals("VETERINARIO", Roles.aBackend("Encargado"))
        assertEquals("CLIENTE", Roles.aBackend("Vendedor"))
    }

    // --- Pruebas de SesionViewModel ---

    @Test
    fun test04_sesionViewModel_iniciarSesionCamposVacios_seteaErrores() {
        val viewModel = SesionViewModel()
        var exito = false
        viewModel.iniciarSesion { resultado -> exito = resultado }

        assertFalse("El inicio de sesión sin datos debe retornar false", exito)
        assertNull("El usuario actual debe ser null", viewModel.usuarioActual.value)
        assertEquals("Ingresa tu correo", viewModel.formulario.value.errores.errorUsuario)
        assertEquals("Ingresa tu contraseña", viewModel.formulario.value.errores.errorClave)
    }

    // --- Pruebas de ProductoViewModel ---

    @Test
    fun test05_productoViewModel_validarFormularioConDatosInvalidos() {
        val inventarioRepo = InventarioRepository(mockk(relaxed = true))
        val viewModel = ProductoViewModel(inventarioRepo)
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
        val inventarioRepo = InventarioRepository(mockk(relaxed = true))
        val viewModel = ProductoViewModel(inventarioRepo)
        viewModel.actualizarNombre("Polera Godzilla")
        viewModel.actualizarCategoria("Ropa")
        viewModel.actualizarTipo("Polera")
        viewModel.actualizarPrecio("19.99")
        viewModel.actualizarStockMin("2")
        viewModel.actualizarStockActual("5")
        viewModel.actualizarStockMax("10")

        val producto = viewModel.crearProductoSiEsValido()

        assertNotNull("El producto creado no debe ser null", producto)
        assertEquals("Polera Godzilla", producto?.nombre)
        assertEquals(19.99, producto?.precio ?: 0.0, 0.001)
    }

    // --- Pruebas de MovimientoViewModel ---

    @Test
    fun test07_movimientoViewModel_crearMovimientoValido() {
        val repo = MovimientoRepository(mockk(relaxed = true))
        val viewModel = MovimientoViewModel(repo)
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
        val repo = InventarioRepository(mockk(relaxed = true))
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

        val guardado = repo.agregar(nuevoProd)

        assertNotNull("El código asignado no debe estar vacío", guardado.codigo)
        val encontrado = repo.buscarPorCodigo(guardado.codigo)
        assertNotNull("El producto guardado debe ser encontrado", encontrado)
        assertEquals("Prueba Unit Test", encontrado?.nombre)
    }
}
