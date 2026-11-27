package com.datacore.kaijuapp.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.datacore.kaijuapp.model.Movimiento
import com.datacore.kaijuapp.model.Producto
import com.datacore.kaijuapp.model.Roles
import com.datacore.kaijuapp.ui.components.ListaMovimiento
import com.datacore.kaijuapp.ui.theme.KaijuDarkPurple
import com.datacore.kaijuapp.ui.theme.KaijuYellow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMovimiento(
    movimientos: List<Movimiento>,
    productos: List<Producto> = emptyList(),
    rolUsuario: String = Roles.ADMINISTRADOR,
    nombreUsuario: String = "",
    onRegistrarMovimiento: (Movimiento, Producto) -> Unit = { _, _ -> },
    onSeleccionar: (Movimiento) -> Unit,
    onVolver: () -> Unit
) {
    var mostrarDialogo by remember { mutableStateOf(false) }

    val tiposPermitidos = if (rolUsuario == Roles.VENDEDOR) {
        listOf("Salida")
    } else {
        listOf("Entrada", "Salida", "Ajuste")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Movimientos", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = KaijuYellow
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = KaijuDarkPurple,
                    titleContentColor = KaijuYellow
                )
            )
        },
        floatingActionButton = {
            if (productos.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { mostrarDialogo = true },
                    containerColor = KaijuYellow,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Registrar movimiento")
                }
            }
        }
    ) { innerPadding ->
        ListaMovimiento(
            movimientos = movimientos.reversed(),
            modifier = Modifier.padding(innerPadding),
            onSeleccionar = onSeleccionar
        )
    }

    if (mostrarDialogo) {
        DialogoNuevoMovimiento(
            productos = productos,
            tiposPermitidos = tiposPermitidos,
            usuarioActual = nombreUsuario.ifBlank { rolUsuario },
            onDismiss = { mostrarDialogo = false },
            onConfirmar = { mov, prodActualizado ->
                onRegistrarMovimiento(mov, prodActualizado)
                mostrarDialogo = false
            }
        )
    }
}

@Composable
private fun DialogoNuevoMovimiento(
    productos: List<Producto>,
    tiposPermitidos: List<String>,
    usuarioActual: String,
    onDismiss: () -> Unit,
    onConfirmar: (Movimiento, Producto) -> Unit
) {
    var codigoProducto by remember { mutableStateOf(productos.firstOrNull()?.codigo ?: "") }
    var tipo by remember { mutableStateOf(tiposPermitidos.first()) }
    var cantidadTexto by remember { mutableStateOf("") }
    var motivo by remember { mutableStateOf("") }
    var errorMensaje by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar movimiento", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tipo de movimiento:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tiposPermitidos.forEach { opcion ->
                        FilterChip(
                            selected = tipo == opcion,
                            onClick = {
                                tipo = opcion
                                errorMensaje = null
                            },
                            label = { Text(opcion) }
                        )
                    }
                }

                OutlinedTextField(
                    value = codigoProducto,
                    onValueChange = { codigoProducto = it; errorMensaje = null },
                    label = { Text("Código del producto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val prodSeleccionado = productos.firstOrNull { it.codigo == codigoProducto.trim() }
                if (prodSeleccionado != null) {
                    Text(
                        "${prodSeleccionado.nombre} · Stock disponible: ${prodSeleccionado.stockActual}",
                        style = MaterialTheme.typography.bodySmall,
                        color = KaijuYellow
                    )
                }

                OutlinedTextField(
                    value = cantidadTexto,
                    onValueChange = { cantidadTexto = it; errorMensaje = null },
                    label = { Text(if (tipo == "Ajuste") "Nuevo stock / cantidad" else "Cantidad") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = motivo,
                    onValueChange = { motivo = it; errorMensaje = null },
                    label = { Text(if (tipo == "Ajuste") "Motivo (obligatorio)" else "Motivo / detalle") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                errorMensaje?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val prod = productos.firstOrNull { it.codigo == codigoProducto.trim() }
                val cant = cantidadTexto.toIntOrNull()

                when {
                    prod == null -> errorMensaje = "No existe un producto con el código ingresado"
                    cant == null || (tipo != "Ajuste" && cant <= 0) || (tipo == "Ajuste" && cant < 0) ->
                        errorMensaje = "Ingresa una cantidad válida"
                    tipo == "Ajuste" && motivo.isBlank() ->
                        errorMensaje = "El motivo es obligatorio para un ajuste"
                    tipo == "Salida" && cant > prod.stockActual ->
                        errorMensaje = "Stock insuficiente (disponible: ${prod.stockActual})"
                    else -> {
                        val nuevoStock = when (tipo) {
                            "Entrada" -> prod.stockActual + cant
                            "Salida" -> prod.stockActual - cant
                            else -> cant // Ajuste establece el stock corregido
                        }
                        val fechaHoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                        val mov = Movimiento(
                            id = System.currentTimeMillis().toString(),
                            codigoProducto = prod.codigo,
                            tipo = tipo,
                            cantidad = cant,
                            motivo = motivo.trim().ifBlank { "Movimiento $tipo" },
                            fecha = fechaHoy,
                            usuario = usuarioActual
                        )
                        onConfirmar(mov, prod.copy(stockActual = nuevoStock))
                    }
                }
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}