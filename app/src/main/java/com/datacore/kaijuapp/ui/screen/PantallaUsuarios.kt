package com.datacore.kaijuapp.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.datacore.kaijuapp.model.ErroresUsuarioForm
import com.datacore.kaijuapp.model.Roles
import com.datacore.kaijuapp.model.Usuario
import com.datacore.kaijuapp.ui.theme.KaijuDarkPurple
import com.datacore.kaijuapp.ui.theme.KaijuGrayText
import com.datacore.kaijuapp.ui.theme.KaijuOnDark
import com.datacore.kaijuapp.ui.theme.KaijuPurple
import com.datacore.kaijuapp.ui.theme.KaijuYellow
import com.datacore.kaijuapp.viewmodel.UsuariosViewModel

// Vista de Gestión de Usuarios exclusiva para Administradores con CRUD completo.
// Muestra todos los atributos del usuario (ID, Nombre, Correo, Perfil, Estado) OMITIENDO la contraseña.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaUsuarios(
    viewModel: UsuariosViewModel,
    onVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    var mostrarFormulario by remember { mutableStateOf(false) }
    var usuarioEnEdicion by remember { mutableStateOf<Usuario?>(null) }
    var usuarioAEliminar by remember { mutableStateOf<Usuario?>(null) }
    val existeAdmin = estado.usuarios.any { it.rol == Roles.ADMINISTRADOR }

    // Carga la lista de usuarios en tiempo real desde el backend
    LaunchedEffect(Unit) { viewModel.cargar() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Usuarios (Admin)", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = KaijuYellow)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = KaijuDarkPurple,
                    titleContentColor = KaijuYellow
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.limpiarErrores()
                    usuarioEnEdicion = null
                    mostrarFormulario = true
                },
                containerColor = KaijuYellow
            ) { Icon(Icons.Default.Add, contentDescription = "Agregar usuario") }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (estado.cargando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = KaijuYellow)
            if (!mostrarFormulario) {
                estado.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
            }
            estado.mensaje?.let {
                Text(it, color = KaijuYellow, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(estado.usuarios, key = { it.id }) { usuario ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = KaijuPurple)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = usuario.nombre,
                                    color = KaijuOnDark,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Correo: ${usuario.email.ifBlank { "Sin correo" }}",
                                    color = KaijuOnDark,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Perfil: ${usuario.rol}",
                                    color = KaijuYellow,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "ID: ${usuario.id} · Estado: ${if (usuario.activo) "Activo" else "Inactivo"}",
                                    color = KaijuGrayText,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                // NOTA: Por seguridad, la contraseña NUNCA se muestra aquí
                            }
                            IconButton(onClick = {
                                viewModel.limpiarErrores()
                                usuarioEnEdicion = usuario
                                mostrarFormulario = true
                            }) { Icon(Icons.Default.Edit, contentDescription = "Editar ${usuario.nombre}", tint = KaijuYellow) }
                            IconButton(onClick = { usuarioAEliminar = usuario }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar ${usuario.nombre}", tint = KaijuYellow)
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarFormulario) {
        FormularioUsuarioDialogo(
            usuario = usuarioEnEdicion,
            existeAdmin = existeAdmin,
            errores = estado.errores,
            errorGeneral = estado.error,
            onGuardar = { nombre, email, clave, rol ->
                viewModel.guardar(usuarioEnEdicion?.id, nombre, email, clave, rol) {
                    mostrarFormulario = false
                }
            },
            onCerrar = { mostrarFormulario = false }
        )
    }

    usuarioAEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { usuarioAEliminar = null },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Seguro que quieres eliminar a ${usuario.nombre} (${usuario.email})?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(usuario)
                    usuarioAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { usuarioAEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun FormularioUsuarioDialogo(
    usuario: Usuario?,
    existeAdmin: Boolean,
    errores: ErroresUsuarioForm,
    errorGeneral: String?,
    onGuardar: (nombre: String, email: String, clave: String, rol: String) -> Unit,
    onCerrar: () -> Unit
) {
    var nombre by remember { mutableStateOf(usuario?.nombre ?: "") }
    var email by remember { mutableStateOf(usuario?.email ?: "") }
    var clave by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf(usuario?.rol ?: Roles.VENDEDOR) }

    val opcionesRol = if (existeAdmin && usuario?.rol != Roles.ADMINISTRADOR) {
        Roles.asignables.filter { it != Roles.ADMINISTRADOR }
    } else {
        Roles.asignables
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(if (usuario == null) "Nuevo usuario" else "Editar usuario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre de usuario") },
                    isError = errores.nombre != null,
                    supportingText = { errores.nombre?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo electrónico") },
                    isError = errores.email != null,
                    supportingText = { errores.email?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = clave,
                    onValueChange = { clave = it },
                    label = { Text(if (usuario == null) "Contraseña (8 a 72 caracteres)" else "Nueva contraseña (opcional)") },
                    isError = errores.clave != null,
                    supportingText = { errores.clave?.let { Text(it) } },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Perfil / Rol", fontWeight = FontWeight.Bold)
                opcionesRol.forEach { opcion ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { rol = opcion },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = rol == opcion, onClick = { rol = opcion })
                        Text(opcion)
                    }
                }
                errorGeneral?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(onClick = { onGuardar(nombre, email, clave, rol) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}
