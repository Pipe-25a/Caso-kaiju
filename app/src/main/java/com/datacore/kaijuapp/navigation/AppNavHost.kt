package com.datacore.kaijuapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.datacore.kaijuapp.model.ReglasInventario
import com.datacore.kaijuapp.model.Roles
import com.datacore.kaijuapp.naturalresources.notificaciones.NotificacionHelper
import com.datacore.kaijuapp.ui.screen.*
import com.datacore.kaijuapp.viewmodel.InventarioViewModel
import com.datacore.kaijuapp.viewmodel.MovimientoViewModel
import com.datacore.kaijuapp.viewmodel.SesionViewModel
import com.datacore.kaijuapp.viewmodel.UsuariosViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    sesionViewModel: SesionViewModel,
    inventarioViewModel: InventarioViewModel,
    movimientoViewModel: MovimientoViewModel,
    modifier: Modifier = Modifier
) {
    val productos by inventarioViewModel.productos.collectAsState()
    val movimientos by movimientoViewModel.movimientos.collectAsState()
    val usuario by sesionViewModel.usuarioActual.collectAsState()
    val context = LocalContext.current

    val refrescarAlerta = {
        NotificacionHelper.actualizarAlertaStock(context, inventarioViewModel.productos.value)
    }

    // Alertas de stock: Administrador y Encargado.
    val puedeGestionarInventario = usuario?.rol == Roles.ADMINISTRADOR || usuario?.rol == Roles.ENCARGADO
    // Crear, editar y eliminar productos: solo Administrador (matriz de permisos de la guía).
    val puedeEditarProductos = usuario?.rol == Roles.ADMINISTRADOR
    val alertasActivas = productos.count { ReglasInventario.esStockBajo(it.stockActual, it.stockMin) }

    NavHost(
        navController = navController,
        startDestination = Rutas.Login.ruta,
        modifier = modifier
    ) {
        composable(Rutas.Login.ruta) {
            PantallaLogin(
                viewModel = sesionViewModel,
                onLoginExitoso = {
                    navController.navigate(Rutas.Menu.ruta) {
                        popUpTo(Rutas.Login.ruta) { inclusive = true }
                    }
                }
            )
        }
        composable(Rutas.Menu.ruta) {
            PantallaMenu(
                nombreUsuario = usuario?.nombre ?: "",
                rol = usuario?.rol ?: "",
                cantidadAlertas = alertasActivas,
                onCatalogo = { navController.navigate(Rutas.Lista.ruta) },
                onMovimientos = { navController.navigate(Rutas.Movimientos.ruta) },
                onAlertas = if (puedeGestionarInventario) {
                    { navController.navigate(Rutas.Alertas.ruta) }
                } else null,
                onUsuarios = if (usuario?.rol == Roles.ADMINISTRADOR) {
                    { navController.navigate(Rutas.Usuarios.ruta) }
                } else null,
                onCerrarSesion = {
                    sesionViewModel.cerrarSesion()
                    navController.navigate(Rutas.Login.ruta) {
                        popUpTo(Rutas.Menu.ruta) { inclusive = true }
                    }
                }
            )
        }
        composable(Rutas.Alertas.ruta) {
            PantallaAlertasStock(
                productos = productos,
                onSeleccionarProducto = { navController.navigate(Rutas.DetalleProducto.crear(it.codigo)) },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(Rutas.Usuarios.ruta) {
            val usuariosViewModel: UsuariosViewModel = viewModel()
            val sesionExpirada by usuariosViewModel.sesionExpirada.collectAsState()

            LaunchedEffect(sesionExpirada) {
                if (sesionExpirada) {
                    sesionViewModel.cerrarSesion()
                    navController.navigate(Rutas.Login.ruta) {
                        popUpTo(Rutas.Menu.ruta) { inclusive = true }
                    }
                }
            }

            PantallaUsuarios(
                viewModel = usuariosViewModel,
                onVolver = { navController.popBackStack() }
            )
        }
        composable(Rutas.Lista.ruta) {
            PantallaCatalogo(
                productos = productos,
                puedeEditar = puedeEditarProductos,
                onVolver = { navController.popBackStack() },
                onAgregar = { if (puedeEditarProductos) navController.navigate(Rutas.Agregar.ruta) },
                onEditar = { if (puedeEditarProductos) navController.navigate(Rutas.Modificar.crear(it.codigo)) },
                onSeleccionar = { navController.navigate(Rutas.DetalleProducto.crear(it.codigo)) },
                onEliminar = {
                    if (!puedeEditarProductos) return@PantallaCatalogo
                    inventarioViewModel.eliminar(it)
                    NotificacionHelper.notificarAccion(
                        context, "Producto eliminado",
                        "Se eliminó el producto con ID: ${it.codigo}"
                    )
                    refrescarAlerta()
                }
            )
        }
        composable(
            route = Rutas.DetalleProducto.ruta,
            arguments = listOf(navArgument("codigo") { type = NavType.StringType })
        ) { backStackEntry ->
            val codigo = backStackEntry.arguments?.getString("codigo")
            val producto = productos.firstOrNull { it.codigo == codigo }
            if (producto != null) {
                PantallaDetalleProducto(
                    producto = producto,
                    movimientos = movimientos,
                    onVolver = { navController.popBackStack() }
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable(Rutas.Agregar.ruta) {
            if (!puedeEditarProductos) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            PantallaAgregarProducto(
                onGuardar = {
                    val nuevo = inventarioViewModel.agregar(it)
                    NotificacionHelper.notificarAccion(
                        context, "Producto agregado",
                        "Se agregó el producto con ID: ${nuevo.codigo}"
                    )
                    refrescarAlerta()
                },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(
            route = Rutas.Modificar.ruta,
            arguments = listOf(navArgument("codigo") { type = NavType.StringType })
        ) { backStackEntry ->
            val codigo = backStackEntry.arguments?.getString("codigo")
            val producto = productos.firstOrNull { it.codigo == codigo }
            if (producto != null && puedeEditarProductos) {
                PantallaModificarProducto(
                    producto = producto,
                    onGuardar = {
                        inventarioViewModel.actualizar(it)
                        NotificacionHelper.notificarAccion(
                            context, "Producto modificado",
                            "Se modificó el producto con ID: ${it.codigo}"
                        )
                        refrescarAlerta()
                    },
                    onVolver = { navController.popBackStack() }
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable(Rutas.Movimientos.ruta) {
            PantallaMovimiento(
                movimientos = movimientos,
                productos = productos,
                rolUsuario = usuario?.rol ?: Roles.VENDEDOR,
                nombreUsuario = usuario?.nombre ?: "",
                onRegistrarMovimiento = { mov, prodActualizado ->
                    movimientoViewModel.registrarMovimiento(mov, prodActualizado)
                    NotificacionHelper.notificarAccion(
                        context, "Movimiento registrado (${mov.tipo})",
                        "Producto ${mov.codigoProducto}: cantidad ${mov.cantidad}"
                    )
                    refrescarAlerta()
                },
                onSeleccionar = { navController.navigate(Rutas.DetalleMovimiento.crear(it.id)) },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(
            route = Rutas.DetalleMovimiento.ruta,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            val movimiento = movimientoViewModel.buscarPorId(id)
            if (movimiento != null) {
                PantallaDetallesMovimiento(
                    movimiento = movimiento,
                    onVolver = { navController.popBackStack() }
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
    }
}