package com.promedio.app.ui.pantallas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Checkbox
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.promedio.app.domain.Curso
import com.promedio.app.domain.Evaluacion
import com.promedio.app.domain.Unidad
import com.promedio.app.domain.UnidadConEvaluaciones
import com.promedio.app.domain.aCalc
import com.promedio.app.domain.Advertencia
import com.promedio.app.domain.Calculadora
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.Estado
import com.promedio.app.ui.CursoViewModel
import com.promedio.app.ui.FotoEstado
import com.promedio.app.ui.LocalReglas
import com.promedio.app.ui.componentes.AdvertenciaBanner
import com.promedio.app.ui.componentes.AvisoEliminar
import com.promedio.app.ui.componentes.BottomSheetForm
import com.promedio.app.ui.componentes.CampoDecimal
import com.promedio.app.ui.componentes.CampoTexto
import com.promedio.app.ui.componentes.EstadoBadge
import com.promedio.app.ui.componentes.EstadoVacio
import com.promedio.app.ui.componentes.NotaChip
import com.promedio.app.ui.componentes.PromedioGrande
import com.promedio.app.ui.componentes.ReglaAprobatoria
import com.promedio.app.ui.componentes.Rotulo
import com.promedio.app.ui.componentes.Tarjeta
import com.promedio.app.ui.componentes.errorDecimal
import com.promedio.app.ui.componentes.valorDecimal
import com.promedio.app.ui.theme.EstiloNumero
import com.promedio.app.ui.theme.LocalColoresEstado
import java.math.BigDecimal

private sealed interface Form {
    data class CursoF(val curso: Curso) : Form
    data class UnidadF(val unidad: Unidad?) : Form
    data class EvalF(val unidadId: Long, val eval: Evaluacion?) : Form
}

/** 3.3 Detalle de curso. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CursoScreen(cursoId: Long, onEvolucion: () -> Unit, onVolver: () -> Unit) {
    val vm = hiltViewModel<CursoViewModel, CursoViewModel.Factory>(key = "curso-$cursoId") { it.crear(cursoId) }
    val carga by vm.ui.collectAsStateWithLifecycle()
    val detalle = carga.valor
    var form by remember { mutableStateOf<Form?>(null) }
    var necesito by rememberSaveable { mutableStateOf(false) }
    var papelera by rememberSaveable { mutableStateOf(false) }

    val existe = carga.cargando || detalle != null
    LaunchedEffect(existe) { if (!existe) onVolver() }

    val foto by vm.foto.collectAsStateWithLifecycle()
    var elegirFoto by rememberSaveable { mutableStateOf(false) }
    when (val f = foto) {
        is FotoEstado.Revisar -> {
            RevisionFotoScreen(
                borrador = f.borrador,
                existentes = detalle?.unidades.orEmpty().map { it.unidad.nombre },
                onGuardar = vm::guardarFoto,
                onCerrar = vm::descartarFoto,
            )
            return
        }
        FotoEstado.Leyendo -> LeyendoFotoDialogo()
        is FotoEstado.Fallo -> FalloFotoDialogo(
            f.mensaje,
            onReintentar = { vm.descartarFoto(); elegirFoto = true },
            onCerrar = vm::descartarFoto,
        )
        FotoEstado.Nada -> Unit
    }
    FotoSheet(
        visible = elegirFoto,
        uriParaCamara = vm::uriParaCamara,
        onFoto = vm::leerFoto,
        onCerrar = { elegirFoto = false },
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        detalle?.curso?.nombre ?: "",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
                },
                actions = {
                    IconButton(onClick = onEvolucion) { Icon(Icons.AutoMirrored.Outlined.ShowChart, "Ver evolución") }
                    if (detalle != null && !detalle.soloLectura) {
                        IconButton(onClick = { form = Form.CursoF(detalle.curso) }) { Icon(Icons.Outlined.Edit, "Editar curso") }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            if (detalle != null && !detalle.soloLectura) {
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExtendedFloatingActionButton(
                        onClick = { elegirFoto = true },
                        icon = { Icon(Icons.Outlined.PhotoCamera, null) },
                        text = { Text("Foto") },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    ExtendedFloatingActionButton(
                        onClick = { form = Form.UnidadF(null) },
                        icon = { Icon(Icons.Filled.Add, null) },
                        text = { Text("Agregar unidad") },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            val ui = detalle
            if (ui == null) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
                return@Box
            }
            val conAdvertencia = ui.advertencias.filterIsInstance<Advertencia.PorcentajesEvaluaciones>().map { it.unidadId }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 172.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    EncabezadoCurso(ui.promedio, ui.estado, ui.soloLectura)
                }
                if (ui.tienePendientes) {
                    item { BotonNecesito { necesito = true } }
                }
                if (ui.advertencias.isNotEmpty()) item { AdvertenciaBanner(ui.advertencias.map { it.mensaje() }) }
                if (ui.unidades.isEmpty()) {
                    item {
                        EstadoVacio(
                            "Sin unidades todavía",
                            icono = Icons.Outlined.Layers,
                            descripcion = "Sube una foto de tu tabla de notas o agrega la primera unidad con su porcentaje.",
                        )
                    }
                } else {
                    item {
                        val suma = ui.unidades.sumOf { it.unidad.porcentajeMil }
                        Row(
                            Modifier.fillMaxWidth().padding(top = 8.dp, start = 4.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Rotulo("Unidades · ${ui.unidades.size}", Modifier.weight(1f))
                            Rotulo("${DecimalParser.formatearCorto(suma)}% del curso")
                        }
                    }
                }
                items(ui.unidades, key = { it.unidad.id }) { u ->
                    UnidadCard(
                        u = u,
                        promedio = ui.promedios.getValue(u.unidad.id),
                        advertencia = u.unidad.id in conAdvertencia,
                        soloLectura = ui.soloLectura,
                        onEditarUnidad = { form = Form.UnidadF(u.unidad) },
                        onAgregarEval = { form = Form.EvalF(u.unidad.id, null) },
                        onEditarEval = { form = Form.EvalF(u.unidad.id, it) },
                    )
                }
                if (ui.papelera.cantidad > 0 && !ui.soloLectura) {
                    item(key = "papelera") { BotonPapelera(ui.papelera.cantidad) { papelera = true } }
                }
            }
        }
    }

    when (val f = form) {
        null -> Unit
        is Form.CursoF -> FormCurso(
            curso = f.curso,
            onGuardar = { vm.renombrarCurso(f.curso, it); form = null },
            onEliminar = { vm.eliminarCurso(f.curso); form = null },
            onCerrar = { form = null },
        )
        is Form.UnidadF -> FormUnidad(
            unidad = f.unidad,
            nombreSugerido = vm.nombreSugerido(),
            // La unidad más reciente que tenga evaluaciones sirve de plantilla.
            plantilla = if (f.unidad == null) detalle?.unidades?.lastOrNull { it.evaluaciones.isNotEmpty() } else null,
            onGuardar = { nombre, pct, copia ->
                vm.guardarUnidad(f.unidad, nombre, pct, copia)
                form = null
            },
            onEliminar = f.unidad?.let { u -> { vm.enviarAPapelera(u); form = null } },
            onCerrar = { form = null },
        )
        is Form.EvalF -> FormEvaluacion(
            eval = f.eval,
            onGuardar = { nombre, pct, nota -> vm.guardarEvaluacion(f.unidadId, f.eval, nombre, pct, nota); form = null },
            onEliminar = f.eval?.let { e -> { vm.enviarAPapelera(e); form = null } },
            onCerrar = { form = null },
        )
    }

    if (papelera && detalle != null) {
        PapeleraSheet(
            papelera = detalle.papelera,
            onRestaurarUnidad = { vm.restaurar(it) },
            onRestaurarEvaluacion = { vm.restaurar(it) },
            onEliminarUnidad = { vm.eliminarDefinitivamente(it) },
            onEliminarEvaluacion = { vm.eliminarDefinitivamente(it) },
            onVaciar = { vm.vaciarPapelera() },
            onCerrar = { papelera = false },
        )
    }
    if (necesito && detalle != null && detalle.tienePendientes) {
        NecesitoSheet(curso = detalle.calc, calcular = vm::notaNecesaria, onCerrar = { necesito = false })
    }
}

/** Bloque protagonista: promedio grande sobre tinta y regla de la escala con la marca aprobatoria. */
@Composable
private fun EncabezadoCurso(promedio: BigDecimal, estado: Estado, soloLectura: Boolean) {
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
            Rotulo("Promedio del curso", Modifier.weight(1f), color = tinta.copy(alpha = 0.72f))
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
        if (soloLectura) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lock, null, tint = tinta.copy(alpha = 0.7f), modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ciclo cerrado · solo lectura", style = MaterialTheme.typography.bodySmall, color = tinta.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
private fun BotonNecesito(onClick: () -> Unit) {
    val c = LocalColoresEstado.current
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = c.resaltador, contentColor = c.sobreResaltador),
    ) {
        Icon(Icons.Filled.Calculate, null)
        Spacer(Modifier.width(10.dp))
        Text("¿Cuánto necesito?", style = MaterialTheme.typography.titleMedium)
    }
}

/** UnidadCard expandible con sus EvaluacionRow. */
@Composable
private fun UnidadCard(
    u: UnidadConEvaluaciones,
    promedio: BigDecimal,
    advertencia: Boolean,
    soloLectura: Boolean,
    onEditarUnidad: () -> Unit,
    onAgregarEval: () -> Unit,
    onEditarEval: (Evaluacion) -> Unit,
) {
    var expandida by rememberSaveable(u.unidad.id) { mutableStateOf(true) }
    val giro by animateFloatAsState(if (expandida) 180f else 0f, label = "giro")
    val esquema = MaterialTheme.colorScheme
    Tarjeta {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { expandida = !expandida }
                    .padding(start = 14.dp, end = 4.dp, top = 14.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Nota (promedio) de la unidad como sello.
                Box(
                    Modifier.size(56.dp).background(esquema.primaryContainer, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        DecimalParser.formatearTruncado(promedio),
                        style = EstiloNumero.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                        color = esquema.onPrimaryContainer,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            u.unidad.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (advertencia) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Rounded.ErrorOutline, "Porcentajes no suman 100",
                                tint = LocalColoresEstado.current.advertenciaTexto,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Text(
                        "${DecimalParser.formatearCorto(u.unidad.porcentajeMil)}% del curso · " +
                            if (u.evaluaciones.size == 1) "1 evaluación" else "${u.evaluaciones.size} evaluaciones",
                        style = MaterialTheme.typography.bodyMedium.merge(EstiloNumero),
                        color = esquema.onSurfaceVariant,
                    )
                }
                if (!soloLectura) {
                    IconButton(onClick = onEditarUnidad) {
                        Icon(Icons.Outlined.Edit, "Editar unidad", tint = esquema.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    }
                }
                Icon(
                    Icons.Filled.ExpandMore,
                    contentDescription = if (expandida) "Contraer" else "Expandir",
                    tint = esquema.onSurfaceVariant,
                    modifier = Modifier.padding(end = 8.dp).rotate(giro),
                )
            }
            AnimatedVisibility(expandida) {
                Column {
                    u.evaluaciones.forEach { e ->
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = esquema.outlineVariant)
                        EvaluacionRow(e, enabled = !soloLectura) { onEditarEval(e) }
                    }
                    if (u.evaluaciones.isEmpty()) {
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = esquema.outlineVariant)
                        Text(
                            "Sin evaluaciones",
                            style = MaterialTheme.typography.bodyMedium,
                            color = esquema.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                    if (!soloLectura) {
                        TextButton(
                            onClick = onAgregarEval,
                            modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 6.dp),
                        ) {
                            Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Agregar evaluación")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EvaluacionRow(e: Evaluacion, enabled: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.AutoMirrored.Outlined.Assignment,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(e.nombre, style = MaterialTheme.typography.bodyLarge)
            Text(
                "${DecimalParser.formatearCorto(e.porcentajeMil)}% de la unidad",
                style = MaterialTheme.typography.bodySmall.merge(EstiloNumero),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        NotaChip(e.notaMil)
    }
}

// ---------------- Formularios (3.5) ----------------

@Composable
private fun FormCurso(curso: Curso, onGuardar: (String) -> Unit, onEliminar: () -> Unit, onCerrar: () -> Unit) {
    var nombre by remember { mutableStateOf(curso.nombre) }
    BottomSheetForm(
        titulo = "Editar curso",
        icono = Icons.Outlined.EditNote,
        puedeGuardar = nombre.isNotBlank(),
        onGuardar = { onGuardar(nombre) },
        onCerrar = onCerrar,
        onEliminar = onEliminar,
    ) {
        CampoTexto(nombre, { nombre = it }, "Nombre del curso")
    }
}

/**
 * Unidad nueva: solo se pide el porcentaje; el nombre se asigna solo ("Unidad N").
 * Al editar se puede cambiar el nombre y el porcentaje.
 */
@Composable
private fun FormUnidad(
    unidad: Unidad?,
    nombreSugerido: String,
    plantilla: UnidadConEvaluaciones?,
    onGuardar: (String, Long, List<Evaluacion>) -> Unit,
    onEliminar: (() -> Unit)?,
    onCerrar: () -> Unit,
) {
    val nueva = unidad == null
    var nombre by remember { mutableStateOf(unidad?.nombre ?: nombreSugerido) }
    var pct by remember { mutableStateOf(unidad?.porcentajeMil?.let { DecimalParser.formatearCorto(it) } ?: "") }
    var copiar by remember { mutableStateOf(false) }
    val pctMil = valorDecimal(pct, DecimalParser::parsearPorcentaje)
    BottomSheetForm(
        titulo = if (nueva) nombreSugerido else "Editar unidad",
        subtitulo = if (nueva) "Nueva unidad · indica cuánto pesa en el curso" else null,
        icono = Icons.Outlined.Layers,
        puedeGuardar = nombre.isNotBlank() && pctMil != null,
        onGuardar = {
            pctMil?.let {
                val copia = if (nueva && copiar && plantilla != null) plantilla.evaluaciones else emptyList()
                onGuardar(if (nueva) nombreSugerido else nombre, it, copia)
            }
        },
        onCerrar = onCerrar,
        onEliminar = onEliminar,
        avisoEliminar = AvisoEliminar.Papelera,
    ) {
        if (!nueva) CampoTexto(nombre, { nombre = it }, "Nombre de la unidad")
        CampoDecimal(
            pct, { pct = it }, "% sobre el curso",
            sufijo = "%",
            icono = Icons.Outlined.Percent,
            error = errorDecimal(pct, DecimalParser::parsearPorcentaje),
            imeAction = if (nueva) androidx.compose.ui.text.input.ImeAction.Done else androidx.compose.ui.text.input.ImeAction.Next,
        )
        if (nueva && plantilla != null) {
            OpcionCopiarEvaluaciones(plantilla, copiar) { copiar = it }
        }
    }
}

/**
 * Opción para crear la unidad con las mismas evaluaciones (nombre y % interno) que [plantilla].
 * Las notas no se copian: quedan pendientes.
 */
@Composable
private fun OpcionCopiarEvaluaciones(plantilla: UnidadConEvaluaciones, marcada: Boolean, onCambio: (Boolean) -> Unit) {
    val esquema = MaterialTheme.colorScheme
    val evals = plantilla.evaluaciones.sortedWith(compareBy({ it.orden }, { it.id }))
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (marcada) esquema.primaryContainer else esquema.surfaceContainerHigh)
            .toggleable(value = marcada, role = Role.Checkbox, onValueChange = onCambio)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.ContentCopy, null,
            tint = if (marcada) esquema.onPrimaryContainer else esquema.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Mismas evaluaciones que ${plantilla.unidad.nombre}",
                style = MaterialTheme.typography.titleSmall,
                color = if (marcada) esquema.onPrimaryContainer else esquema.onSurface,
            )
            Text(
                evals.joinToString(" · ") { "${it.nombre} ${DecimalParser.formatearCorto(it.porcentajeMil)}%" },
                style = MaterialTheme.typography.bodySmall.merge(EstiloNumero),
                color = if (marcada) esquema.onPrimaryContainer else esquema.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Checkbox(checked = marcada, onCheckedChange = null)
    }
}

@Composable
private fun FormEvaluacion(
    eval: Evaluacion?,
    onGuardar: (String, Long, Long?) -> Unit,
    onEliminar: (() -> Unit)?,
    onCerrar: () -> Unit,
) {
    var nombre by remember { mutableStateOf(eval?.nombre ?: "") }
    var pct by remember { mutableStateOf(eval?.porcentajeMil?.let { DecimalParser.formatearCorto(it) } ?: "") }
    var nota by remember { mutableStateOf(eval?.notaMil?.let { DecimalParser.formatearCorto(it) } ?: "") }
    val pctMil = valorDecimal(pct, DecimalParser::parsearPorcentaje)
    val escala = LocalReglas.current.escala
    val parsearNota = { t: String -> DecimalParser.parsearNota(t, escala) }
    val notaMil = valorDecimal(nota, parsearNota)
    val notaValida = nota.isBlank() || notaMil != null
    BottomSheetForm(
        titulo = if (eval == null) "Nueva evaluación" else "Editar evaluación",
        icono = Icons.AutoMirrored.Outlined.Assignment,
        puedeGuardar = nombre.isNotBlank() && pctMil != null && notaValida,
        onGuardar = {
            if (pctMil != null) {
                onGuardar(nombre, pctMil, notaMil)
            }
        },
        onCerrar = onCerrar,
        onEliminar = onEliminar,
        avisoEliminar = AvisoEliminar.Papelera,
    ) {
        CampoTexto(nombre, { nombre = it }, "Nombre (ej. Examen parcial)")
        CampoDecimal(
            pct, { pct = it }, "% sobre la unidad",
            sufijo = "%",
            icono = Icons.Outlined.Percent,
            error = errorDecimal(pct, DecimalParser::parsearPorcentaje),
        )
        CampoDecimal(
            nota, { nota = it }, "Nota de ${escala.minima} a ${escala.maxima} (vacío = pendiente)",
            placeholder = "—",
            icono = Icons.Outlined.Grade,
            error = errorDecimal(nota, parsearNota),
        )
    }
}
