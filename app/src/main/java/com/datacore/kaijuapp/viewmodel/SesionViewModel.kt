package com.datacore.kaijuapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datacore.kaijuapp.model.ErroresLogin
import com.datacore.kaijuapp.model.FormularioLoginEstado
import com.datacore.kaijuapp.model.Usuario
import com.datacore.kaijuapp.repository.UsuarioRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SesionViewModel : ViewModel() {
    private val _formulario = MutableStateFlow(FormularioLoginEstado())
    val formulario: StateFlow<FormularioLoginEstado> = _formulario.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    // null = nadie ha iniciado sesión
    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    // Al escribir, se limpian los errores para que no queden en rojo
    fun actualizarUsuario(valor: String) = _formulario.update {
        it.copy(usuario = valor, errores = ErroresLogin())
    }

    fun actualizarClave(valor: String) = _formulario.update {
        it.copy(clave = valor, errores = ErroresLogin())
    }

    fun iniciarSesion(onExito: () -> Unit) {
        val estado = _formulario.value
        val errorUsuario = if (estado.usuario.isBlank()) "Ingresa tu usuario" else null
        val errorClave = if (estado.clave.isBlank()) "Ingresa tu contraseña" else null

        if (errorUsuario != null || errorClave != null) {
            _formulario.update {
                it.copy(errores = ErroresLogin(errorUsuario = errorUsuario, errorClave = errorClave))
            }
            return
        }

        viewModelScope.launch {
            _cargando.value = true
            try {
                val usuario = UsuarioRepository.autenticarRemoto(estado.usuario, estado.clave)
                if (usuario == null) {
                    _formulario.update {
                        it.copy(errores = ErroresLogin(errorGeneral = "Usuario o contraseña incorrectos"))
                    }
                } else {
                    _usuarioActual.value = usuario
                    _formulario.value = FormularioLoginEstado()  // limpia los campos
                    onExito()
                }
            } catch (e: IOException) {
                _formulario.update {
                    it.copy(errores = ErroresLogin(errorGeneral = "No se pudo conectar con el servidor"))
                }
            } finally {
                _cargando.value = false
            }
        }
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
        _formulario.value = FormularioLoginEstado()
    }
}
