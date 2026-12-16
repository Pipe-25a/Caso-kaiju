package com.datacore.kaijuapp.repository

import com.datacore.kaijuapp.data.remote.KaijuApi
import com.datacore.kaijuapp.data.remote.LoginRequest
import com.datacore.kaijuapp.data.remote.TokenStore
import com.datacore.kaijuapp.data.remote.UsuarioDto
import com.datacore.kaijuapp.model.Resultado
import com.datacore.kaijuapp.model.Roles
import com.datacore.kaijuapp.model.Usuario
import com.google.gson.JsonParseException
import retrofit2.Response
import java.io.IOException

// Error con un mensaje listo para mostrar en pantalla
class ApiException(mensaje: String) : Exception(mensaje)
class SesionExpiradaException : Exception("La sesión no es válida, vuelve a iniciar sesión")

// Habla con el backend de usuarios (Retrofit). Ya no hay usuarios escritos a mano en el código.
class UsuarioRepository(private val api: KaijuApi) {

    // Los usuarios traen solo el id del rol; aquí se guarda la equivalencia id <-> nombre
    private var idPorNombreRol: Map<String, String> = emptyMap()
    private var nombrePorIdRol: Map<String, String> = emptyMap()

    suspend fun iniciarSesion(identificador: String, clave: String): Resultado<Usuario> = llamar {
        val respuesta = exigir(api.login(LoginRequest(identificador.trim(), clave)), mensaje401 = "Usuario o contraseña incorrectos")
        val rol = Roles.aApp(respuesta.role)
        if (rol !in Roles.asignables) throw ApiException("Tu perfil no tiene acceso a Kaiju")
        TokenStore.token = respuesta.accessToken
        Usuario(id = respuesta.userId, nombre = respuesta.username, rol = rol, email = respuesta.email.orEmpty())
    }

    fun cerrarSesion() {
        TokenStore.token = null
    }

    suspend fun listarUsuarios(): Resultado<List<Usuario>> = llamar {
        cargarRoles()
        exigir(api.listarUsuarios()).map { it.aUsuario() }
    }

    suspend fun crearUsuario(nombre: String, email: String, clave: String, rolApp: String): Resultado<Usuario> = llamar {
        val dto = UsuarioDto(
            username = nombre.trim(),
            password = clave,
            email = email.trim(),
            roleId = idDelRol(rolApp)
        )
        exigir(api.crearUsuario(dto)).aUsuario()
    }

    // claveNueva vacía = no se cambia la contraseña
    suspend fun actualizarUsuario(id: String, nombre: String, email: String, claveNueva: String, rolApp: String): Resultado<Usuario> = llamar {
        val dto = UsuarioDto(
            idUser = id,
            username = nombre.trim(),
            password = claveNueva.ifBlank { null },
            email = email.trim(),
            active = true,
            roleId = idDelRol(rolApp)
        )
        exigir(api.actualizarUsuario(id, dto)).aUsuario()
    }

    suspend fun eliminarUsuario(id: String): Resultado<Unit> = llamar {
        val respuesta = api.eliminarUsuario(id)
        if (respuesta.code() == 400) throw ApiException("No puedes eliminar tu propia cuenta")
        if (!respuesta.isSuccessful) throw ApiException(mensajeDeCodigo(respuesta.code()))
    }

    // ---------- privadas ----------

    private suspend fun cargarRoles() {
        if (idPorNombreRol.isNotEmpty()) return
        val roles = exigir(api.listarRoles())
        idPorNombreRol = roles.associate { it.name.trim().uppercase().removePrefix("ROLE_") to it.idRole }
        nombrePorIdRol = roles.associate { it.idRole to it.name.trim().uppercase().removePrefix("ROLE_") }
    }

    private suspend fun idDelRol(rolApp: String): String {
        cargarRoles()
        val clave = Roles.aBackend(rolApp).trim().uppercase()
        return idPorNombreRol[clave]
            ?: throw ApiException("Perfil '$clave' no existe. En servidor hay: ${idPorNombreRol.keys.joinToString()}")
    }

    private fun UsuarioDto.aUsuario() = Usuario(
        id = idUser.orEmpty(),
        nombre = username,
        rol = Roles.aApp(nombrePorIdRol[roleId]),
        email = email,
        activo = active ?: true
    )

    private fun <T> exigir(respuesta: Response<T>, mensaje401: String? = null): T {
        val cuerpo = respuesta.body()
        if (!respuesta.isSuccessful || cuerpo == null) {
            if (respuesta.code() == 401 && mensaje401 == null) {
                throw SesionExpiradaException()
            }
            throw ApiException(
                if (respuesta.code() == 401 && mensaje401 != null) mensaje401
                else mensajeDeCodigo(respuesta.code())
            )
        }
        return cuerpo
    }

    private fun mensajeDeCodigo(codigo: Int): String = when (codigo) {
        400 -> "Datos inválidos: revisa el correo y la contraseña (8 a 72 caracteres)"
        401 -> "La sesión no es válida, vuelve a iniciar sesión"
        403 -> "No tienes permiso para esta acción"
        404 -> "No se encontró el registro"
        409 -> "El usuario o el correo ya existe"
        else -> "Error del servidor (código $codigo)"
    }

    private suspend fun <T> llamar(bloque: suspend () -> T): Resultado<T> =
        try {
            Resultado.Exito(bloque())
        } catch (e: SesionExpiradaException) {
            throw e
        } catch (e: ApiException) {
            Resultado.Error(e.message ?: "Error desconocido")
        } catch (e: IOException) {
            Resultado.Error("No se pudo conectar con el servidor")
        } catch (e: JsonParseException) {
            Resultado.Error("La respuesta del servidor no es válida")
        }
}