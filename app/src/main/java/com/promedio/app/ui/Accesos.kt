package com.promedio.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.RepositorioAcademico
import com.promedio.app.domain.casos.CursoConPendientes
import com.promedio.app.domain.casos.HayCicloActivo
import com.promedio.app.domain.casos.ObservarPendientes
import com.promedio.app.domain.casos.Pendiente
import com.promedio.app.ui.componentes.BottomSheetForm
import com.promedio.app.ui.componentes.CampoDecimal
import com.promedio.app.ui.componentes.IconoCuadro
import com.promedio.app.ui.componentes.Rotulo
import com.promedio.app.ui.componentes.Tarjeta
import com.promedio.app.ui.componentes.errorDecimal
import com.promedio.app.ui.componentes.valorDecimal
import com.promedio.app.ui.theme.EstiloNumero
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Accesos directos del ícono de la app (res/xml/shortcuts.xml). */
enum class Acceso {
    AGREGAR_NOTA, VER_CICLO, EVOLUCION;

    val accion: String get() = "com.promedio.app.$name"

    companion object {
        fun de(accion: String?): Acceso? = entries.find { it.accion == accion }
    }
}

@HiltViewModel
class AccesosViewModel @Inject constructor(
    private val repo: RepositorioAcademico,
    private val hayCiclo: HayCicloActivo,
    observarPendientes: ObservarPendientes,
) : ViewModel() {
    /** null mientras carga. */
    val pendientes: StateFlow<List<CursoConPendientes>?> = observarPendientes().estado(this, null)

    suspend fun hayCicloActivo(): Boolean = hayCiclo()

    fun guardarNota(p: Pendiente, notaMil: Long) = viewModelScope.launch {
        val e = p.evaluacion
        repo.guardarEvaluacion(e.unidadId, e, e.nombre, e.porcentajeMil, notaMil)
    }
}

private class Elegida(val curso: String, val pendiente: Pendiente)

/** Primero se elige la evaluación pendiente y después se escribe la nota. */
@Composable
fun AgregarNotaSheet(vm: AccesosViewModel = hiltViewModel(), onCerrar: () -> Unit) {
    val cursos by vm.pendientes.collectAsStateWithLifecycle()
    val escala = LocalReglas.current.escala
    val parsear = { t: String -> DecimalParser.parsearNota(t, escala) }
    var elegida by remember { mutableStateOf<Elegida?>(null) }
    var nota by remember { mutableStateOf("") }
    val valor = valorDecimal(nota, parsear)
    val lista = cursos ?: return
    val actual = elegida

    BottomSheetForm(
        titulo = "Agregar nota",
        icono = Icons.Outlined.AddTask,
        subtitulo = when {
            lista.isEmpty() -> "No tienes evaluaciones pendientes en este ciclo"
            actual == null -> "Elige la evaluación"
            else -> actual.curso
        },
        puedeGuardar = actual != null && valor != null,
        onGuardar = {
            if (actual != null && valor != null) vm.guardarNota(actual.pendiente, valor)
            onCerrar()
        },
        onCerrar = onCerrar,
    ) {
        if (actual == null) {
            lista.forEach { c ->
                Rotulo(c.curso.nombre, Modifier.padding(start = 4.dp, top = 4.dp))
                Tarjeta {
                    Column {
                        c.pendientes.forEachIndexed { i, p ->
                            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            FilaPendiente(p, Modifier.clickable { elegida = Elegida(c.curso.nombre, p) }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Tarjeta {
                FilaPendiente(actual.pendiente) {
                    TextButton(onClick = { elegida = null; nota = "" }) { Text("Cambiar") }
                }
            }
            val foco = remember { FocusRequester() }
            LaunchedEffect(Unit) { foco.requestFocus() }
            CampoDecimal(
                nota, { nota = it }, "Nota de ${escala.minima} a ${escala.maxima}",
                Modifier.focusRequester(foco),
                icono = Icons.Outlined.Grade,
                error = errorDecimal(nota, parsear),
                imeAction = ImeAction.Done,
            )
        }
    }
}

@Composable
private fun FilaPendiente(p: Pendiente, modifier: Modifier = Modifier, final: @Composable () -> Unit) {
    Row(
        modifier.fillMaxWidth().padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconoCuadro(Icons.AutoMirrored.Outlined.Assignment, tamano = 36.dp)
        Column(Modifier.weight(1f)) {
            Text(
                p.evaluacion.nombre, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${p.unidad.nombre}, ${DecimalParser.formatearCorto(p.evaluacion.porcentajeMil)}% de la unidad",
                style = MaterialTheme.typography.bodySmall.merge(EstiloNumero),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        final()
    }
}
