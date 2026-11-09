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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.promedio.app.data.db.Ciclo
import com.promedio.app.ui.CicloViewModel
import com.promedio.app.ui.componentes.BottomSheetForm
import com.promedio.app.ui.componentes.CampoTexto
import com.promedio.app.ui.componentes.CursoCard
import com.promedio.app.ui.componentes.DialogoConfirmar
import com.promedio.app.ui.componentes.EstadoVacio
import com.promedio.app.ui.container

/**
 * 3.2 Inicio (cicloId = null, ciclo activo, editable) y
 * 3.7 Ciclo pasado (cicloId != null, solo lectura + reactivar).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CicloScreen(
    cicloId: Long?,
    onAbrirCurso: (Long) -> Unit,
    onVolver: (() -> Unit)? = null,
) {
    val c = container()
    val vm: CicloViewModel = viewModel(key = "ciclo-$cicloId", factory = CicloViewModel.factory(c, cicloId))
    val ui by vm.ui.collectAsStateWithLifecycle()
    val esInicio = cicloId == null
    val ciclo = ui.ciclo
    val soloLectura = !esInicio || ciclo?.activo != true

    var menu by remember { mutableStateOf(false) }
    var formCiclo by remember { mutableStateOf<FormCiclo?>(null) }
    var formCurso by remember { mutableStateOf(false) }
    var confirmarCerrar by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(ciclo?.nombre ?: if (esInicio) "Inicio" else "Ciclo") },
                navigationIcon = {
                    if (onVolver != null) {
                        IconButton(onClick = onVolver) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                actions = {
                    if (ciclo != null) {
                        IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "Menú") }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            if (esInicio) {
                                DropdownMenuItem(text = { Text("Editar ciclo") }, onClick = {
                                    menu = false; formCiclo = FormCiclo(ciclo)
                                })
                                DropdownMenuItem(text = { Text("Nuevo ciclo") }, onClick = {
                                    menu = false; formCiclo = FormCiclo(null)
                                })
                                DropdownMenuItem(text = { Text("Cerrar ciclo") }, onClick = {
                                    menu = false; confirmarCerrar = true
                                })
                            } else {
                                DropdownMenuItem(text = { Text("Reactivar ciclo") }, onClick = {
                                    menu = false; vm.reactivarCiclo(ciclo); onVolver?.invoke()
                                })
                                DropdownMenuItem(text = { Text("Editar ciclo") }, onClick = {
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
                )
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                ui.cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                ciclo == null -> EstadoVacio(
                    if (esInicio) "Crea tu primer ciclo" else "Este ciclo ya no existe",
                ) {
                    if (esInicio) Button(onClick = { formCiclo = FormCiclo(null) }) { Text("Crear ciclo") }
                }
                ui.cursos.isEmpty() -> EstadoVacio(
                    if (soloLectura) "Este ciclo no tiene cursos" else "Agrega tu primer curso",
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(ui.cursos, key = { it.curso.id }) { r ->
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
            puedeGuardar = nombre.isNotBlank(),
            onGuardar = {
                if (f.ciclo == null) vm.crearCiclo(nombre) else vm.renombrarCiclo(f.ciclo, nombre)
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
            onConfirmar = { vm.cerrarCiclo(ciclo); confirmarCerrar = false },
            onCancelar = { confirmarCerrar = false },
        )
    }
}

private data class FormCiclo(val ciclo: Ciclo?)
