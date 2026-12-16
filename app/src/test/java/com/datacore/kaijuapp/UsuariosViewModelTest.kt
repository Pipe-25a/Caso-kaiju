package com.datacore.kaijuapp

import com.datacore.kaijuapp.data.remote.UsuarioDto
import com.datacore.kaijuapp.model.Roles
import com.datacore.kaijuapp.repository.UsuarioRepository
import com.datacore.kaijuapp.viewmodel.UsuariosViewModel
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class UsuariosViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val api = FakeKaijuApi()
    private val vm = UsuariosViewModel(UsuarioRepository(api))

    private fun guardar(id: String? = null, rol: String = Roles.VENDEDOR, listo: () -> Unit = {}) =
        vm.guardar(id, "Eva", "eva@kaiju.cl", "clave1234", rol, listo)

    @Test fun cargarLista() {
        vm.cargar()
        assertEquals(1, vm.estado.value.usuarios.size)
        assertFalse(vm.estado.value.cargando)
    }

    @Test fun cargarSinRed() {
        api.sinRed = true
        vm.cargar()
        assertEquals("No se pudo conectar con el servidor", vm.estado.value.error)
    }

    @Test fun cargarConSesionVencida() {
        api.codigoListar = 401
        vm.cargar()
        assertTrue(vm.sesionExpirada.value)
    }

    @Test fun formularioInvalidoNoLlamaAlBackend() {
        vm.guardar(null, "", "malo", "1", Roles.VENDEDOR)
        assertTrue(vm.estado.value.errores.hayErrores)
        assertNull(api.ultimoEnviado)
        vm.limpiarErrores()
        assertFalse(vm.estado.value.errores.hayErrores)
    }

    @Test fun noPermiteUnSegundoAdministrador() {
        api.usuarios = listOf(UsuarioDto("1", "Jefe", null, "j@kaiju.cl", true, "r-adm"))
        vm.cargar()
        guardar(rol = Roles.ADMINISTRADOR)
        assertEquals("Ya existe un Administrador registrado en el sistema", vm.estado.value.error)
    }

    @Test fun crearYActualizar() {
        var veces = 0
        guardar { veces++ }
        assertEquals("Usuario creado", vm.estado.value.mensaje)
        guardar(id = "2") { veces++ }
        assertEquals("Usuario actualizado", vm.estado.value.mensaje)
        assertEquals(2, veces)
    }

    @Test fun guardarConErrorYSesionVencida() {
        api.codigoGuardar = 409
        guardar()
        assertEquals("El usuario o el correo ya existe", vm.estado.value.error)
        api.codigoGuardar = 401
        guardar()
        assertTrue(vm.sesionExpirada.value)
    }

    @Test fun eliminarCorrectoYConError() {
        vm.cargar()
        val usuario = vm.estado.value.usuarios.single()
        vm.eliminar(usuario)
        assertEquals("Usuario eliminado", vm.estado.value.mensaje)
        api.codigoEliminar = 403
        vm.eliminar(usuario)
        assertEquals("No tienes permiso para esta acción", vm.estado.value.error)
    }
}
