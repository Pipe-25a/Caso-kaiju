package com.datacore.kaijuapp

import com.datacore.kaijuapp.data.local.MovimientoDao
import com.datacore.kaijuapp.data.local.MovimientoEntity
import com.datacore.kaijuapp.data.local.ProductoDao
import com.datacore.kaijuapp.data.local.ProductoEntity
import com.datacore.kaijuapp.data.remote.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import retrofit2.Response
import java.io.IOException

// Reemplaza Dispatchers.Main para que viewModelScope funcione en las pruebas
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(UnconfinedTestDispatcher())
    override fun finished(description: Description) = Dispatchers.resetMain()
}

fun <T> error(codigo: Int): Response<T> = Response.error(codigo, "".toResponseBody(null))

// Backend simulado: cada prueba cambia solo la respuesta que le interesa
class FakeKaijuApi : KaijuApi {
    var sinRed = false
    var rolLogin: String? = "ADMIN"
    var codigoLogin = 200
    var codigoListar = 200
    var codigoRoles = 200
    var codigoGuardar = 200
    var codigoEliminar = 204
    var usuarios = listOf(UsuarioDto("2", "Ana", null, "ana@kaiju.cl", true, "r-ven"))
    var ultimoEnviado: UsuarioDto? = null
    var idEliminado: String? = null

    private fun red() {
        if (sinRed) throw IOException("sin red")
    }

    override suspend fun login(body: LoginRequest): Response<AuthResponse> {
        red()
        return if (codigoLogin == 200) {
            Response.success(AuthResponse("token-prueba", userId = "1", username = "Admin", email = body.identifier, role = rolLogin))
        } else error(codigoLogin)
    }

    override suspend fun listarUsuarios(): Response<List<UsuarioDto>> {
        red()
        return if (codigoListar == 200) Response.success(usuarios) else error(codigoListar)
    }

    override suspend fun crearUsuario(usuario: UsuarioDto): Response<UsuarioDto> {
        red()
        ultimoEnviado = usuario
        return if (codigoGuardar == 200) Response.success(usuario.copy(idUser = "9")) else error(codigoGuardar)
    }

    override suspend fun actualizarUsuario(id: String, usuario: UsuarioDto): Response<UsuarioDto> {
        red()
        ultimoEnviado = usuario
        return if (codigoGuardar == 200) Response.success(usuario) else error(codigoGuardar)
    }

    override suspend fun eliminarUsuario(id: String): Response<Unit> {
        red()
        idEliminado = id
        return if (codigoEliminar == 204) Response.success(Unit) else error(codigoEliminar)
    }

    override suspend fun listarRoles(): Response<List<RolDto>> {
        red()
        return if (codigoRoles == 200) {
            Response.success(listOf(RolDto("r-adm", "ADMIN"), RolDto("r-enc", "ENCARGADO"), RolDto("r-ven", "VENDEDOR")))
        } else error(codigoRoles)
    }
}

class FakeProductoDao(inicial: List<ProductoEntity> = emptyList()) : ProductoDao {
    val datos = MutableStateFlow(inicial)
    override fun listarTodos(): Flow<List<ProductoEntity>> = datos
    override suspend fun buscarPorCodigo(codigo: String) = datos.value.find { it.codigo == codigo }
    override suspend fun insertar(producto: ProductoEntity) {
        datos.value = datos.value.filterNot { it.codigo == producto.codigo } + producto
    }
    override suspend fun actualizar(producto: ProductoEntity) = insertar(producto)
    override suspend fun eliminarPorCodigo(codigo: String) {
        datos.value = datos.value.filterNot { it.codigo == codigo }
    }
    override suspend fun obtenerMayorCodigoNumerico() = datos.value.mapNotNull { it.codigo.toIntOrNull() }.maxOrNull()
}

class FakeMovimientoDao(inicial: List<MovimientoEntity> = emptyList()) : MovimientoDao {
    val datos = MutableStateFlow(inicial)
    val stock = mutableMapOf<String, Int>()
    override fun listarTodos(): Flow<List<MovimientoEntity>> = datos
    override suspend fun buscarPorId(id: String) = datos.value.find { it.id == id }
    override suspend fun insertar(movimiento: MovimientoEntity) {
        datos.value = datos.value + movimiento
    }
    override suspend fun actualizarStock(codigo: String, nuevoStock: Int) {
        stock[codigo] = nuevoStock
    }
}
