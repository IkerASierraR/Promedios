package com.promedio.app.ui.pantallas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingFlat
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.Estado
import com.promedio.app.domain.casos.Comparacion
import com.promedio.app.domain.casos.ResumenCiclo
import com.promedio.app.ui.ResumenViewModel
import com.promedio.app.ui.componentes.BloquePromedio
import com.promedio.app.ui.componentes.EstadoVacio
import com.promedio.app.ui.componentes.IconoCuadro
import com.promedio.app.ui.componentes.PieBloque
import com.promedio.app.ui.componentes.Rotulo
import com.promedio.app.ui.componentes.Tarjeta
import com.promedio.app.ui.theme.EstiloNumero
import java.math.BigDecimal

/** Resumen de un ciclo: al cerrarlo y desde Historial. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumenScreen(cicloId: Long, onListo: () -> Unit) {
    val vm = hiltViewModel<ResumenViewModel, ResumenViewModel.Factory>(key = "resumen-$cicloId") { it.crear(cicloId) }
    val ui by vm.ui.collectAsStateWithLifecycle()
    BackHandler(onBack = onListo)
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Rotulo("Resumen del ciclo")
                        Text(ui.valor?.ciclo?.nombre.orEmpty(), style = MaterialTheme.typography.headlineSmall)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            Button(
                onClick = onListo,
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
                shape = RoundedCornerShape(18.dp),
            ) { Text("Listo", style = MaterialTheme.typography.titleMedium) }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            val r = ui.valor
            when {
                ui.cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                r == null -> EstadoVacio("Este ciclo ya no existe", icono = Icons.Outlined.School)
                else -> Contenido(r)
            }
        }
    }
}

@Composable
private fun Contenido(r: ResumenCiclo) {
    val esquema = MaterialTheme.colorScheme
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BloquePromedio("Promedio final", r.promedio ?: BigDecimal.ZERO, r.estado, r.comparacion?.let { pie(it) })
        Tarjeta {
            Column {
                Dato(Icons.Outlined.TaskAlt, "Cursos aprobados", null, "${r.aprobados} de ${r.cursos.size}")
                r.mejor?.let {
                    HorizontalDivider(color = esquema.outlineVariant)
                    Dato(Icons.Outlined.EmojiEvents, "Mejor curso", it.curso.nombre, DecimalParser.formatearTruncado(it.promedio))
                }
                r.masBajo?.let {
                    HorizontalDivider(color = esquema.outlineVariant)
                    Dato(Icons.Outlined.ArrowDownward, "Curso más bajo", it.curso.nombre, DecimalParser.formatearTruncado(it.promedio))
                }
            }
        }
        if (r.cursos.isNotEmpty()) {
            Rotulo("Cursos", Modifier.padding(start = 4.dp))
            Tarjeta {
                Column {
                    r.cursos.forEachIndexed { i, c ->
                        if (i > 0) HorizontalDivider(color = esquema.outlineVariant)
                        val valor = if (c.estado == Estado.SIN_DATOS) null else DecimalParser.formatearTruncado(c.promedio)
                        FilaValor(Fila(c.curso.nombre, null, valor, c.estado))
                    }
                }
            }
        }
    }
}

private fun pie(c: Comparacion): PieBloque {
    val valor = DecimalParser.formatearTruncado(c.diferencia.abs())
    return when (c.diferencia.signum()) {
        1 -> PieBloque(Icons.AutoMirrored.Outlined.TrendingUp, "$valor más que en ${c.anterior.nombre}")
        -1 -> PieBloque(Icons.AutoMirrored.Outlined.TrendingDown, "$valor menos que en ${c.anterior.nombre}")
        else -> PieBloque(Icons.AutoMirrored.Outlined.TrendingFlat, "Igual que en ${c.anterior.nombre}")
    }
}

@Composable
private fun Dato(icono: ImageVector, titulo: String, detalle: String?, valor: String) {
    Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconoCuadro(icono, tamano = 40.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.titleSmall)
            if (detalle != null) {
                Text(
                    detalle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(valor, style = MaterialTheme.typography.titleMedium.merge(EstiloNumero).copy(fontWeight = FontWeight.ExtraBold))
    }
}
