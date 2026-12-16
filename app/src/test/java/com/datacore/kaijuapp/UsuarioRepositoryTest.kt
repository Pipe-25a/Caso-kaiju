package com.datacore.kaijuapp

import com.datacore.kaijuapp.data.remote.TokenStore
import com.datacore.kaijuapp.model.Resultado
import com.datacore.kaijuapp.model.Roles
import com.datacore.kaijuapp.model.Usuario
import com.datacore.kaijuapp.repository.SesionExpiradaException
import com.datacore.kaijuapp.repository.UsuarioRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class UsuarioRepositoryTest {
    private val api = FakeKaijuApi()
    private val repo = UsuarioRepository(api)

    @Before fun limpiar() { TokenStore.token = null }

    private fun <T> mensaje(r: Resultado<T>) = (r as Resultado.Error).mensaje

    @Test fun loginCorrectoGuardaTokenYRol() = runTest {
        val r = repo.iniciarSesion(" admin@kaiju.cl ", "clave1234") as Resultado.Exito<Usuario>
        assertEquals(Roles.ADMINISTRADOR, r.valor.rol)
        assertEquals("admin@kaiju.cl", r.valor.email)
        assertEquals("token-prueba", TokenStore.token)
    }

    @Test fun login401() = runTest {
        api.codigoLogin = 401
        assertEquals("Usuario o contraseña incorrectos", mensaje(repo.iniciarSesion("a@a.cl", "x")))
        assertNull(TokenStore.token)
    }

    @Test fun loginSinRed() = runTest {
        api.sinRed = true
        assertEquals("No se pudo conectar con el servidor", mensaje(repo.iniciarSesion("a@a.cl", "x")))
    }

    @Test fun loginConRolClienteNoTieneAcceso() = runTest {
        api.rolLogin = "CLIENTE"
        assertEquals("Tu perfil no tiene acceso a Kaiju", mensaje(repo.iniciarSesion("a@a.cl", "x")))
        assertNull(TokenStore.token)
    }

    @Test fun cerrarSesionBorraElToken() {
        TokenStore.token = "abc"
        repo.cerrarSesion()
        assertNull(TokenStore.token)
    }

    @Test fun listarTraduceElRol() = runTest {
        val r = repo.listarUsuarios() as Resultado.Exito
        assertEquals(Roles.VENDEDOR, r.valor.single().rol)
    }

    @Test fun listarSinPermiso() = runTest {
        api.codigoRoles = 403
        assertEquals("No tienes permiso para esta acción", mensaje(repo.listarUsuarios()))
    }

    @Test(expected = SesionExpiradaException::class)
    fun listarConSesionVencida() = runTest {
        api.codigoListar = 401
        repo.listarUsuarios()
    }

    @Test fun crearEnviaElRolDelBackend() = runTest {
        assertTrue(repo.crearUsuario("Eva", "eva@kaiju.cl", "clave1234", Roles.ENCARGADO) is Resultado.Exito)
        assertEquals("r-enc", api.ultimoEnviado?.roleId)
    }

    @Test fun crearConRolInexistente() = runTest {
        assertTrue(mensaje(repo.crearUsuario("Eva", "eva@kaiju.cl", "clave1234", "Otro")).contains("no existe"))
    }

    @Test fun actualizarSinClaveNoLaEnvia() = runTest {
        repo.actualizarUsuario("2", "Ana", "ana@kaiju.cl", "", Roles.VENDEDOR)
        assertNull(api.ultimoEnviado?.password)
    }

    @Test fun erroresDelServidorTienenMensaje() = runTest {
        val esperados = mapOf(
            400 to "Datos inválidos", 404 to "No se encontró", 409 to "ya existe", 500 to "código 500"
        )
        esperados.forEach { (codigo, texto) ->
            api.codigoGuardar = codigo
            val r = repo.crearUsuario("Eva", "eva@kaiju.cl", "clave1234", Roles.VENDEDOR)
            assertTrue(mensaje(r).contains(texto))
        }
    }

    @Test fun eliminarCorrectoYConErrores() = runTest {
        assertTrue(repo.eliminarUsuario("2") is Resultado.Exito)
        assertEquals("2", api.idEliminado)
        api.codigoEliminar = 400
        assertEquals("No puedes eliminar tu propia cuenta", mensaje(repo.eliminarUsuario("1")))
        api.codigoEliminar = 403
        assertEquals("No tienes permiso para esta acción", mensaje(repo.eliminarUsuario("1")))
    }
}
