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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Switch
import androidx.compose.ui.graphics.vector.ImageVector
import com.promedio.app.ui.componentes.IconoCuadro
import com.promedio.app.ui.theme.soportaColorDinamico
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.promedio.app.BuildConfig
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.promedio.app.domain.Tema
import com.promedio.app.domain.Reglas
import com.promedio.app.ui.AjustesViewModel
import com.promedio.app.ui.BorradorReglas
import com.promedio.app.ui.EditorReglas
import com.promedio.app.ui.LocalReglas
import com.promedio.app.ui.componentes.DialogoConfirmar
import com.promedio.app.ui.HistorialViewModel
import com.promedio.app.ui.componentes.EstadoVacio
import com.promedio.app.ui.componentes.Tarjeta

/** 3.6 Historial de ciclos cerrados. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(onAbrirCiclo: (Long) -> Unit, onResumen: (Long) -> Unit) {
    val vm: HistorialViewModel = hiltViewModel()
    val ciclos by vm.ciclos.collectAsStateWithLifecycle()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Historial", style = MaterialTheme.typography.headlineSmall) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            val lista = ciclos
            when {
                lista == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                lista.isEmpty() -> EstadoVacio(
                    "Aún no tienes ciclos cerrados",
                    icono = Icons.Outlined.History,
                    descripcion = "Cuando cierres un ciclo, aparecerá aquí.",
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(lista, key = { it.ciclo.id }) { item ->
                        Tarjeta(onClick = { onAbrirCiclo(item.ciclo.id) }) {
                            Row(
                                Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconoCuadro(Icons.Outlined.Archive)
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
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
                                if (item.cantidadCursos > 0) {
                                    TextButton(onClick = { onResumen(item.ciclo.id) }) { Text("Ver resumen") }
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
fun AjustesScreen(onAcercaDe: () -> Unit) {
    val vm: AjustesViewModel = hiltViewModel()
    val ajustes by vm.ajustes.collectAsStateWithLifecycle()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Ajustes", style = MaterialTheme.typography.headlineSmall) },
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
            TarjetaReglas(vm)

            Tarjeta {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TituloSeccion(Icons.Outlined.Palette, "Apariencia")
                    val actual = ajustes?.tema ?: Tema.SISTEMA
                    val opciones = listOf(
                        Triple(Tema.CLARO, "Claro", Icons.Outlined.LightMode),
                        Triple(Tema.OSCURO, "Oscuro", Icons.Outlined.DarkMode),
                        Triple(Tema.SISTEMA, "Sistema", Icons.Outlined.PhoneAndroid),
                    )
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        opciones.forEachIndexed { i, (tema, nombre, icono) ->
                            SegmentedButton(
                                selected = actual == tema,
                                onClick = { vm.guardarTema(tema) },
                                shape = SegmentedButtonDefaults.itemShape(index = i, count = opciones.size),
                                icon = { Icon(icono, null, modifier = Modifier.padding(end = 0.dp)) },
                            ) { Text(nombre) }
                        }
                    }
                    if (soportaColorDinamico) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Colorize, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Colores del fondo de pantalla", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Usa Material You en lugar de la paleta de la app",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = ajustes?.colorDinamico == true,
                                onCheckedChange = { vm.guardarColorDinamico(it) },
                            )
                        }
                    }
                }
            }

            Tarjeta(onClick = onAcercaDe) {
                Row(
                    Modifier.padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) { TituloSeccion(Icons.Outlined.Info, "Acerca de") }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Tus datos solo se guardan en este celular.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            Text(
                "Promedio v${BuildConfig.VERSION_NAME} · por pikerby7",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Escala y nota aprobatoria. Las notas guardadas no se convierten: si alguna queda fuera, se avisa. */
@Composable
private fun TarjetaReglas(vm: AjustesViewModel) {
    val actuales = LocalReglas.current
    val borrador = rememberSaveable(saver = BorradorReglas.Guardado) { BorradorReglas(actuales) }
    var guardado by rememberSaveable { mutableStateOf(false) }
    var fuera by rememberSaveable { mutableStateOf(0) }
    val alcance = rememberCoroutineScope()
    val nuevas = borrador.reglas

    fun guardar(r: Reglas) {
        vm.guardarReglas(r)
        guardado = true
        fuera = 0
    }

    Tarjeta {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TituloSeccion(Icons.Outlined.Grade, "Calificación")
            EditorReglas(borrador) { guardado = false }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        nuevas?.let { r ->
                            alcance.launch {
                                val n = if (r.escala == actuales.escala) 0 else vm.notasFuera(r.escala)
                                if (n == 0) guardar(r) else fuera = n
                            }
                        }
                    },
                    enabled = nuevas != null && nuevas != actuales,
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
    if (fuera > 0 && nuevas != null) {
        DialogoConfirmar(
            titulo = "¿Cambiar la escala?",
            mensaje = (if (fuera == 1) "1 nota guardada queda" else "$fuera notas guardadas quedan") +
                " fuera de ${nuevas.escala}. Las notas no se convierten: tendrás que corregirlas a mano.",
            textoConfirmar = "Cambiar escala",
            icono = Icons.Outlined.Grade,
            destructiva = false,
            onConfirmar = { guardar(nuevas) },
            onCancelar = { fuera = 0 },
        )
    }
}

@Composable
private fun TituloSeccion(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconoCuadro(icono, tamano = 36.dp)
        Spacer(Modifier.width(12.dp))
        Text(texto, style = MaterialTheme.typography.titleMedium)
    }
}
