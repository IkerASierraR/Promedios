package com.promedio.app.ui.pantallas

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.promedio.app.data.repo.UnidadImportada
import com.promedio.app.data.repo.mismoNombre
import com.promedio.app.domain.DecimalParser
import com.promedio.app.ui.BorradorFoto
import com.promedio.app.ui.EvalBorrador
import com.promedio.app.ui.UnidadBorrador
import com.promedio.app.ui.componentes.AdvertenciaBanner
import com.promedio.app.ui.componentes.DialogoConfirmar
import com.promedio.app.ui.componentes.IconoCuadro
import com.promedio.app.ui.componentes.Tarjeta
import com.promedio.app.ui.componentes.valorDecimal
import com.promedio.app.ui.theme.EstiloNumero
import com.promedio.app.ui.theme.LocalColoresEstado

/** Lo que se va a quitar, a la espera de que el usuario lo confirme. */
private class PorEliminar(val titulo: String, val mensaje: String, val accion: () -> Unit)

/** Revisión de lo leído: todo se puede corregir y nada se guarda hasta tocar "Guardar". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevisionFotoScreen(
    borrador: BorradorFoto,
    existentes: List<String>,
    onGuardar: (List<UnidadImportada>) -> Unit,
    onCerrar: () -> Unit,
) {
    var confirmarSalir by rememberSaveable { mutableStateOf(false) }
    var porEliminar by remember { mutableStateOf<PorEliminar?>(null) }
    BackHandler { confirmarSalir = true }
    val listo = borrador.listo()
    val repetidas = borrador.unidades.map { it.nombre }.filter { n -> existentes.any { it.mismoNombre(n) } }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Revisa lo leído", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { confirmarSalir = true }) { Icon(Icons.Filled.Close, "Descartar") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = { BarraGuardar(borrador.unidades.size, listo != null) { listo?.let(onGuardar) } },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "resumen") { ResumenFoto(borrador) }
            if (repetidas.isNotEmpty()) {
                item(key = "repetidas") {
                    AdvertenciaBanner(
                        listOf("Ya tienes ${enumerar(repetidas)}. Al guardar, sus evaluaciones se reemplazarán por las de la foto."),
                    )
                }
            }
            items(borrador.unidades, key = { it.nombre }) { u ->
                UnidadRevision(
                    u,
                    Modifier.animateItem(),
                    onQuitar = {
                        val n = u.evaluaciones.size
                        porEliminar = PorEliminar(
                            titulo = "¿Eliminar ${u.nombre}?",
                            mensaje = if (n == 1) "Se quitará de la lista junto con su evaluación."
                            else "Se quitará de la lista junto con sus $n evaluaciones.",
                        ) { borrador.unidades.remove(u) }
                    },
                    onQuitarEval = { e ->
                        val nota = if (e.nota.isBlank()) "sin nota" else "nota ${e.nota}"
                        porEliminar = PorEliminar(
                            titulo = "¿Eliminar evaluación?",
                            mensaje = "\"${e.nombre}\" (${e.porcentaje}%, $nota) se quitará de ${u.nombre} y cambiará su promedio.",
                        ) { u.evaluaciones.remove(e) }
                    },
                )
            }
        }
    }
    porEliminar?.let { p ->
        DialogoEliminar(p, onConfirmar = { p.accion(); porEliminar = null }, onCancelar = { porEliminar = null })
    }
    if (confirmarSalir) {
        DialogoConfirmar(
            titulo = "¿Descartar la lectura?",
            mensaje = "No se guardará nada de esta foto.",
            textoConfirmar = "Descartar",
            onConfirmar = { confirmarSalir = false; onCerrar() },
            onCancelar = { confirmarSalir = false },
        )
    }
}

private fun enumerar(nombres: List<String>): String =
    if (nombres.size == 1) nombres.single() else nombres.dropLast(1).joinToString(", ") + " y " + nombres.last()

@Composable
private fun BarraGuardar(cantidad: Int, listo: Boolean, onGuardar: () -> Unit) {
    Column(
        Modifier
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        if (!listo) {
            Text(
                if (cantidad == 0) "No queda ninguna unidad." else "Completa los campos marcados en rojo.",
                style = MaterialTheme.typography.bodySmall,
                color = LocalColoresEstado.current.desaprobado,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        Button(
            onClick = onGuardar,
            enabled = listo,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
        ) {
            Text(
                if (cantidad == 1) "Guardar 1 unidad" else "Guardar $cantidad unidades",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

/** Franja compacta: el promedio, que cambia mientras se corrige, y si cuadra con la foto. */
@Composable
private fun ResumenFoto(borrador: BorradorFoto) {
    val c = LocalColoresEstado.current
    val malas = borrador.unidades.filter { it.coincide() == false }
    val comprobadas = borrador.unidades.count { it.coincide() == true }
    val texto = when {
        malas.isNotEmpty() -> "Revisa ${enumerar(malas.map { it.nombre })}: no cuadra con la foto"
        comprobadas > 0 && comprobadas == borrador.unidades.size -> "Todo cuadra con los promedios de la foto"
        else -> "Compara con tu foto y toca un dato para corregirlo"
    }
    val color = if (malas.isEmpty()) c.sobreTinta else c.resaltador
    Row(
        Modifier
            .fillMaxWidth()
            .background(c.tinta, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            borrador.promedio()?.let { DecimalParser.formatearTruncado(it) } ?: "—",
            style = EstiloNumero.copy(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold),
            color = c.sobreTinta,
        )
        Spacer(Modifier.width(14.dp))
        Icon(
            if (malas.isEmpty()) Icons.Filled.CheckCircle else Icons.Rounded.ErrorOutline, null,
            tint = color, modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(texto, style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.sp), color = color)
    }
}

private val AnchoNumero = 56.dp
private val AnchoQuitar = 36.dp

@Composable
private fun UnidadRevision(
    u: UnidadBorrador,
    modifier: Modifier,
    onQuitar: () -> Unit,
    onQuitarEval: (EvalBorrador) -> Unit,
) {
    val esquema = MaterialTheme.colorScheme
    Tarjeta(modifier) {
        Column(Modifier.animateContentSize()) {
            CabeceraUnidad(u, onQuitar)
            if (u.evaluaciones.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val estilo = MaterialTheme.typography.labelMedium
                    Text("Evaluación", Modifier.weight(1f), style = estilo, color = esquema.onSurfaceVariant)
                    Text("Peso %", Modifier.width(AnchoNumero), style = estilo, color = esquema.onSurfaceVariant, textAlign = TextAlign.Center)
                    Text("Nota", Modifier.width(AnchoNumero), style = estilo, color = esquema.onSurfaceVariant, textAlign = TextAlign.Center)
                    Spacer(Modifier.width(AnchoQuitar))
                }
            }
            u.evaluaciones.forEachIndexed { i, e ->
                if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = esquema.outlineVariant)
                EvalRevision(e) { onQuitarEval(e) }
            }
            Spacer(Modifier.height(8.dp))
            Comprobacion(u)
        }
    }
}

/** Franja de color con el promedio de la unidad como sello, igual que en el curso. */
@Composable
private fun CabeceraUnidad(u: UnidadBorrador, onQuitar: () -> Unit) {
    val esquema = MaterialTheme.colorScheme
    val c = LocalColoresEstado.current
    Row(
        Modifier
            .fillMaxWidth()
            .background(esquema.primaryContainer)
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(52.dp).background(esquema.primary, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                u.promedio()?.let { DecimalParser.formatearTruncado(it) } ?: "—",
                style = EstiloNumero.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                color = esquema.onPrimary,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(u.nombre, style = MaterialTheme.typography.titleMedium, color = esquema.onPrimaryContainer)
            Text(
                if (u.evaluaciones.size == 1) "1 evaluación" else "${u.evaluaciones.size} evaluaciones",
                style = MaterialTheme.typography.bodySmall,
                color = esquema.onPrimaryContainer.copy(alpha = 0.75f),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CampoNumero(
                u.porcentaje, { u.porcentaje = it }, "Porcentaje de ${u.nombre} en el curso",
                error = valorDecimal(u.porcentaje, DecimalParser::parsearPorcentaje) == null,
                fondo = esquema.surfaceContainerLow,
                color = esquema.onSurface,
            )
            Text(
                "% curso",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                color = esquema.onPrimaryContainer.copy(alpha = 0.75f),
                modifier = Modifier.padding(top = 3.dp),
            )
        }
        Spacer(Modifier.width(6.dp))
        BotonQuitar("Eliminar ${u.nombre}", c.desaprobado, onQuitar, fondo = esquema.surfaceContainerLow)
    }
}

@Composable
private fun EvalRevision(e: EvalBorrador, onQuitar: () -> Unit) {
    val esquema = MaterialTheme.colorScheme
    val c = LocalColoresEstado.current
    Row(
        Modifier.fillMaxWidth().padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CampoCompacto(
            e.nombre, { if (it.length <= 60) e.nombre = it }, "Nombre de la evaluación",
            error = e.nombre.isBlank(),
            estilo = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 19.sp, letterSpacing = 0.sp),
            fondo = Color.Transparent,
            color = esquema.onSurface,
            lineas = 3,
            modifier = Modifier.weight(1f),
        )
        CampoNumero(
            e.porcentaje, { e.porcentaje = it }, "Porcentaje de ${e.nombre}",
            error = !e.porcentajeValido(),
            fondo = esquema.surfaceContainerHigh,
            color = esquema.onSurfaceVariant,
        )
        val pendiente = e.nota.isBlank()
        CampoNumero(
            e.nota, { e.nota = it }, "Nota de ${e.nombre}",
            error = !e.notaValida(),
            fondo = if (pendiente) c.advertenciaFondo else esquema.primaryContainer,
            color = if (pendiente) c.advertenciaTexto else esquema.onPrimaryContainer,
            vacio = "—",
        )
        BotonQuitar("Eliminar ${e.nombre}", c.desaprobado, onQuitar)
    }
}

/** Compara el promedio calculado con el impreso en la foto: delata casi cualquier dígito mal leído. */
@Composable
private fun Comprobacion(u: UnidadBorrador) {
    val c = LocalColoresEstado.current
    val impreso = DecimalParser.formatear(u.promedioImpresoMil ?: return)
    val bien = u.coincide() ?: return
    val color = if (bien) c.aprobado else c.advertenciaTexto
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (bien) c.aprobado.copy(alpha = 0.12f) else c.advertenciaFondo)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (bien) Icons.Filled.CheckCircle else Icons.Rounded.ErrorOutline, null,
            tint = color, modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            if (bien) "Coincide con la foto: $impreso" else "La foto dice $impreso. Revisa las notas y los pesos.",
            style = MaterialTheme.typography.labelLarge,
            color = color,
        )
    }
}

@Composable
private fun DialogoEliminar(p: PorEliminar, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    val rojo = LocalColoresEstado.current.desaprobado
    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        icon = { IconoCuadro(Icons.Outlined.DeleteOutline, fondo = rojo.copy(alpha = 0.14f), color = rojo, tamano = 56.dp) },
        title = { Text(p.titulo, textAlign = TextAlign.Center) },
        text = { Text(p.mensaje, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                colors = ButtonDefaults.buttonColors(containerColor = rojo, contentColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            ) { Text("Eliminar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } },
    )
}

@Composable
private fun BotonQuitar(descripcion: String, color: Color, onClick: () -> Unit, fondo: Color = color.copy(alpha = 0.12f)) {
    Box(
        Modifier
            .size(width = AnchoQuitar, height = 48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(26.dp).background(fondo, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Close, descripcion, tint = color, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun CampoNumero(
    valor: String,
    onCambio: (String) -> Unit,
    descripcion: String,
    error: Boolean,
    fondo: Color,
    color: Color,
    vacio: String = "",
) {
    CampoCompacto(
        valor,
        { nuevo -> if (nuevo.length <= 5 && nuevo.all { it.isDigit() || it == '.' || it == ',' }) onCambio(nuevo) },
        descripcion,
        error = error,
        estilo = EstiloNumero.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
        fondo = fondo,
        color = color,
        numero = true,
        vacio = vacio,
        modifier = Modifier.width(AnchoNumero),
    )
}

/** Campo sin etiqueta para editar en el sitio: el borde solo aparece al tocarlo o si hay un error. */
@Composable
private fun CampoCompacto(
    valor: String,
    onCambio: (String) -> Unit,
    descripcion: String,
    error: Boolean,
    estilo: TextStyle,
    fondo: Color,
    color: Color,
    modifier: Modifier = Modifier,
    lineas: Int = 1,
    numero: Boolean = false,
    vacio: String = "",
) {
    val esquema = MaterialTheme.colorScheme
    val forma = RoundedCornerShape(12.dp)
    val interaccion = remember { MutableInteractionSource() }
    val enfocado by interaccion.collectIsFocusedAsState()
    val borde = when {
        error -> LocalColoresEstado.current.desaprobado
        enfocado -> esquema.primary
        else -> Color.Transparent
    }
    BasicTextField(
        value = valor,
        onValueChange = { onCambio(it.replace("\n", "")) },
        singleLine = lineas == 1,
        maxLines = lineas,
        textStyle = estilo.copy(color = color),
        cursorBrush = SolidColor(esquema.primary),
        interactionSource = interaccion,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numero) KeyboardType.Decimal else KeyboardType.Text,
            imeAction = ImeAction.Next,
        ),
        modifier = modifier.semantics { contentDescription = descripcion },
        decorationBox = { campo ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .background(if (enfocado) esquema.surfaceContainerLowest else fondo, forma)
                    .border(2.dp, borde, forma)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = if (numero) Alignment.Center else Alignment.CenterStart,
            ) {
                if (valor.isEmpty() && vacio.isNotEmpty() && !enfocado) Text(vacio, style = estilo, color = color)
                campo()
            }
        },
    )
}
