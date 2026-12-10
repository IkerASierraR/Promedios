package com.promedio.app.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.Evaluacion
import com.promedio.app.domain.EvaluacionEliminada
import com.promedio.app.domain.Papelera
import com.promedio.app.domain.Unidad
import com.promedio.app.ui.componentes.DialogoConfirmar
import com.promedio.app.ui.componentes.IconoCuadro
import com.promedio.app.ui.componentes.Tarjeta
import com.promedio.app.ui.theme.EstiloNumero
import com.promedio.app.ui.theme.LocalColoresEstado

/** Entrada a la papelera, al final de las unidades. Solo aparece si hay algo dentro. */
@Composable
fun BotonPapelera(cantidad: Int, onClick: () -> Unit) {
    val esquema = MaterialTheme.colorScheme
    Tarjeta(onClick = onClick) {
        Row(
            Modifier.padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconoCuadro(
                Icons.Outlined.DeleteOutline, tamano = 40.dp,
                fondo = esquema.surfaceContainerHigh, color = esquema.onSurfaceVariant,
            )
            Spacer(Modifier.width(14.dp))
            Text("Papelera ($cantidad)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = esquema.onSurfaceVariant)
        }
    }
}

private class Pregunta(val titulo: String, val mensaje: String, val boton: String, val accion: () -> Unit)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PapeleraSheet(
    papelera: Papelera,
    onRestaurarUnidad: (Unidad) -> Unit,
    onRestaurarEvaluacion: (EvaluacionEliminada) -> Unit,
    onEliminarUnidad: (Unidad) -> Unit,
    onEliminarEvaluacion: (Evaluacion) -> Unit,
    onVaciar: () -> Unit,
    onCerrar: () -> Unit,
) {
    var pregunta by remember { mutableStateOf<Pregunta?>(null) }
    LaunchedEffect(papelera.cantidad) { if (papelera.cantidad == 0) onCerrar() }
    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCuadro(Icons.Outlined.DeleteOutline)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Papelera", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Lo que está aquí no cuenta en el promedio",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            papelera.unidades.forEach { u ->
                val n = u.evaluaciones.size
                Elemento(
                    Icons.Outlined.Layers, u.unidad.nombre,
                    "${DecimalParser.formatearCorto(u.unidad.porcentajeMil)}% del curso, " +
                        if (n == 1) "1 evaluación" else "$n evaluaciones",
                    onRestaurar = { onRestaurarUnidad(u.unidad) },
                    onEliminar = {
                        pregunta = Pregunta(
                            "¿Eliminar definitivamente?",
                            "\"${u.unidad.nombre}\" se borrará con todas sus evaluaciones. No se puede deshacer.",
                            "Eliminar",
                        ) { onEliminarUnidad(u.unidad) }
                    },
                )
            }
            papelera.evaluaciones.forEach { e ->
                val nota = e.evaluacion.notaMil?.let { "nota ${DecimalParser.formatearCorto(it)}" } ?: "sin nota"
                Elemento(
                    Icons.AutoMirrored.Outlined.Assignment, e.evaluacion.nombre,
                    "${e.unidad.nombre}, $nota",
                    aviso = if (e.unidadEliminada) "Al restaurarla vuelve también ${e.unidad.nombre}" else null,
                    onRestaurar = { onRestaurarEvaluacion(e) },
                    onEliminar = {
                        pregunta = Pregunta(
                            "¿Eliminar definitivamente?",
                            "\"${e.evaluacion.nombre}\" se borrará. No se puede deshacer.",
                            "Eliminar",
                        ) { onEliminarEvaluacion(e.evaluacion) }
                    },
                )
            }
            TextButton(
                onClick = {
                    pregunta = Pregunta(
                        "¿Vaciar la papelera?",
                        "Se borrará todo lo que contiene. No se puede deshacer.",
                        "Vaciar",
                    ) { onVaciar() }
                },
                modifier = Modifier.align(Alignment.End),
            ) {
                val rojo = LocalColoresEstado.current.desaprobado
                Icon(Icons.Outlined.DeleteForever, null, tint = rojo, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Vaciar papelera", color = rojo)
            }
        }
    }
    pregunta?.let { p ->
        DialogoConfirmar(
            p.titulo, p.mensaje, textoConfirmar = p.boton, icono = Icons.Outlined.DeleteForever,
            onConfirmar = { p.accion(); pregunta = null },
            onCancelar = { pregunta = null },
        )
    }
}

@Composable
private fun Elemento(
    icono: ImageVector,
    titulo: String,
    detalle: String,
    onRestaurar: () -> Unit,
    onEliminar: () -> Unit,
    aviso: String? = null,
) {
    val esquema = MaterialTheme.colorScheme
    Tarjeta {
        Row(
            Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icono, null, tint = esquema.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(detalle, style = MaterialTheme.typography.bodySmall.merge(EstiloNumero), color = esquema.onSurfaceVariant)
                if (aviso != null) Text(aviso, style = MaterialTheme.typography.bodySmall, color = esquema.primary)
            }
            TextButton(onClick = onRestaurar) {
                Icon(Icons.Outlined.Restore, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Restaurar")
            }
            IconButton(onClick = onEliminar) {
                Icon(
                    Icons.Outlined.DeleteForever, "Eliminar definitivamente $titulo",
                    tint = LocalColoresEstado.current.desaprobado, modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
