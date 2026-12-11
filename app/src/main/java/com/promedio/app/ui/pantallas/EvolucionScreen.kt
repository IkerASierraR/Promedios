package com.promedio.app.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.Estado
import com.promedio.app.domain.casos.CicloDetalle
import com.promedio.app.domain.casos.CursoDetalle
import com.promedio.app.ui.EvolucionCicloViewModel
import com.promedio.app.ui.EvolucionCursoViewModel
import com.promedio.app.ui.componentes.EstadoVacio
import com.promedio.app.ui.componentes.FormaGrafico
import com.promedio.app.ui.componentes.GraficoNotas
import com.promedio.app.ui.componentes.LeyendaAprobatoria
import com.promedio.app.ui.componentes.PuntoGrafico
import com.promedio.app.ui.componentes.Rotulo
import com.promedio.app.ui.componentes.Tarjeta
import com.promedio.app.ui.componentes.colorEstado
import com.promedio.app.ui.componentes.iconoEstado
import com.promedio.app.ui.theme.EstiloNumero
import com.promedio.app.ui.theme.EstiloPromedio

/** Evolución de un ciclo ([cicloId] null = el activo) y, en la otra pestaña, de los ciclos cerrados. */
@Composable
fun EvolucionCicloScreen(cicloId: Long?, onVolver: () -> Unit) {
    val vm = hiltViewModel<EvolucionCicloViewModel, EvolucionCicloViewModel.Factory>(key = "evolucion-$cicloId") { it.crear(cicloId) }
    val ciclo by vm.ciclo.collectAsStateWithLifecycle()
    val historico by vm.historico.collectAsStateWithLifecycle()
    var pestana by rememberSaveable { mutableIntStateOf(0) }

    Marco(ciclo.valor?.ciclo?.nombre ?: "Todos los ciclos", onVolver) {
        val opciones = listOf("Este ciclo", "Histórico")
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            opciones.forEachIndexed { i, nombre ->
                SegmentedButton(
                    selected = pestana == i,
                    onClick = { pestana = i },
                    shape = SegmentedButtonDefaults.itemShape(i, opciones.size),
                    icon = {},
                ) { Text(nombre) }
            }
        }
        val h = historico
        when {
            ciclo.cargando || h == null -> Cargando()
            pestana == 0 -> ciclo.valor?.let { EvolucionCiclo(it) } ?: EstadoVacio(
                "No hay un ciclo activo", icono = Icons.Outlined.School, descripcion = "Crea uno desde Inicio para ver su evolución.",
            )
            else -> Historico(h)
        }
    }
}

/** Nota acumulada de un curso, evaluación por evaluación. */
@Composable
fun EvolucionCursoScreen(cursoId: Long, onVolver: () -> Unit) {
    val vm = hiltViewModel<EvolucionCursoViewModel, EvolucionCursoViewModel.Factory>(key = "evolucion-curso-$cursoId") { it.crear(cursoId) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    Marco(ui.valor?.curso?.nombre.orEmpty(), onVolver) {
        if (ui.cargando) Cargando() else ui.valor?.let { EvolucionCurso(it) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Marco(titulo: String, onVolver: () -> Unit, contenido: @Composable ColumnScope.() -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Rotulo("Evolución")
                        Text(titulo, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = contenido,
        )
    }
}

@Composable
private fun Cargando() {
    Box(Modifier.fillMaxWidth().padding(64.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
private fun EvolucionCiclo(ciclo: CicloDetalle) {
    if (ciclo.promedio == null) {
        EstadoVacio(
            "Aún no hay notas en este ciclo", icono = Icons.AutoMirrored.Outlined.ShowChart,
            descripcion = "Cuando registres la primera, verás aquí el promedio de cada curso.",
        )
        return
    }
    var elegido by rememberSaveable(ciclo.ciclo.id) { mutableStateOf<Int?>(null) }
    val curso = elegido?.let { ciclo.cursos.getOrNull(it) }
    val filas = ciclo.cursos.map {
        Fila(it.curso.nombre, null, if (it.estado == Estado.SIN_DATOS) null else DecimalParser.formatearTruncado(it.promedio), it.estado)
    }
    Contenido(
        titulo = curso?.curso?.nombre ?: "Promedio del ciclo",
        valor = DecimalParser.formatearTruncado(curso?.promedio ?: ciclo.promedio!!),
        puntos = ciclo.cursos.map { PuntoGrafico(it.curso.nombre, if (it.estado == Estado.SIN_DATOS) null else it.promedio) },
        forma = FormaGrafico.BARRAS,
        seleccion = elegido,
        // Tocar de nuevo el elegido vuelve al promedio del ciclo.
        onSeleccion = { elegido = if (elegido == it) null else it },
        rotuloLista = "Cursos",
        filas = filas,
    )
}

@Composable
private fun Historico(ciclos: List<CicloDetalle>) {
    val conNotas = ciclos.filter { it.promedio != null }
    if (conNotas.isEmpty()) {
        EstadoVacio(
            "Aún no tienes ciclos cerrados", icono = Icons.AutoMirrored.Outlined.ShowChart,
            descripcion = "Al cerrar un ciclo, su promedio se suma a este gráfico.",
        )
        return
    }
    var elegido by rememberSaveable(conNotas.size) { mutableIntStateOf(conNotas.lastIndex) }
    val actual = conNotas[elegido.coerceIn(conNotas.indices)]
    Contenido(
        titulo = "Promedio de ${actual.ciclo.nombre}",
        valor = DecimalParser.formatearTruncado(actual.promedio!!),
        puntos = conNotas.map { PuntoGrafico(it.ciclo.nombre, it.promedio) },
        forma = FormaGrafico.LINEA,
        seleccion = elegido,
        onSeleccion = { elegido = it },
        rotuloLista = "Ciclos cerrados",
        filas = conNotas.map {
            Fila(
                it.ciclo.nombre, if (it.cursos.size == 1) "1 curso" else "${it.cursos.size} cursos",
                DecimalParser.formatearTruncado(it.promedio!!), it.estado,
            )
        },
    )
}

@Composable
private fun EvolucionCurso(curso: CursoDetalle) {
    val puntos = curso.evolucion
    if (puntos.isEmpty()) {
        EstadoVacio(
            "Aún no hay notas en este curso", icono = Icons.AutoMirrored.Outlined.ShowChart,
            descripcion = "Cuando registres la primera, verás aquí cómo cambia tu nota acumulada.",
        )
        return
    }
    var elegido by rememberSaveable(puntos.size) { mutableIntStateOf(puntos.lastIndex) }
    val i = elegido.coerceIn(puntos.indices)
    Contenido(
        titulo = "Nota acumulada hasta ${puntos[i].evaluacion.nombre}",
        valor = DecimalParser.formatearTruncado(puntos[i].acumulado),
        puntos = puntos.mapIndexed { n, p -> PuntoGrafico("${n + 1}", p.acumulado) },
        forma = FormaGrafico.LINEA,
        seleccion = i,
        onSeleccion = { elegido = it },
        rotuloLista = "Evaluaciones con nota",
        filas = puntos.map {
            Fila(
                it.evaluacion.nombre, "${it.unidad.nombre}, nota ${DecimalParser.formatearCorto(it.evaluacion.notaMil!!)}",
                DecimalParser.formatearTruncado(it.acumulado), null,
            )
        },
        numeradas = true,
        nota = if (curso.tienePendientes) "Solo cuenta lo que ya tiene nota, por eso puede ser mayor que el promedio del curso." else null,
    )
}

internal class Fila(val titulo: String, val detalle: String?, val valor: String?, val estado: Estado?)

/** Valor elegido, gráfico y la lista con los mismos datos. */
@Composable
private fun Contenido(
    titulo: String,
    valor: String,
    puntos: List<PuntoGrafico>,
    forma: FormaGrafico,
    seleccion: Int?,
    onSeleccion: (Int) -> Unit,
    rotuloLista: String,
    filas: List<Fila>,
    numeradas: Boolean = false,
    nota: String? = null,
) {
    val esquema = MaterialTheme.colorScheme
    Tarjeta {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                titulo, style = MaterialTheme.typography.titleSmall, color = esquema.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(valor, style = EstiloPromedio, color = esquema.onSurface)
            GraficoNotas(
                puntos, forma, seleccion, onSeleccion,
                descripcion = "Gráfico de $rotuloLista. " + filas.joinToString { "${it.titulo}: ${it.valor ?: "sin datos"}" },
            )
            LeyendaAprobatoria(Modifier.padding(top = 4.dp))
        }
    }
    if (nota != null) {
        Text(
            nota, style = MaterialTheme.typography.bodySmall, color = esquema.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
    Rotulo(rotuloLista, Modifier.padding(start = 4.dp))
    Tarjeta {
        Column {
            filas.forEachIndexed { i, f ->
                if (i > 0) HorizontalDivider(color = esquema.outlineVariant)
                FilaValor(f, if (numeradas) i + 1 else null, elegida = i == seleccion) { if (f.valor != null) onSeleccion(i) }
            }
        }
    }
}

/** Fila con nombre, estado o detalle, y su nota. */
@Composable
internal fun FilaValor(f: Fila, numero: Int? = null, elegida: Boolean = false, onClick: (() -> Unit)? = null) {
    val esquema = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (elegida) esquema.primaryContainer.copy(alpha = 0.45f) else esquema.surfaceContainerLow)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (numero != null) {
            Box(
                Modifier.size(28.dp).background(esquema.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "$numero", style = MaterialTheme.typography.labelLarge.merge(EstiloNumero), color = esquema.onPrimaryContainer,
                )
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(f.titulo, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val estado = f.estado
            if (estado != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(iconoEstado(estado), null, tint = colorEstado(estado), modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        listOfNotNull(estado.texto, f.detalle).joinToString(", "),
                        style = MaterialTheme.typography.bodySmall, color = esquema.onSurfaceVariant,
                    )
                }
            } else if (f.detalle != null) {
                Text(f.detalle, style = MaterialTheme.typography.bodySmall.merge(EstiloNumero), color = esquema.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            f.valor ?: "—",
            style = MaterialTheme.typography.titleMedium.merge(EstiloNumero).copy(fontWeight = FontWeight.ExtraBold),
            color = if (f.valor == null) esquema.onSurfaceVariant else esquema.onSurface,
        )
    }
}
