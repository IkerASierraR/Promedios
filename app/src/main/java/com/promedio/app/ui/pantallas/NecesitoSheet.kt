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
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.promedio.app.domain.Calculadora
import com.promedio.app.domain.CursoCalc
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.ResultadoNecesario
import com.promedio.app.ui.componentes.CampoDecimal
import com.promedio.app.ui.componentes.FormaTarjeta
import com.promedio.app.ui.componentes.errorDecimal
import com.promedio.app.ui.componentes.valorDecimal
import com.promedio.app.ui.theme.EstiloNumero
import com.promedio.app.ui.theme.LocalColoresEstado

/**
 * 3.4 Hoja "¿Cuánto necesito?". Las notas supuestas viven solo en memoria (R14).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NecesitoSheet(curso: CursoCalc, aprobatoriaMil: Long, onCerrar: () -> Unit) {
    val pendientes = remember(curso) {
        curso.unidades.flatMap { u -> u.evaluaciones.filter { it.pendiente }.map { u to it } }
    }
    var objetivoId by remember { mutableStateOf(pendientes.firstOrNull()?.second?.id) }
    // Si la evaluación elegida dejó de estar pendiente, elegir otra.
    if (pendientes.none { it.second.id == objetivoId }) objetivoId = pendientes.firstOrNull()?.second?.id
    val textos = remember { mutableStateMapOf<Long, String>() }

    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("¿Cuánto necesito?", style = MaterialTheme.typography.titleLarge)
            Text(
                "Aprobatoria: ${DecimalParser.formatear(aprobatoriaMil)}",
                style = MaterialTheme.typography.bodyMedium.merge(EstiloNumero),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val objetivo = objetivoId
            if (objetivo != null) {
                val hipoteticas = textos.mapNotNull { (id, t) ->
                    valorDecimal(t, DecimalParser::parsearNota)?.let { id to it }
                }.toMap()
                val nombreObjetivo = pendientes.first { it.second.id == objetivo }.second.nombre
                ResultadoNecesarioBloque(
                    Calculadora.notaNecesaria(curso, objetivo, hipoteticas, aprobatoriaMil),
                    nombreObjetivo,
                )
            }

            Text("1. Evaluación objetivo", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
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
                Text("2. Notas supuestas para las demás pendientes", style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 8.dp))
                otras.forEach { (u, e) ->
                    val t = textos[e.id] ?: ""
                    CampoDecimal(
                        valor = t,
                        onCambio = { textos[e.id] = it },
                        etiqueta = "Nota supuesta · ${e.nombre} (${u.nombre})",
                        placeholder = "0",
                        error = errorDecimal(t, DecimalParser::parsearNota),
                    )
                }
            }
            Text(
                "Las notas supuestas no se guardan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ResultadoNecesarioBloque(resultado: ResultadoNecesario, nombre: String) {
    val c = LocalColoresEstado.current
    val esquema = MaterialTheme.colorScheme
    // Necesita usa el contenedor primario de Material You; los mensajes especiales, su color de estado.
    val (texto, fondo, color) = when (resultado) {
        is ResultadoNecesario.Necesita -> Triple(
            buildAnnotatedString {
                append("Necesitas ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum")) {
                    append(resultado.valor.toPlainString())
                }
                append(" en $nombre")
            },
            esquema.primaryContainer,
            esquema.onPrimaryContainer,
        )
        ResultadoNecesario.Imposible ->
            Triple(buildAnnotatedString { append("Ya no alcanza aunque saques 20") }, c.desaprobado.copy(alpha = 0.14f), c.desaprobado)
        ResultadoNecesario.YaAprobado ->
            Triple(buildAnnotatedString { append("Ya aprobaste aunque saques 0") }, c.aprobado.copy(alpha = 0.14f), c.aprobado)
        ResultadoNecesario.PesoCero ->
            Triple(buildAnnotatedString { append("Esta evaluación no tiene peso") }, esquema.surfaceContainerHigh, esquema.onSurfaceVariant)
    }
    Text(
        texto,
        style = MaterialTheme.typography.headlineSmall,
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .background(fondo, FormaTarjeta)
            .padding(20.dp),
    )
}
