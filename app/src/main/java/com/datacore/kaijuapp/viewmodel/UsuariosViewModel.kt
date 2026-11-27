package com.datacore.kaijuapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datacore.kaijuapp.data.remote.KaijuApiClient
import com.datacore.kaijuapp.model.ErroresUsuarioForm
import com.datacore.kaijuapp.model.Resultado
import com.datacore.kaijuapp.model.Roles
import com.datacore.kaijuapp.model.Usuario
import com.datacore.kaijuapp.model.ValidadorUsuario
import com.datacore.kaijuapp.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsuariosEstado(
    val usuarios: List<Usuario> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null,          // aviso de éxito ("Usuario creado")
    val error: String? = null,            // error que viene del backend o de la red
    val errores: ErroresUsuarioForm = ErroresUsuarioForm()  // errores de cada campo del formulario
)

// Gestión de usuarios (solo Administrador): crear, listar, editar y eliminar contra el backend
class UsuariosViewModel(
    private val repositorio: UsuarioRepository = UsuarioRepository(KaijuApiClient.api)
) : ViewModel() {

    private val _estado = MutableStateFlow(UsuariosEstado())
    val estado: StateFlow<UsuariosEstado> = _estado.asStateFlow()

    fun cargar() {
        viewModelScope.launch { recargarLista() }
    }

    // id == null => crear; id != null => editar
    fun guardar(
        id: String?, nombre: String, email: String, clave: String, rol: String,
        onListo: () -> Unit = {}
    ) {
        val errores = ValidadorUsuario.validar(nombre, email, clave, esNuevo = id == null)
        if (errores.hayErrores) {
            _estado.update { it.copy(errores = errores, error = null) }
            return
        }

        // Regla: solo puede existir un Administrador en el sistema
        val yaExisteOtroAdmin = _estado.value.usuarios.any {
            it.rol == Roles.ADMINISTRADOR && it.id != id
        }
        if (rol == Roles.ADMINISTRADOR && yaExisteOtroAdmin) {
            _estado.update { it.copy(error = "Ya existe un Administrador registrado en el sistema") }
            return
        }

        _estado.update { it.copy(cargando = true, errores = ErroresUsuarioForm(), error = null, mensaje = null) }
        viewModelScope.launch {
            val resultado = if (id == null) repositorio.crearUsuario(nombre, email, clave, rol)
            else repositorio.actualizarUsuario(id, nombre, email, clave, rol)
            when (resultado) {
                is Resultado.Exito -> {
                    _estado.update { it.copy(mensaje = if (id == null) "Usuario creado" else "Usuario actualizado") }
                    recargarLista()
                    onListo()
                }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    fun eliminar(usuario: Usuario) {
        _estado.update { it.copy(cargando = true, error = null, mensaje = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.eliminarUsuario(usuario.id)) {
                is Resultado.Exito -> {
                    _estado.update { it.copy(mensaje = "Usuario eliminado") }
                    recargarLista()
                }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    fun limpiarErrores() = _estado.update { it.copy(errores = ErroresUsuarioForm(), error = null) }

    private suspend fun recargarLista() {
        _estado.update { it.copy(cargando = true) }
        when (val resultado = repositorio.listarUsuarios()) {
            is Resultado.Exito -> _estado.update { it.copy(usuarios = resultado.valor, cargando = false) }
            is Resultado.Error -> _estado.update { it.copy(cargando = false, error = resultado.mensaje) }
        }
    }
}