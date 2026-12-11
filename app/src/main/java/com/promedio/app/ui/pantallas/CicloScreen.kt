package com.promedio.app.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import com.promedio.app.domain.Estado
import com.promedio.app.ui.componentes.Rotulo
import com.promedio.app.ui.componentes.colorEstado
import com.promedio.app.ui.componentes.iconoEstado
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.promedio.app.domain.Ciclo
import com.promedio.app.ui.CicloViewModel
import com.promedio.app.ui.componentes.BottomSheetForm
import com.promedio.app.ui.componentes.CampoTexto
import com.promedio.app.ui.componentes.CursoCard
import com.promedio.app.ui.componentes.DialogoConfirmar
import com.promedio.app.ui.componentes.EstadoVacio
import com.promedio.app.ui.theme.EstiloNumero
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape

/**
 * 3.2 Inicio (cicloId = null, ciclo activo, editable) y
 * 3.7 Ciclo pasado (cicloId != null, solo lectura + reactivar).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CicloScreen(
    cicloId: Long?,
    onAbrirCurso: (Long) -> Unit,
    onEvolucion: () -> Unit,
    /** Ver el resumen de un ciclo: al cerrarlo o desde el menú de uno ya cerrado. */
    onResumen: (Long) -> Unit,
    onVolver: (() -> Unit)? = null,
    /** Abrir directamente el formulario de ciclo nuevo (acceso directo sin ciclo activo). */
    crearCiclo: Boolean = false,
    onCrearCicloAbierto: () -> Unit = {},
) {
    val vm = hiltViewModel<CicloViewModel, CicloViewModel.Factory>(key = "ciclo-$cicloId") { it.crear(cicloId) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    val esInicio = cicloId == null
    val ciclo = ui.valor?.ciclo
    val cursos = ui.valor?.cursos.orEmpty()
    val soloLectura = !esInicio || ciclo?.activo != true

    var menu by remember { mutableStateOf(false) }
    var formCiclo by remember { mutableStateOf<FormCiclo?>(null) }
    var formCurso by remember { mutableStateOf(false) }
    var confirmarCerrar by remember { mutableStateOf(false) }

    LaunchedEffect(crearCiclo) {
        if (crearCiclo) {
            formCiclo = FormCiclo(null)
            onCrearCicloAbierto()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Rotulo(if (esInicio) "Ciclo actual" else "Ciclo cerrado")
                        Text(
                            ciclo?.nombre ?: if (esInicio) "Inicio" else "Ciclo",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                    }
                },
                navigationIcon = {
                    if (onVolver != null) {
                        IconButton(onClick = onVolver) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                actions = {
                    if (ciclo != null) {
                        IconButton(onClick = onEvolucion) { Icon(Icons.AutoMirrored.Outlined.ShowChart, "Ver evolución") }
                        IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "Menú") }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            if (esInicio) {
                                DropdownMenuItem(text = { Text("Editar ciclo") }, leadingIcon = { Icon(Icons.Outlined.EditNote, null) }, onClick = {
                                    menu = false; formCiclo = FormCiclo(ciclo)
                                })
                                DropdownMenuItem(text = { Text("Nuevo ciclo") }, leadingIcon = { Icon(Icons.Outlined.AddCircleOutline, null) }, onClick = {
                                    menu = false; formCiclo = FormCiclo(null)
                                })
                                DropdownMenuItem(text = { Text("Cerrar ciclo") }, leadingIcon = { Icon(Icons.Outlined.Archive, null) }, onClick = {
                                    menu = false; confirmarCerrar = true
                                })
                            } else {
                                DropdownMenuItem(text = { Text("Ver resumen") }, leadingIcon = { Icon(Icons.Outlined.Summarize, null) }, onClick = {
                                    menu = false; onResumen(ciclo.id)
                                })
                                DropdownMenuItem(text = { Text("Reactivar ciclo") }, leadingIcon = { Icon(Icons.Outlined.Restore, null) }, onClick = {
                                    menu = false; vm.reactivarCiclo(ciclo); onVolver?.invoke()
                                })
                                DropdownMenuItem(text = { Text("Editar ciclo") }, leadingIcon = { Icon(Icons.Outlined.EditNote, null) }, onClick = {
                                    menu = false; formCiclo = FormCiclo(ciclo)
                                })
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            if (!soloLectura) {
                ExtendedFloatingActionButton(
                    onClick = { formCurso = true },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Agregar curso") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                ui.cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                ciclo == null -> EstadoVacio(
                    if (esInicio) "Crea tu primer ciclo" else "Este ciclo ya no existe",
                    icono = Icons.Outlined.School,
                    descripcion = if (esInicio) "Un ciclo agrupa los cursos de tu semestre." else null,
                ) {
                    if (esInicio) Button(onClick = { formCiclo = FormCiclo(null) }) { Text("Crear ciclo") }
                }
                cursos.isEmpty() -> EstadoVacio(
                    if (soloLectura) "Este ciclo no tiene cursos" else "Agrega tu primer curso",
                    icono = Icons.Outlined.AutoStories,
                    descripcion = if (soloLectura) null else "Luego le sumas unidades y evaluaciones.",
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item { ResumenCiclo(cursos.map { it.estado }) }
                    items(cursos, key = { it.curso.id }) { r ->
                        CursoCard(r.curso.nombre, r.promedio, r.estado) { onAbrirCurso(r.curso.id) }
                    }
                }
            }
        }
    }

    formCiclo?.let { f ->
        var nombre by remember(f) { mutableStateOf(f.ciclo?.nombre ?: "") }
        BottomSheetForm(
            titulo = if (f.ciclo == null) "Nuevo ciclo" else "Editar ciclo",
            icono = Icons.Outlined.School,
            puedeGuardar = nombre.isNotBlank(),
            onGuardar = {
                if (f.ciclo == null) {
                    vm.crearCiclo(nombre)
                    // Crear uno nuevo también cierra el actual.
                    if (ciclo != null && cursos.isNotEmpty()) onResumen(ciclo.id)
                } else {
                    vm.renombrarCiclo(f.ciclo, nombre)
                }
                formCiclo = null
            },
            onCerrar = { formCiclo = null },
            onEliminar = f.ciclo?.let { existente ->
                {
                    vm.eliminarCiclo(existente)
                    formCiclo = null
                    if (!esInicio) onVolver?.invoke()
                }
            },
        ) {
            if (f.ciclo == null && ciclo != null && esInicio) {
                Text(
                    "El ciclo actual (\"${ciclo.nombre}\") pasará al historial.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            CampoTexto(nombre, { nombre = it }, "Nombre (ej. 2026-II)")
        }
    }

    if (formCurso && ciclo != null) {
        var nombre by remember { mutableStateOf("") }
        BottomSheetForm(
            titulo = "Nuevo curso",
            icono = Icons.Outlined.AutoStories,
            puedeGuardar = nombre.isNotBlank(),
            onGuardar = { vm.crearCurso(ciclo.id, nombre); formCurso = false },
            onCerrar = { formCurso = false },
        ) {
            CampoTexto(nombre, { nombre = it }, "Nombre del curso")
        }
    }

    if (confirmarCerrar && ciclo != null) {
        DialogoConfirmar(
            titulo = "¿Cerrar ciclo?",
            mensaje = "\"${ciclo.nombre}\" pasará al historial. Podrás reactivarlo cuando quieras.",
            textoConfirmar = "Cerrar ciclo",
            icono = Icons.Outlined.Archive,
            destructiva = false,
            onConfirmar = {
                vm.cerrarCiclo(ciclo)
                confirmarCerrar = false
                // Sin cursos no hay nada que resumir.
                if (cursos.isNotEmpty()) onResumen(ciclo.id)
            },
            onCancelar = { confirmarCerrar = false },
        )
    }
}

private data class FormCiclo(val ciclo: Ciclo?)

/** Contadores por estado: solo los que tienen cursos, hasta 3 por fila. */
@Composable
private fun ResumenCiclo(estados: List<Estado>) {
    val presentes = Estado.entries.mapNotNull { e -> estados.count { it == e }.takeIf { it > 0 }?.let { e to it } }
    Column(Modifier.padding(bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // 4 estados van de 2 en 2, para que ninguno quede solo en su fila.
        presentes.chunked(if (presentes.size == 4) 2 else 3).forEach { fila ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                fila.forEach { (e, n) -> Contador(e, n, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Contador(e: Estado, n: Int, modifier: Modifier) {
    val color = colorEstado(e)
    Row(
        modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(iconoEstado(e), null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                n.toString(),
                style = MaterialTheme.typography.titleLarge.merge(EstiloNumero).copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                e.texto,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
