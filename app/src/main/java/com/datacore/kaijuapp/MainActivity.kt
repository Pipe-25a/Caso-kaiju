package com.datacore.kaijuapp

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.datacore.kaijuapp.naturalresources.notificaciones.NotificacionHelper
import com.datacore.kaijuapp.repository.ServiceLocator
import com.datacore.kaijuapp.ui.screen.MainScreen
import com.datacore.kaijuapp.ui.theme.KaijuAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ServiceLocator.inicializar(this)

        NotificacionHelper.crearCanal(this)

        setContent {
            KaijuAppTheme {
                SolicitarPermisoNotificaciones()
                MainScreen()
            }
        }
    }
}

@Composable
private fun SolicitarPermisoNotificaciones() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    var mostrarAvisoRechazo by rememberSaveable { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        // Manejo de rechazo: se informa qué se pierde y cómo activarlo después.
        if (!concedido) mostrarAvisoRechazo = true
    }

    LaunchedEffect(Unit) {
        if (!NotificacionHelper.tienePermiso(context)) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    if (mostrarAvisoRechazo) {
        AlertDialog(
            onDismissRequest = { mostrarAvisoRechazo = false },
            title = { Text("Notificaciones desactivadas") },
            text = {
                Text(
                    "Sin este permiso no recibirás las alertas de stock bajo ni los avisos " +
                        "de productos y movimientos. Puedes activarlo después en " +
                        "Ajustes > Aplicaciones > Kaiju > Notificaciones."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    mostrarAvisoRechazo = false
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    }
                    context.startActivity(intent)
                }) { Text("Abrir ajustes") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarAvisoRechazo = false }) { Text("Ahora no") }
            }
        )
    }
}
