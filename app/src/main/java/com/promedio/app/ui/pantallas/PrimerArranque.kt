package com.promedio.app.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.promedio.app.domain.DecimalParser
import com.promedio.app.ui.componentes.CampoDecimal
import com.promedio.app.ui.componentes.errorDecimal
import com.promedio.app.ui.componentes.valorDecimal

/** 3.1 Primer arranque: nota aprobatoria obligatoria (R20). */
@Composable
fun PrimerArranqueScreen(onGuardar: (Long) -> Unit) {
    var texto by rememberSaveable { mutableStateOf("") }
    val valor = valorDecimal(texto, DecimalParser::parsearNota)
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .safeDrawingPadding()
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("¡Hola! 👋", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Registra tus notas y descubre cuánto necesitas para aprobar cada curso.",
                style = MaterialTheme.typography.bodyLarge,
            )
            CampoDecimal(
                valor = texto,
                onCambio = { texto = it },
                etiqueta = "Nota aprobatoria",
                placeholder = "10.5",
                error = errorDecimal(texto, DecimalParser::parsearNota),
                imeAction = ImeAction.Done,
            )
            Text(
                "Puedes cambiarla luego en Ajustes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = { valor?.let(onGuardar) },
                enabled = valor != null,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Guardar y empezar") }
        }
    }
}
