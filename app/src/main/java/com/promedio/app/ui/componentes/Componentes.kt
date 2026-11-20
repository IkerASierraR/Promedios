package com.promedio.app.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.Estado
import com.promedio.app.ui.theme.EstiloNumero
import com.promedio.app.ui.theme.EstiloPromedio
import com.promedio.app.ui.theme.LocalColoresEstado
import java.math.BigDecimal

val FormaTarjeta = RoundedCornerShape(16.dp)

@Composable
fun colorEstado(estado: Estado): Color {
    val c = LocalColoresEstado.current
    return when (estado) {
        Estado.APROBADO -> c.aprobado
        Estado.EN_CURSO -> c.enCurso
        Estado.DESAPROBADO -> c.desaprobado
    }
}

fun textoEstado(estado: Estado) = when (estado) {
    Estado.APROBADO -> "Aprobado"
    Estado.EN_CURSO -> "En curso"
    Estado.DESAPROBADO -> "Desaprobado"
}

/** Pastilla con ícono + texto: el estado nunca se comunica solo por color. */
@Composable
fun EstadoBadge(estado: Estado, modifier: Modifier = Modifier) {
    val color = colorEstado(estado)
    val icono = when (estado) {
        Estado.APROBADO -> Icons.Filled.CheckCircle
        Estado.EN_CURSO -> Icons.Filled.Refresh
        Estado.DESAPROBADO -> Icons.Filled.Close
    }
    Row(
        modifier = modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(textoEstado(estado), color = color, style = MaterialTheme.typography.labelLarge)
    }
}

/** Nota con 2 decimales o "—" si está pendiente. */
@Composable
fun NotaChip(notaMil: Long?, modifier: Modifier = Modifier) {
    val pendiente = notaMil == null
    Text(
        text = notaMil?.let { DecimalParser.formatear(it) } ?: "—",
        style = MaterialTheme.typography.titleMedium.merge(EstiloNumero),
        fontWeight = FontWeight.Medium,
        color = if (pendiente) LocalColoresEstado.current.pendiente else MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
    )
}

@Composable
fun PromedioGrande(valor: BigDecimal, modifier: Modifier = Modifier) {
    Text(
        DecimalParser.formatearTruncado(valor),
        style = EstiloPromedio,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
    )
}

@Composable
fun AdvertenciaBanner(mensajes: List<String>, modifier: Modifier = Modifier) {
    if (mensajes.isEmpty()) return
    val c = LocalColoresEstado.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(c.advertenciaFondo, FormaTarjeta)
            .padding(12.dp),
    ) {
        Icon(Icons.Filled.Warning, contentDescription = "Advertencia", tint = c.advertenciaTexto)
        Spacer(Modifier.width(8.dp))
        Column {
            mensajes.forEach { Text(it, color = c.advertenciaTexto, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

/**
 * Campo numérico que acepta "," o "." y máx. 2 decimales. Solo deja escribir dígitos y un separador.
 */
@Composable
fun CampoDecimal(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    sufijo: String? = null,
    placeholder: String? = null,
    imeAction: ImeAction = ImeAction.Next,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { nuevo ->
            val limpio = nuevo.filter { it.isDigit() || it == '.' || it == ',' }
            if (limpio.count { it == '.' || it == ',' } <= 1 && limpio.length <= 10) onCambio(limpio)
        },
        label = { Text(etiqueta) },
        placeholder = placeholder?.let { { Text(it) } },
        suffix = sufijo?.let { { Text(it) } },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        textStyle = EstiloNumero,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = imeAction),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    error: String? = null,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { if (it.length <= 60) onCambio(it) },
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun DialogoConfirmar(
    titulo: String,
    mensaje: String,
    textoConfirmar: String = "Eliminar",
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(mensaje) },
        confirmButton = {
            TextButton(onClick = onConfirmar) {
                Text(textoConfirmar, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } },
    )
}

/**
 * Bottom sheet de formulario: Guardar · Cancelar · Eliminar (solo al editar, con confirmación).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetForm(
    titulo: String,
    puedeGuardar: Boolean,
    onGuardar: () -> Unit,
    onCerrar: () -> Unit,
    onEliminar: (() -> Unit)? = null,
    contenido: @Composable () -> Unit,
) {
    var confirmar by remember { mutableStateOf(false) }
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
            Text(titulo, style = MaterialTheme.typography.titleLarge)
            contenido()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onEliminar != null) {
                    TextButton(onClick = { confirmar = true }) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(onClick = onCerrar) { Text("Cancelar") }
                Button(onClick = onGuardar, enabled = puedeGuardar) { Text("Guardar") }
            }
        }
    }
    if (confirmar && onEliminar != null) {
        DialogoConfirmar(
            titulo = "¿Eliminar?",
            mensaje = "Se borrará también todo lo que contiene. Esta acción no se puede deshacer.",
            onConfirmar = { confirmar = false; onEliminar() },
            onCancelar = { confirmar = false },
        )
    }
}

@Composable
fun Tarjeta(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, contenido: @Composable () -> Unit) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        shape = FormaTarjeta,
        // Material You: tarjetas tonales (sin sombra), toman el tono del esquema de color.
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) { contenido() }
}

@Composable
fun CursoCard(nombre: String, promedio: BigDecimal, estado: Estado, onClick: () -> Unit) {
    Tarjeta(onClick = onClick) {
        Column(Modifier.padding(16.dp)) {
            Text(
                nombre,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                PromedioGrande(promedio)
                EstadoBadge(estado)
            }
        }
    }
}

@Composable
fun EstadoVacio(titulo: String, modifier: Modifier = Modifier, accion: (@Composable () -> Unit)? = null) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("📚", style = MaterialTheme.typography.displayMedium)
        Text(
            titulo,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        accion?.invoke()
    }
}

/** Mensaje de error de un texto decimal (null si está vacío o es válido). */
fun errorDecimal(texto: String, parse: (String) -> DecimalParser.Resultado): String? =
    if (texto.isBlank()) null else (parse(texto) as? DecimalParser.Resultado.Error)?.mensaje

fun valorDecimal(texto: String, parse: (String) -> DecimalParser.Resultado): Long? =
    (parse(texto) as? DecimalParser.Resultado.Ok)?.milesimas
