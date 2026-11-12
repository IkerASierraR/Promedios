package com.promedio.app.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.promedio.app.data.prefs.Tema
import com.promedio.app.domain.DecimalParser
import com.promedio.app.ui.AjustesViewModel
import com.promedio.app.ui.HistorialViewModel
import com.promedio.app.ui.componentes.CampoDecimal
import com.promedio.app.ui.componentes.EstadoVacio
import com.promedio.app.ui.componentes.Tarjeta
import com.promedio.app.ui.componentes.errorDecimal
import com.promedio.app.ui.componentes.valorDecimal
import com.promedio.app.ui.container
import com.promedio.app.ui.theme.soportaColorDinamico

/** 3.6 Historial de ciclos cerrados. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(onAbrirCiclo: (Long) -> Unit) {
    val vm: HistorialViewModel = viewModel(factory = HistorialViewModel.factory(container()))
    val ciclos by vm.ciclos.collectAsStateWithLifecycle()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Historial") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            val lista = ciclos
            when {
                lista == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                lista.isEmpty() -> EstadoVacio("Aún no tienes ciclos cerrados")
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(lista, key = { it.ciclo.id }) { item ->
                        Tarjeta(onClick = { onAbrirCiclo(item.ciclo.id) }) {
                            Column(Modifier.padding(16.dp)) {
                                Text(item.ciclo.nombre, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    when (item.cantidadCursos) {
                                        1 -> "1 curso"
                                        else -> "${item.cantidadCursos} cursos"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 3.8 Ajustes. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesScreen() {
    val vm: AjustesViewModel = viewModel(factory = AjustesViewModel.factory(container()))
    val ajustes by vm.ajustes.collectAsStateWithLifecycle()
    var texto by rememberSaveable { mutableStateOf<String?>(null) }
    var guardado by rememberSaveable { mutableStateOf(false) }

    // Cargar el valor actual una sola vez.
    LaunchedEffect(ajustes?.notaAprobatoriaMil) {
        val actual = ajustes?.notaAprobatoriaMil
        if (texto == null && actual != null) texto = DecimalParser.formatearCorto(actual)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Ajustes") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Tarjeta {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Nota aprobatoria", style = MaterialTheme.typography.titleMedium)
                    val t = texto ?: ""
                    val valor = valorDecimal(t, DecimalParser::parsearNota)
                    CampoDecimal(
                        valor = t,
                        onCambio = { texto = it; guardado = false },
                        etiqueta = "Nota aprobatoria",
                        error = errorDecimal(t, DecimalParser::parsearNota),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { valor?.let { vm.guardarNotaAprobatoria(it); guardado = true } },
                            enabled = valor != null && valor != ajustes?.notaAprobatoriaMil,
                        ) { Text("Guardar") }
                        if (guardado) {
                            Text(
                                "Guardado",
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 12.dp),
                            )
                        }
                    }
                }
            }

            Tarjeta {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Apariencia", style = MaterialTheme.typography.titleMedium)
                    val actual = ajustes?.tema ?: Tema.SISTEMA
                    val opciones = listOf(Tema.CLARO to "Claro", Tema.OSCURO to "Oscuro", Tema.SISTEMA to "Sistema")
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        opciones.forEachIndexed { i, (tema, nombre) ->
                            SegmentedButton(
                                selected = actual == tema,
                                onClick = { vm.guardarTema(tema) },
                                shape = SegmentedButtonDefaults.itemShape(index = i, count = opciones.size),
                            ) { Text(nombre) }
                        }
                    }
                    if (soportaColorDinamico) {
                        val dinamico = ajustes?.colorDinamico ?: true
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .toggleable(value = dinamico, role = Role.Switch) { vm.guardarColorDinamico(it) },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Colores de Material You", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Usa los colores de tu fondo de pantalla",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(checked = dinamico, onCheckedChange = null)
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Tus datos solo se guardan en este celular.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}
