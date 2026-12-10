package com.promedio.app.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import com.promedio.app.ui.componentes.IconoCuadro
import com.promedio.app.ui.componentes.Rotulo
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.promedio.app.domain.CursoCalc
import com.promedio.app.domain.Reglas
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.ResultadoNecesario
import com.promedio.app.ui.LocalReglas
import com.promedio.app.ui.componentes.CampoDecimal
import com.promedio.app.ui.componentes.errorDecimal
import com.promedio.app.ui.componentes.valorDecimal
import com.promedio.app.ui.theme.EstiloNumero
import com.promedio.app.ui.theme.LocalColoresEstado

/**
 * 3.4 Hoja "¿Cuánto necesito?". Las notas supuestas viven solo en memoria (R14).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NecesitoSheet(
    curso: CursoCalc,
    calcular: (CursoCalc, Long, Map<Long, Long>, Reglas) -> ResultadoNecesario,
    onCerrar: () -> Unit,
) {
    val pendientes = remember(curso) {
        curso.unidades.flatMap { u -> u.evaluaciones.filter { it.pendiente }.map { u to it } }
    }
    val reglas = LocalReglas.current
    val parsearNota = { t: String -> DecimalParser.parsearNota(t, reglas.escala) }
    var objetivoId by remember { mutableStateOf(pendientes.firstOrNull()?.second?.id) }
    // Si la evaluación elegida dejó de estar pendiente, elegir otra.
    if (pendientes.none { it.second.id == objetivoId }) objetivoId = pendientes.firstOrNull()?.second?.id
    val textos = remember { mutableStateMapOf<Long, String>() }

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
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val c = LocalColoresEstado.current
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCuadro(Icons.Filled.Calculate, fondo = c.resaltador, color = c.sobreResaltador)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("¿Cuánto necesito?", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Aprobatoria: ${DecimalParser.formatear(reglas.aprobatoriaMil)}",
                        style = MaterialTheme.typography.bodyMedium.merge(EstiloNumero),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            val objetivo = objetivoId
            if (objetivo != null) {
                val hipoteticas = textos.mapNotNull { (id, t) ->
                    valorDecimal(t, parsearNota)?.let { id to it }
                }.toMap()
                val nombreObjetivo = pendientes.first { it.second.id == objetivo }.second.nombre
                ResultadoNecesarioBloque(
                    calcular(curso, objetivo, hipoteticas, reglas),
                    nombreObjetivo,
                )
            }

            Rotulo("1 · Evaluación objetivo", Modifier.padding(top = 12.dp))
            curso.unidades.filter { u -> u.evaluaciones.any { it.pendiente } }.forEach { u ->
                Text(
                    u.nombre,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp),
                )
                u.evaluaciones.filter { it.pendiente }.forEach { e ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(selected = e.id == objetivoId, role = Role.RadioButton) { objetivoId = e.id },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = e.id == objetivoId, onClick = null)
                        Text(
                            "${e.nombre} · peso ${DecimalParser.formatearCorto(e.porcentajeMil)}% de la unidad",
                            modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp),
                        )
                    }
                }
            }

            val otras = pendientes.filter { it.second.id != objetivoId }
            if (otras.isNotEmpty()) {
                Rotulo("2 · Notas supuestas para las demás pendientes", Modifier.padding(top = 12.dp))
                otras.forEach { (u, e) ->
                    val t = textos[e.id] ?: ""
                    CampoDecimal(
                        valor = t,
                        onCambio = { textos[e.id] = it },
                        etiqueta = "Nota supuesta · ${e.nombre} (${u.nombre})",
                        placeholder = reglas.escala.minima,
                        error = errorDecimal(t, parsearNota),
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Las notas supuestas no se guardan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ResultadoNecesarioBloque(resultado: ResultadoNecesario, nombre: String) {
    val c = LocalColoresEstado.current
    val esquema = MaterialTheme.colorScheme
    val escala = LocalReglas.current.escala
    data class Vista(val texto: androidx.compose.ui.text.AnnotatedString, val fondo: androidx.compose.ui.graphics.Color, val color: androidx.compose.ui.graphics.Color, val icono: ImageVector)
    val v = when (resultado) {
        is ResultadoNecesario.Necesita -> Vista(
            buildAnnotatedString {
                append("Necesitas ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum")) {
                    append(resultado.valor.toPlainString())
                }
                append(" en $nombre")
            },
            c.tinta, c.sobreTinta, Icons.Rounded.TrackChanges,
        )
        ResultadoNecesario.Imposible ->
            Vista(buildAnnotatedString { append("Ya no alcanza aunque saques ${escala.maxima}") }, c.desaprobado.copy(alpha = 0.14f), c.desaprobado, Icons.Rounded.Block)
        ResultadoNecesario.YaAprobado ->
            Vista(buildAnnotatedString { append("Ya aprobaste aunque saques ${escala.minima}") }, c.aprobado.copy(alpha = 0.14f), c.aprobado, Icons.Rounded.CheckCircle)
        ResultadoNecesario.PesoCero ->
            Vista(buildAnnotatedString { append("Esta evaluación no tiene peso") }, esquema.surfaceContainerHigh, esquema.onSurfaceVariant, Icons.Rounded.RemoveCircleOutline)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .background(v.fondo, RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(v.icono, contentDescription = null, tint = v.color, modifier = Modifier.size(32.dp))
        Spacer(Modifier.width(14.dp))
        Text(v.texto, style = MaterialTheme.typography.headlineSmall, color = v.color)
    }
}
