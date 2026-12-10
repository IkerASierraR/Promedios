package com.promedio.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.Escala
import com.promedio.app.domain.Reglas
import com.promedio.app.ui.componentes.CampoDecimal
import com.promedio.app.ui.componentes.errorDecimal
import com.promedio.app.ui.componentes.valorDecimal
import com.promedio.app.ui.theme.EstiloNumero

/** Escala y nota aprobatoria vigentes, disponibles en toda la app. */
val LocalReglas = staticCompositionLocalOf { Reglas(Escala.PREDETERMINADA, Escala.PREDETERMINADA.minMil) }

private fun parsearLimite(texto: String) = DecimalParser.parsear(texto, 0, Escala.LIMITE_MIL, "El límite")

/** Lo que se está escribiendo. [reglas] es null mientras algo no sea válido. */
class BorradorReglas(minima: String, maxima: String, aprobatoria: String, personalizada: Boolean = false) {
    constructor(r: Reglas) : this(
        r.escala.minima, r.escala.maxima, DecimalParser.formatearCorto(r.aprobatoriaMil), r.escala !in Escala.PRESETS,
    )

    var minima by mutableStateOf(minima)
    var maxima by mutableStateOf(maxima)
    var aprobatoria by mutableStateOf(aprobatoria)
    var personalizada by mutableStateOf(personalizada)

    val escala: Escala?
        get() {
            val min = valorDecimal(minima, ::parsearLimite) ?: return null
            val max = valorDecimal(maxima, ::parsearLimite) ?: return null
            return Escala.crear(min, max)
        }

    val errorEscala: String?
        get() = errorDecimal(minima, ::parsearLimite) ?: errorDecimal(maxima, ::parsearLimite)
            ?: if (minima.isNotBlank() && maxima.isNotBlank() && escala == null) "La máxima debe ser mayor que la mínima" else null

    val errorAprobatoria: String?
        get() = escala?.let { e -> errorDecimal(aprobatoria) { DecimalParser.parsear(it, e.minMil, e.maxMil, "La aprobatoria") } }

    val reglas: Reglas?
        get() {
            val e = escala ?: return null
            val nota = valorDecimal(aprobatoria) { DecimalParser.parsearNota(it, e) } ?: return null
            return Reglas(e, nota)
        }

    fun elegir(e: Escala) {
        minima = e.minima
        maxima = e.maxima
        personalizada = false
    }

    companion object {
        val Guardado: Saver<BorradorReglas, Any> = listSaver(
            save = { listOf(it.minima, it.maxima, it.aprobatoria, it.personalizada) },
            restore = { BorradorReglas(it[0] as String, it[1] as String, it[2] as String, it[3] as Boolean) },
        )
    }
}

/** Escala (predefinida o personalizada) y nota aprobatoria. Se usa en el primer arranque y en Ajustes. */
@Composable
fun EditorReglas(b: BorradorReglas, onCambio: () -> Unit = {}) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Escala de notas",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Escala.PRESETS.forEach { e ->
                Opcion("$e", !b.personalizada && b.escala == e) { b.elegir(e); onCambio() }
            }
            Opcion("Personalizada", b.personalizada) { b.personalizada = true; onCambio() }
        }
        if (b.personalizada) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoDecimal(
                    b.minima, { b.minima = it; onCambio() }, "Mínima", Modifier.weight(1f),
                    error = b.errorEscala?.let { "" },
                )
                CampoDecimal(
                    b.maxima, { b.maxima = it; onCambio() }, "Máxima", Modifier.weight(1f),
                    error = b.errorEscala?.let { "" },
                )
            }
            b.errorEscala?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
        CampoDecimal(
            valor = b.aprobatoria,
            onCambio = { b.aprobatoria = it; onCambio() },
            etiqueta = "Nota aprobatoria",
            icono = Icons.Outlined.Grade,
            error = b.errorAprobatoria,
            imeAction = ImeAction.Done,
        )
    }
}

@Composable
private fun Opcion(texto: String, elegida: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = elegida,
        onClick = onClick,
        label = { Text(texto, style = MaterialTheme.typography.labelLarge.merge(EstiloNumero)) },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    )
}
