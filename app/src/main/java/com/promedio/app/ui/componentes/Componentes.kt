package com.promedio.app.ui.componentes

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.Estado
import com.promedio.app.ui.LocalReglas
import com.promedio.app.ui.theme.EstiloNumero
import com.promedio.app.ui.theme.EstiloPromedio
import com.promedio.app.ui.theme.LocalColoresEstado
import com.promedio.app.ui.theme.colorDe
import java.math.BigDecimal

val FormaTarjeta = RoundedCornerShape(24.dp)
val FormaCampo = RoundedCornerShape(16.dp)

@Composable
fun colorEstado(estado: Estado): Color = colorDe(estado, MaterialTheme.colorScheme, LocalColoresEstado.current)

fun iconoEstado(estado: Estado): ImageVector = when (estado) {
    Estado.APROBADO -> Icons.Filled.CheckCircle
    Estado.EN_CAMINO -> Icons.AutoMirrored.Filled.TrendingUp
    Estado.EN_RIESGO -> Icons.Filled.Warning
    Estado.PERDIDO -> Icons.Filled.Cancel
    Estado.SIN_DATOS -> Icons.Filled.HourglassTop
}

/** Pastilla con ícono + texto: el estado nunca se comunica solo por color. */
@Composable
fun EstadoBadge(estado: Estado, modifier: Modifier = Modifier, color: Color = colorEstado(estado), fondo: Color = color.copy(alpha = 0.14f)) {
    Row(
        modifier = modifier
            .background(fondo, CircleShape)
            .padding(start = 8.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(iconoEstado(estado), contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(estado.texto, color = color, style = MaterialTheme.typography.labelLarge)
    }
}

/** Nota con 2 decimales en una pastilla tonal, o "—" si está pendiente. */
@Composable
fun NotaChip(notaMil: Long?, modifier: Modifier = Modifier) {
    val pendiente = notaMil == null
    val esquema = MaterialTheme.colorScheme
    Box(
        modifier
            .background(
                if (pendiente) esquema.surfaceContainerHigh else esquema.primaryContainer,
                RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = notaMil?.let { DecimalParser.formatear(it) } ?: "—",
            style = MaterialTheme.typography.titleMedium.merge(EstiloNumero),
            fontWeight = FontWeight.Bold,
            color = if (pendiente) LocalColoresEstado.current.pendiente else esquema.onPrimaryContainer,
        )
    }
}

/** Promedio a 2 decimales, o "—" si el curso aún no tiene notas. */
fun textoPromedio(valor: BigDecimal, estado: Estado): String =
    if (estado == Estado.SIN_DATOS) "—" else DecimalParser.formatearTruncado(valor)

@Composable
fun PromedioGrande(valor: BigDecimal, estado: Estado, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurface) {
    Text(
        textoPromedio(valor, estado),
        style = EstiloPromedio,
        color = color,
        modifier = modifier,
    )
}

/** Anillo de progreso (nota dentro de la escala) con el promedio al centro. */
@Composable
fun AnilloPromedio(
    promedio: BigDecimal,
    estado: Estado,
    modifier: Modifier = Modifier,
    tamano: Dp = 64.dp,
    grosor: Dp = 6.dp,
) {
    val color = colorEstado(estado)
    val pista = MaterialTheme.colorScheme.surfaceContainerHighest
    val progreso by animateFloatAsState(
        if (estado == Estado.SIN_DATOS) 0f else LocalReglas.current.escala.fraccion(promedio), tween(700), label = "anillo",
    )
    Box(modifier.size(tamano), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(tamano)) {
            val g = grosor.toPx()
            val arco = Size(size.width - g, size.height - g)
            val origen = Offset(g / 2, g / 2)
            drawArc(pista, -90f, 360f, false, origen, arco, style = Stroke(g))
            if (progreso > 0f) drawArc(color, -90f, 360f * progreso, false, origen, arco, style = Stroke(g, cap = StrokeCap.Round))
        }
        Text(
            textoPromedio(promedio, estado),
            style = EstiloNumero.copy(fontSize = (tamano.value * 0.22f).sp, fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * Regla de la escala con el promedio rellenado y una marca en la nota aprobatoria.
 */
@Composable
fun ReglaAprobatoria(
    promedio: BigDecimal,
    colorRelleno: Color,
    colorPista: Color,
    colorMarca: Color,
    modifier: Modifier = Modifier,
) {
    val progreso by animateFloatAsState(LocalReglas.current.escala.fraccion(promedio), tween(700), label = "regla")
    val reglas = LocalReglas.current
    val marca = reglas.escala.fraccion(DecimalParser.aDecimal(reglas.aprobatoriaMil))
    BoxWithConstraints(modifier.fillMaxWidth().height(14.dp)) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(colorPista),
        )
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(progreso)
                .height(8.dp)
                .clip(CircleShape)
                .background(colorRelleno),
        )
        Box(
            Modifier
                .offset(x = maxWidth * marca - 1.5.dp)
                .width(3.dp)
                .height(14.dp)
                .clip(CircleShape)
                .background(colorMarca),
        )
    }
}

/** Línea bajo la regla de [BloquePromedio]. */
class PieBloque(val icono: ImageVector, val texto: String)

/** Bloque protagonista: promedio grande sobre tinta y regla de la escala con la marca aprobatoria. */
@Composable
fun BloquePromedio(rotulo: String, promedio: BigDecimal, estado: Estado, pie: PieBloque? = null) {
    val c = LocalColoresEstado.current
    val tinta = c.sobreTinta
    val reglas = LocalReglas.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(c.tinta, RoundedCornerShape(28.dp))
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Rotulo(rotulo, Modifier.weight(1f), color = tinta.copy(alpha = 0.72f))
            EstadoBadge(estado, color = tinta, fondo = tinta.copy(alpha = 0.14f))
        }
        PromedioGrande(promedio, estado, color = tinta)
        ReglaAprobatoria(
            promedio = promedio,
            colorRelleno = c.resaltador,
            colorPista = tinta.copy(alpha = 0.18f),
            colorMarca = tinta,
        )
        Row(Modifier.fillMaxWidth()) {
            Text(reglas.escala.minima, style = MaterialTheme.typography.labelMedium.merge(EstiloNumero), color = tinta.copy(alpha = 0.6f))
            Spacer(Modifier.weight(1f))
            Text(
                "Aprobatoria ${DecimalParser.formatear(reglas.aprobatoriaMil)}",
                style = MaterialTheme.typography.labelMedium.merge(EstiloNumero),
                color = tinta.copy(alpha = 0.85f),
            )
            Spacer(Modifier.weight(1f))
            Text(reglas.escala.maxima, style = MaterialTheme.typography.labelMedium.merge(EstiloNumero), color = tinta.copy(alpha = 0.6f))
        }
        if (pie != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(pie.icono, null, tint = tinta.copy(alpha = 0.7f), modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(pie.texto, style = MaterialTheme.typography.bodySmall, color = tinta.copy(alpha = 0.7f))
            }
        }
    }
}

/** Cuadro tonal con un ícono (reemplaza a los emojis). */
@Composable
fun IconoCuadro(
    icono: ImageVector,
    modifier: Modifier = Modifier,
    fondo: Color = MaterialTheme.colorScheme.primaryContainer,
    color: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    tamano: Dp = 44.dp,
    forma: RoundedCornerShape = RoundedCornerShape(14.dp),
) {
    Box(modifier.size(tamano).background(fondo, forma), contentAlignment = Alignment.Center) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(tamano * 0.5f))
    }
}

/** Rótulo en versalitas para encabezar secciones. */
@Composable
fun Rotulo(texto: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Text(texto.uppercase(), style = MaterialTheme.typography.labelSmall, color = color, modifier = modifier)
}

@Composable
fun AdvertenciaBanner(mensajes: List<String>, modifier: Modifier = Modifier) {
    if (mensajes.isEmpty()) return
    val c = LocalColoresEstado.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(c.advertenciaFondo, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(Icons.Rounded.ErrorOutline, contentDescription = "Advertencia", tint = c.advertenciaTexto)
        Spacer(Modifier.width(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
    icono: ImageVector? = null,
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
        leadingIcon = icono?.let { { Icon(it, contentDescription = null) } },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        shape = FormaCampo,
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
    icono: ImageVector? = null,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { if (it.length <= 60) onCambio(it) },
        label = { Text(etiqueta) },
        leadingIcon = icono?.let { { Icon(it, contentDescription = null) } },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        shape = FormaCampo,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        modifier = modifier.fillMaxWidth(),
    )
}

/** Confirmación de una acción. [destructiva]: el ícono y el botón van en rojo. */
@Composable
fun DialogoConfirmar(
    titulo: String,
    mensaje: String,
    textoConfirmar: String = "Eliminar",
    icono: ImageVector = Icons.Outlined.DeleteOutline,
    destructiva: Boolean = true,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
) {
    val esquema = MaterialTheme.colorScheme
    val color = if (destructiva) LocalColoresEstado.current.desaprobado else esquema.primary
    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = esquema.surfaceContainerLow,
        icon = { IconoCuadro(icono, fondo = color.copy(alpha = 0.14f), color = color, tamano = 56.dp) },
        title = { Text(titulo, textAlign = TextAlign.Center) },
        text = { Text(mensaje, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = esquema.surfaceContainerLowest),
            ) { Text(textoConfirmar) }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } },
    )
}

/** Qué pasa al eliminar desde un formulario. */
enum class AvisoEliminar(val titulo: String, val mensaje: String, val boton: String) {
    Definitivo("¿Eliminar?", "Se borrará también todo lo que contiene. Esta acción no se puede deshacer.", "Eliminar"),
    Papelera("¿Mover a la papelera?", "Dejará de contar en el promedio. Podrás restaurarla desde la papelera del curso.", "Mover"),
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
    avisoEliminar: AvisoEliminar = AvisoEliminar.Definitivo,
    icono: ImageVector? = null,
    subtitulo: String? = null,
    contenido: @Composable () -> Unit,
) {
    var confirmar by remember { mutableStateOf(false) }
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
                if (icono != null) {
                    IconoCuadro(icono)
                    Spacer(Modifier.width(14.dp))
                }
                Column {
                    Text(titulo, style = MaterialTheme.typography.titleLarge)
                    if (subtitulo != null) {
                        Text(
                            subtitulo,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            contenido()
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onEliminar != null) {
                    TextButton(onClick = { confirmar = true }) {
                        Icon(Icons.Outlined.DeleteOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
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
            titulo = avisoEliminar.titulo,
            mensaje = avisoEliminar.mensaje,
            textoConfirmar = avisoEliminar.boton,
            onConfirmar = { confirmar = false; onEliminar() },
            onCancelar = { confirmar = false },
        )
    }
}

@Composable
fun Tarjeta(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, contenido: @Composable () -> Unit) {
    val colores = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    val borde = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val elevacion = CardDefaults.cardElevation(defaultElevation = 0.dp)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = FormaTarjeta, colors = colores, border = borde, elevation = elevacion) {
            contenido()
        }
    } else {
        Card(modifier = modifier.fillMaxWidth(), shape = FormaTarjeta, colors = colores, border = borde, elevation = elevacion) {
            contenido()
        }
    }
}

@Composable
fun CursoCard(nombre: String, promedio: BigDecimal, estado: Estado, onClick: () -> Unit) {
    Tarjeta(onClick = onClick) {
        Row(
            Modifier.padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnilloPromedio(promedio, estado, tamano = 68.dp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    nombre,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                EstadoBadge(estado)
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun EstadoVacio(
    titulo: String,
    modifier: Modifier = Modifier,
    icono: ImageVector = Icons.AutoMirrored.Outlined.MenuBook,
    descripcion: String? = null,
    accion: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconoCuadro(icono, tamano = 88.dp, forma = RoundedCornerShape(28.dp))
        Text(
            titulo,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        if (descripcion != null) {
            Text(
                descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        accion?.invoke()
    }
}

/** Mensaje de error de un texto decimal (null si está vacío o es válido). */
fun errorDecimal(texto: String, parse: (String) -> DecimalParser.Resultado): String? =
    if (texto.isBlank()) null else (parse(texto) as? DecimalParser.Resultado.Error)?.mensaje

fun valorDecimal(texto: String, parse: (String) -> DecimalParser.Resultado): Long? =
    (parse(texto) as? DecimalParser.Resultado.Ok)?.milesimas
