package com.datacore.kaijuapp.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.datacore.kaijuapp.model.Movimiento
import com.datacore.kaijuapp.model.Producto
import com.datacore.kaijuapp.ui.components.FotoProducto
import com.datacore.kaijuapp.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalleProducto(
    producto: Producto,
    movimientos: List<Movimiento>,
    onVolver: () -> Unit
) {
    val precio = NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("es").setRegion("CL").build()).format(producto.precio)
    val historial = movimientos
        .filter { it.codigoProducto == producto.codigo }
        .reversed()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Detalle del producto", fontWeight = FontWeight.Bold) },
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
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = KaijuDarkPurple, contentColor = KaijuOnDark),
                    border = BorderStroke(1.dp, KaijuPurple)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FotoProducto(fotoUri = producto.fotoUri, modifier = Modifier.size(84.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(producto.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = KaijuYellow)
                                Text("Código: ${producto.codigo} · ${producto.categoria}", color = KaijuGrayText)
                                Text("Tipo: ${producto.tipo}", color = KaijuGrayText)
                            }
                        }
                        HorizontalDivider(color = KaijuPurple.copy(alpha = 0.5f))
                        Text("Descripción: ${producto.descripcion.ifBlank { "Sin descripción" }}")
                        Text("Precio: $precio", fontWeight = FontWeight.SemiBold, color = KaijuYellow)
                        Text(
                            "Stock actual: ${producto.stockActual} (Mín: ${producto.stockMin} / Máx: ${producto.stockMax})",
                            color = if (producto.stockActual <= producto.stockMin) MaterialTheme.colorScheme.error else KaijuOnDark,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (producto.detalle.isNotBlank()) {
                            Text("Detalle: ${producto.detalle}", color = KaijuGrayText)
                        }
                    }
                }
            }

            item {
                Text(
                    "Historial de movimientos (${historial.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = KaijuYellow
                )
            }

            if (historial.isEmpty()) {
                item {
                    Text("No hay movimientos registrados para este producto.", color = KaijuGrayText)
                }
            } else {
                items(historial, key = { it.id }) { mov ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = KaijuDarkPurple, contentColor = KaijuOnDark),
                        border = BorderStroke(1.dp, KaijuPurple)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${mov.tipo} · Cantidad: ${mov.cantidad}", fontWeight = FontWeight.Bold, color = KaijuYellow)
                            Text("Motivo: ${mov.motivo}", style = MaterialTheme.typography.bodyMedium)
                            Text("Fecha: ${mov.fecha} · Usuario: ${mov.usuario}", style = MaterialTheme.typography.bodySmall, color = KaijuGrayText)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAlertasStock(
    productos: List<Producto>,
    onSeleccionarProducto: (Producto) -> Unit,
    onVolver: () -> Unit
) {
    val alertas = productos.filter { it.stockActual <= it.stockMin }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Alertas de stock bajo", fontWeight = FontWeight.Bold) },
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
        }
    ) { padding ->
        if (alertas.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay productos con stock bajo.", color = KaijuGrayText)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(alertas, key = { it.codigo }) { producto ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSeleccionarProducto(producto) },
                        colors = CardDefaults.cardColors(containerColor = KaijuDarkPurple, contentColor = KaijuOnDark),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = "Alerta", tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(producto.nombre, fontWeight = FontWeight.Bold, color = KaijuYellow)
                                Text("Código: ${producto.codigo} · Categoría: ${producto.categoria}", style = MaterialTheme.typography.bodySmall, color = KaijuGrayText)
                                Text(
                                    "Stock actual: ${producto.stockActual} (Mínimo: ${producto.stockMin})",
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}