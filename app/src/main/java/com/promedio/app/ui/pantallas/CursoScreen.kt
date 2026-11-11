package com.promedio.app.ui.pantallas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.promedio.app.data.db.Curso
import com.promedio.app.data.db.Evaluacion
import com.promedio.app.data.db.Unidad
import com.promedio.app.data.db.UnidadConEvaluaciones
import com.promedio.app.data.repo.aCalc
import com.promedio.app.domain.Calculadora
import com.promedio.app.domain.DecimalParser
import com.promedio.app.ui.CursoViewModel
import com.promedio.app.ui.componentes.AdvertenciaBanner
import com.promedio.app.ui.componentes.BottomSheetForm
import com.promedio.app.ui.componentes.CampoDecimal
import com.promedio.app.ui.componentes.CampoTexto
import com.promedio.app.ui.componentes.EstadoBadge
import com.promedio.app.ui.componentes.EstadoVacio
import com.promedio.app.ui.componentes.NotaChip
import com.promedio.app.ui.componentes.PromedioGrande
import com.promedio.app.ui.componentes.Tarjeta
import com.promedio.app.ui.componentes.errorDecimal
import com.promedio.app.ui.componentes.valorDecimal
import com.promedio.app.ui.container
import com.promedio.app.ui.theme.EstiloNumero
import com.promedio.app.ui.theme.LocalColoresEstado

private sealed interface Form {
    data class CursoF(val curso: Curso) : Form
    data class UnidadF(val unidad: Unidad?) : Form
    data class EvalF(val unidadId: Long, val eval: Evaluacion?) : Form
}

/** 3.3 Detalle de curso. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CursoScreen(cursoId: Long, onVolver: () -> Unit) {
    val c = container()
    val vm: CursoViewModel = viewModel(key = "curso-$cursoId", factory = CursoViewModel.factory(c, cursoId))
    val ui by vm.ui.collectAsStateWithLifecycle()
    var form by remember { mutableStateOf<Form?>(null) }
    var necesito by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(ui.existe) { if (!ui.existe) onVolver() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(ui.curso?.nombre ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
                },
                actions = {
                    val curso = ui.curso
                    if (curso != null && !ui.soloLectura) {
                        IconButton(onClick = { form = Form.CursoF(curso) }) { Icon(Icons.Filled.Edit, "Editar curso") }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            if (!ui.soloLectura && ui.curso != null) {
                ExtendedFloatingActionButton(
                    onClick = { form = Form.UnidadF(null) },
                    icon = { Icon(Icons.Filled.Add, null) },
                    text = { Text("Agregar unidad") },
                )
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (ui.cargando || ui.curso == null) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
                return@Box
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PromedioGrande(ui.promedio)
                            Spacer(Modifier.width(12.dp))
                            EstadoBadge(ui.estado)
                        }
                        Text(
                            "Aprobatoria: ${DecimalParser.formatear(ui.aprobatoriaMil)}",
                            style = MaterialTheme.typography.bodyMedium.merge(EstiloNumero),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (ui.soloLectura) {
                            Text(
                                "Ciclo cerrado · solo lectura",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                if (ui.advertencias.isNotEmpty()) item { AdvertenciaBanner(ui.advertencias) }
                if (ui.tienePendientes) {
                    item {
                        Button(onClick = { necesito = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("¿Cuánto necesito?")
                        }
                    }
                }
                if (ui.unidades.isEmpty()) {
                    item { EstadoVacio("Agrega la primera unidad y su porcentaje") }
                }
                items(ui.unidades, key = { it.unidad.id }) { u ->
                    UnidadCard(
                        u = u,
                        advertencia = u.unidad.id in ui.unidadesConAdvertencia,
                        soloLectura = ui.soloLectura,
                        onEditarUnidad = { form = Form.UnidadF(u.unidad) },
                        onAgregarEval = { form = Form.EvalF(u.unidad.id, null) },
                        onEditarEval = { form = Form.EvalF(u.unidad.id, it) },
                    )
                }
            }
        }
    }

    val curso = ui.curso
    when (val f = form) {
        null -> Unit
        is Form.CursoF -> FormCurso(
            curso = f.curso,
            onGuardar = { vm.renombrarCurso(f.curso, it); form = null },
            onEliminar = { vm.eliminarCurso(f.curso); form = null },
            onCerrar = { form = null },
        )
        is Form.UnidadF -> if (curso != null) FormUnidad(
            unidad = f.unidad,
            onGuardar = { nombre, pct -> vm.guardarUnidad(curso.id, f.unidad, nombre, pct); form = null },
            onEliminar = f.unidad?.let { u -> { vm.eliminarUnidad(u); form = null } },
            onCerrar = { form = null },
        )
        is Form.EvalF -> FormEvaluacion(
            eval = f.eval,
            onGuardar = { nombre, pct, nota -> vm.guardarEvaluacion(f.unidadId, f.eval, nombre, pct, nota); form = null },
            onEliminar = f.eval?.let { e -> { vm.eliminarEvaluacion(e); form = null } },
            onCerrar = { form = null },
        )
    }

    val calc = ui.calc
    if (necesito && calc != null && ui.tienePendientes) {
        NecesitoSheet(curso = calc, aprobatoriaMil = ui.aprobatoriaMil, onCerrar = { necesito = false })
    }
}

/** UnidadCard expandible con sus EvaluacionRow. */
@Composable
private fun UnidadCard(
    u: UnidadConEvaluaciones,
    advertencia: Boolean,
    soloLectura: Boolean,
    onEditarUnidad: () -> Unit,
    onAgregarEval: () -> Unit,
    onEditarEval: (Evaluacion) -> Unit,
) {
    var expandida by rememberSaveable(u.unidad.id) { mutableStateOf(true) }
    val promedio = Calculadora.promedioUnidad(u.evaluaciones.map { it.aCalc() })
    Tarjeta {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { expandida = !expandida }
                    .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(u.unidad.nombre, style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${DecimalParser.formatearCorto(u.unidad.porcentajeMil)}% del curso · Promedio ${DecimalParser.formatearTruncado(promedio)}",
                            style = MaterialTheme.typography.bodyMedium.merge(EstiloNumero),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (advertencia) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Filled.Warning, "Porcentajes no suman 100",
                                tint = LocalColoresEstado.current.advertenciaTexto,
                                modifier = Modifier.padding(start = 2.dp),
                            )
                        }
                    }
                }
                if (!soloLectura) {
                    IconButton(onClick = onEditarUnidad) { Icon(Icons.Filled.Edit, "Editar unidad") }
                }
                Icon(
                    if (expandida) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expandida) "Contraer" else "Expandir",
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
            AnimatedVisibility(expandida) {
                Column {
                    u.evaluaciones.forEach { e ->
                        HorizontalDivider()
                        EvaluacionRow(e, enabled = !soloLectura) { onEditarEval(e) }
                    }
                    if (u.evaluaciones.isEmpty()) {
                        HorizontalDivider()
                        Text(
                            "Sin evaluaciones",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                    if (!soloLectura) {
                        HorizontalDivider()
                        TextButton(onClick = onAgregarEval, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Icon(Icons.Filled.Add, null)
                            Spacer(Modifier.width(4.dp))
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
        Column(Modifier.weight(1f)) {
            Text(e.nombre, style = MaterialTheme.typography.bodyLarge)
            Text(
                "${DecimalParser.formatearCorto(e.porcentajeMil)}% de la unidad",
                style = MaterialTheme.typography.bodySmall,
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
        puedeGuardar = nombre.isNotBlank(),
        onGuardar = { onGuardar(nombre) },
        onCerrar = onCerrar,
        onEliminar = onEliminar,
    ) {
        CampoTexto(nombre, { nombre = it }, "Nombre del curso")
    }
}

@Composable
private fun FormUnidad(
    unidad: Unidad?,
    onGuardar: (String, Long) -> Unit,
    onEliminar: (() -> Unit)?,
    onCerrar: () -> Unit,
) {
    var nombre by remember { mutableStateOf(unidad?.nombre ?: "") }
    var pct by remember { mutableStateOf(unidad?.porcentajeMil?.let { DecimalParser.formatearCorto(it) } ?: "") }
    val pctMil = valorDecimal(pct, DecimalParser::parsearPorcentaje)
    BottomSheetForm(
        titulo = if (unidad == null) "Nueva unidad" else "Editar unidad",
        puedeGuardar = nombre.isNotBlank() && pctMil != null,
        onGuardar = { pctMil?.let { onGuardar(nombre, it) } },
        onCerrar = onCerrar,
        onEliminar = onEliminar,
    ) {
        CampoTexto(nombre, { nombre = it }, "Nombre (ej. Unidad 1)")
        CampoDecimal(
            pct, { pct = it }, "% sobre el curso",
            sufijo = "%",
            error = errorDecimal(pct, DecimalParser::parsearPorcentaje),
        )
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
    val notaValida = nota.isBlank() || valorDecimal(nota, DecimalParser::parsearNota) != null
    BottomSheetForm(
        titulo = if (eval == null) "Nueva evaluación" else "Editar evaluación",
        puedeGuardar = nombre.isNotBlank() && pctMil != null && notaValida,
        onGuardar = {
            if (pctMil != null) {
                onGuardar(nombre, pctMil, if (nota.isBlank()) null else valorDecimal(nota, DecimalParser::parsearNota))
            }
        },
        onCerrar = onCerrar,
        onEliminar = onEliminar,
    ) {
        CampoTexto(nombre, { nombre = it }, "Nombre (ej. Examen parcial)")
        CampoDecimal(
            pct, { pct = it }, "% sobre la unidad",
            sufijo = "%",
            error = errorDecimal(pct, DecimalParser::parsearPorcentaje),
        )
        CampoDecimal(
            nota, { nota = it }, "Nota (vacío = pendiente)",
            placeholder = "—",
            error = errorDecimal(nota, DecimalParser::parsearNota),
        )
    }
}
