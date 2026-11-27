package com.datacore.kaijuapp.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.datacore.kaijuapp.model.Producto
import com.datacore.kaijuapp.ui.components.FotoProducto
import com.datacore.kaijuapp.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCatalogo(
    productos: List<Producto>,
    puedeEditar: Boolean,
    onVolver: () -> Unit,
    onAgregar: () -> Unit,
    onEditar: (Producto) -> Unit,
    onEliminar: (Producto) -> Unit,
    onSeleccionar: (Producto) -> Unit = {}
) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    var categoriaSeleccionada by rememberSaveable { mutableStateOf<String?>(null) }
    var productoAEliminar by remember { mutableStateOf<Producto?>(null) }

    val categorias = productos.map { it.categoria }.filter { it.isNotBlank() }.distinct().sorted()
    val categoriaActiva = categoriaSeleccionada?.takeIf { it in categorias }

    val filtrados = productos.filter { p ->
        (categoriaActiva == null || p.categoria == categoriaActiva) &&
                (busqueda.isBlank() ||
                        p.nombre.contains(busqueda, ignoreCase = true) ||
                        p.codigo.contains(busqueda, ignoreCase = true))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo", fontWeight = FontWeight.Bold) },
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
            if (puedeEditar) {
                FloatingActionButton(
                    onClick = onAgregar,
                    containerColor = KaijuYellow,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar producto")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar por nombre o código") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (categorias.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = categoriaActiva == null,
                            onClick = { categoriaSeleccionada = null },
                            label = { Text("Todos") }
                        )
                    }
                    items(categorias) { categoria ->
                        FilterChip(
                            selected = categoriaActiva == categoria,
                            onClick = { categoriaSeleccionada = categoria },
                            label = { Text(categoria) }
                        )
                    }
                }
            }

            when {
                productos.isEmpty() -> MensajeVacio("Aún no hay productos en el catálogo.")
                filtrados.isEmpty() -> MensajeVacio("Sin resultados para tu búsqueda.")
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtrados, key = { it.codigo }) { producto ->
                        TarjetaCatalogo(
                            producto = producto,
                            puedeEditar = puedeEditar,
                            onSeleccionar = { onSeleccionar(producto) },
                            onEditar = { onEditar(producto) },
                            onEliminar = { productoAEliminar = producto }
                        )
                    }
                }
            }
        }
    }

    productoAEliminar?.let { producto ->
        AlertDialog(
            onDismissRequest = { productoAEliminar = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Seguro que quieres eliminar \"${producto.nombre}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    onEliminar(producto)
                    productoAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { productoAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun TarjetaCatalogo(
    producto: Producto,
    puedeEditar: Boolean,
    onSeleccionar: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
) {
    val precio = NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CL").build()).format(producto.precio)
    val stockBajo = producto.stockActual <= producto.stockMin

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSeleccionar() },
        colors = CardDefaults.cardColors(
            containerColor = KaijuDarkPurple,
            contentColor = KaijuOnDark
        ),
        border = BorderStroke(1.dp, if (stockBajo) MaterialTheme.colorScheme.error else KaijuPurple)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FotoProducto(fotoUri = producto.fotoUri, modifier = Modifier.size(80.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    producto.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = KaijuOnDark,
                    fontWeight = FontWeight.Bold
                )
                if (producto.descripcion.isNotBlank()) {
                    Text(
                        producto.descripcion,
                        style = MaterialTheme.typography.bodySmall,
                        color = KaijuGrayText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    "Código: ${producto.codigo} · ${producto.categoria}",
                    style = MaterialTheme.typography.bodySmall,
                    color = KaijuGrayText
                )
                Text(
                    "$precio · Stock: ${producto.stockActual}" + if (stockBajo) " · STOCK BAJO" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (stockBajo) MaterialTheme.colorScheme.error else KaijuYellow,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (puedeEditar) {
                IconButton(onClick = onEditar) {
                    Icon(Icons.Default.Edit, contentDescription = "Modificar", tint = KaijuYellow)
                }
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = KaijuYellow)
                }
            }
        }
    }
}

@Composable
private fun MensajeVacio(texto: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(texto, style = MaterialTheme.typography.bodyLarge, color = KaijuGrayText)
    }
}