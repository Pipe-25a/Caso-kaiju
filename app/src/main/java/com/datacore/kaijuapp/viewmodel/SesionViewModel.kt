package com.datacore.kaijuapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datacore.kaijuapp.data.remote.KaijuApiClient
import com.datacore.kaijuapp.model.ErroresLogin
import com.datacore.kaijuapp.model.FormularioLoginEstado
import com.datacore.kaijuapp.model.Resultado
import com.datacore.kaijuapp.model.Usuario
import com.datacore.kaijuapp.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SesionViewModel(
    private val repositorio: UsuarioRepository = UsuarioRepository(KaijuApiClient.api)
) : ViewModel() {
    private val _formulario = MutableStateFlow(FormularioLoginEstado())
    val formulario: StateFlow<FormularioLoginEstado> = _formulario.asStateFlow()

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

    // El login ahora consulta al backend, así que es asíncrono:
    // el resultado (true = entró) llega por onResultado.
    fun iniciarSesion(onResultado: (Boolean) -> Unit = {}) {
        val estado = _formulario.value
        if (estado.cargando) return

        val errorUsuario = if (estado.usuario.isBlank()) "Ingresa tu usuario" else null
        val errorClave = if (estado.clave.isBlank()) "Ingresa tu contraseña" else null
        if (errorUsuario != null || errorClave != null) {
            _formulario.update {
                it.copy(errores = ErroresLogin(errorUsuario = errorUsuario, errorClave = errorClave))
            }
            onResultado(false)
            return
        }

        _formulario.update { it.copy(cargando = true, errores = ErroresLogin()) }
        viewModelScope.launch {
            when (val resultado = repositorio.iniciarSesion(estado.usuario, estado.clave)) {
                is Resultado.Exito -> {
                    _usuarioActual.value = resultado.valor
                    _formulario.value = FormularioLoginEstado()  // limpia los campos
                    onResultado(true)
                }
                is Resultado.Error -> {
                    _formulario.update {
                        it.copy(cargando = false, errores = ErroresLogin(errorGeneral = resultado.mensaje))
                    }
                    onResultado(false)
                }
            }
        }
    }

    fun cerrarSesion() {
        repositorio.cerrarSesion()
        _usuarioActual.value = null
        _formulario.value = FormularioLoginEstado()
    }
}