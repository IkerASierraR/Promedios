package com.promedio.app.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import com.promedio.app.ui.componentes.IconoCuadro
import com.promedio.app.ui.componentes.Rotulo
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.promedio.app.domain.Escala
import com.promedio.app.domain.Reglas
import com.promedio.app.ui.BorradorReglas
import com.promedio.app.ui.EditorReglas

/** 3.1 Primer arranque: escala y nota aprobatoria obligatorias (R20). */
@Composable
fun PrimerArranqueScreen(onGuardar: (Reglas) -> Unit) {
    val borrador = rememberSaveable(saver = BorradorReglas.Guardado) {
        BorradorReglas(Escala.PREDETERMINADA.minima, Escala.PREDETERMINADA.maxima, "")
    }
    val reglas = borrador.reglas
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            IconoCuadro(Icons.Outlined.School, tamano = 72.dp, forma = RoundedCornerShape(24.dp))
            Rotulo("Promedio académico", color = MaterialTheme.colorScheme.primary)
            Text("¡Hola!", style = MaterialTheme.typography.displaySmall)
            Text(
                "Registra tus notas y descubre cuánto necesitas para aprobar cada curso.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                Punto(Icons.AutoMirrored.Outlined.TrendingUp, "Promedio exacto, sin redondeos")
                Punto(Icons.Outlined.Calculate, "La nota que te falta, al instante")
                Punto(Icons.Outlined.Lock, "Todo se guarda solo en tu celular")
            }
            EditorReglas(borrador)
            Text(
                "Puedes cambiarlas luego en Ajustes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = { reglas?.let(onGuardar) },
                enabled = reglas != null,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
            ) { Text("Guardar y empezar", style = MaterialTheme.typography.titleMedium) }
        }
    }
}

@Composable
private fun Punto(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(texto, style = MaterialTheme.typography.bodyMedium)
    }
}
