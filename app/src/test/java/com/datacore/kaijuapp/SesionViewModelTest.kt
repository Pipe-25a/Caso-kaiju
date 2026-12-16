package com.datacore.kaijuapp

import com.datacore.kaijuapp.model.Roles
import com.datacore.kaijuapp.repository.UsuarioRepository
import com.datacore.kaijuapp.viewmodel.SesionViewModel
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SesionViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val api = FakeKaijuApi()
    private val vm = SesionViewModel(UsuarioRepository(api))

    private fun entrar(): Boolean? {
        var resultado: Boolean? = null
        vm.actualizarUsuario("admin@kaiju.cl")
        vm.actualizarClave("clave1234")
        vm.iniciarSesion { resultado = it }
        return resultado
    }

    @Test fun loginCorrecto() {
        assertEquals(true, entrar())
        assertEquals(Roles.ADMINISTRADOR, vm.usuarioActual.value?.rol)
        assertEquals("", vm.formulario.value.clave)
    }

    @Test fun login401() {
        api.codigoLogin = 401
        assertEquals(false, entrar())
        assertNull(vm.usuarioActual.value)
        assertEquals("Usuario o contraseña incorrectos", vm.formulario.value.errores.errorGeneral)
        assertFalse(vm.formulario.value.cargando)
    }

    @Test fun loginSinRed() {
        api.sinRed = true
        assertEquals(false, entrar())
        assertEquals("No se pudo conectar con el servidor", vm.formulario.value.errores.errorGeneral)
    }

    @Test fun cerrarSesionQuitaElUsuario() {
        entrar()
        vm.cerrarSesion()
        assertNull(vm.usuarioActual.value)
    }
}
