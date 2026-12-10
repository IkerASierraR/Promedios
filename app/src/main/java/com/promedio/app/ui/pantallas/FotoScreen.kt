package com.promedio.app.ui.pantallas

import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.promedio.app.ui.componentes.IconoCuadro
import com.promedio.app.ui.componentes.Tarjeta

/** Elegir entre tomar una foto o subir una imagen. Los lanzadores viven aunque la hoja esté cerrada. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FotoSheet(visible: Boolean, uriParaCamara: () -> String, onFoto: (String) -> Unit, onCerrar: () -> Unit) {
    val context = LocalContext.current
    var uriCamara by rememberSaveable { mutableStateOf<Uri?>(null) }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { tomada ->
        val uri = uriCamara
        if (tomada && uri != null) onFoto(uri.toString())
    }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onFoto(uri.toString())
    }
    if (!visible) return
    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 16.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCuadro(Icons.Outlined.DocumentScanner)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Agregar desde una foto", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Lee unidades, porcentajes y notas de tu tabla",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            OpcionFoto(Icons.Outlined.PhotoCamera, "Tomar foto", "De frente, con buena luz y la tabla completa") {
                val uri = Uri.parse(uriParaCamara())
                uriCamara = uri
                try {
                    camara.launch(uri)
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, "No hay una app de cámara", Toast.LENGTH_SHORT).show()
                }
                onCerrar()
            }
            OpcionFoto(Icons.Outlined.PhotoLibrary, "Subir imagen", "Una captura de pantalla es lo más exacto") {
                galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                onCerrar()
            }
            Text(
                "La imagen se lee en tu celular y no se envía a ningún lado.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OpcionFoto(icono: ImageVector, titulo: String, detalle: String, onClick: () -> Unit) {
    Tarjeta(onClick = onClick) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(detalle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun LeyendoFotoDialogo() {
    AlertDialog(
        onDismissRequest = {},
        confirmButton = {},
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(28.dp))
                Spacer(Modifier.width(16.dp))
                Text("Leyendo la foto…", style = MaterialTheme.typography.bodyLarge)
            }
        },
    )
}

@Composable
fun FalloFotoDialogo(mensaje: String, onReintentar: () -> Unit, onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        icon = { Icon(Icons.Outlined.DocumentScanner, null) },
        title = { Text("No pude leer la tabla") },
        text = { Text(mensaje) },
        confirmButton = { TextButton(onClick = onReintentar) { Text("Probar otra foto") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } },
    )
}
