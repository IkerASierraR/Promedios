package com.promedio.app.ui

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.promedio.app.AppContainer
import com.promedio.app.PromedioApp
import com.promedio.app.data.db.Ciclo
import com.promedio.app.data.db.CicloConConteo
import com.promedio.app.data.db.Curso
import com.promedio.app.data.db.CursoCompleto
import com.promedio.app.data.db.Evaluacion
import com.promedio.app.data.db.Unidad
import com.promedio.app.data.db.UnidadConEvaluaciones
import com.promedio.app.data.prefs.Ajustes
import com.promedio.app.data.prefs.Tema
import com.promedio.app.data.repo.UnidadImportada
import com.promedio.app.data.repo.aCalc
import com.promedio.app.data.repo.unidadesOrdenadas
import com.promedio.app.domain.Calculadora
import com.promedio.app.domain.CursoCalc
import com.promedio.app.domain.Estado
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal

@Composable
fun container(): AppContainer = (LocalContext.current.applicationContext as PromedioApp).container

private fun <T> kotlinx.coroutines.flow.Flow<T>.estado(vm: ViewModel, inicial: T): StateFlow<T> =
    stateIn(vm.viewModelScope, SharingStarted.WhileSubscribed(5_000), inicial)

// ---------------- Ajustes / Primer arranque ----------------

class AjustesViewModel(private val c: AppContainer) : ViewModel() {
    /** null mientras carga. */
    val ajustes: StateFlow<Ajustes?> = c.settings.ajustes.estado(this, null)

    fun guardarNotaAprobatoria(mil: Long) = viewModelScope.launch { c.settings.guardarNotaAprobatoria(mil) }
    fun guardarTema(tema: Tema) = viewModelScope.launch { c.settings.guardarTema(tema) }
    fun guardarColorDinamico(activo: Boolean) = viewModelScope.launch { c.settings.guardarColorDinamico(activo) }

    companion object {
        fun factory(c: AppContainer): ViewModelProvider.Factory = viewModelFactory { initializer { AjustesViewModel(c) } }
    }
}

// ---------------- Ciclo (Inicio y Ciclo pasado) ----------------

data class CursoResumen(val curso: Curso, val promedio: BigDecimal, val estado: Estado)

data class CicloUiState(
    val cargando: Boolean = true,
    val ciclo: Ciclo? = null,
    val cursos: List<CursoResumen> = emptyList(),
)

fun resumen(cc: CursoCompleto, aprobatoriaMil: Long): CursoResumen {
    val calc = cc.aCalc()
    return CursoResumen(cc.curso, Calculadora.promedioCurso(calc), Calculadora.estadoCurso(calc, aprobatoriaMil))
}

/** [cicloId] null = ciclo activo. */
@OptIn(ExperimentalCoroutinesApi::class)
class CicloViewModel(private val c: AppContainer, cicloId: Long?) : ViewModel() {
    private val cicloFlow = if (cicloId == null) c.academic.cicloActivo() else c.academic.ciclo(cicloId)

    val ui: StateFlow<CicloUiState> = combine(
        cicloFlow,
        c.settings.ajustes.map { it.notaAprobatoriaMil ?: 0L },
    ) { ciclo, aprob -> ciclo to aprob }
        .flatMapLatest { (ciclo, aprob) ->
            if (ciclo == null) flowOf(CicloUiState(cargando = false))
            else c.academic.cursosDeCiclo(ciclo.id).map { lista ->
                CicloUiState(false, ciclo, lista.map { resumen(it, aprob) })
            }
        }
        .estado(this, CicloUiState())

    fun crearCiclo(nombre: String) = viewModelScope.launch { c.academic.crearCiclo(nombre) }
    fun renombrarCiclo(ciclo: Ciclo, nombre: String) = viewModelScope.launch { c.academic.renombrarCiclo(ciclo, nombre) }
    fun cerrarCiclo(ciclo: Ciclo) = viewModelScope.launch { c.academic.cerrarCiclo(ciclo.id) }
    fun reactivarCiclo(ciclo: Ciclo) = viewModelScope.launch { c.academic.activarCiclo(ciclo.id) }
    fun eliminarCiclo(ciclo: Ciclo) = viewModelScope.launch { c.academic.eliminarCiclo(ciclo) }
    fun crearCurso(cicloId: Long, nombre: String) = viewModelScope.launch { c.academic.crearCurso(cicloId, nombre) }

    companion object {
        fun factory(c: AppContainer, cicloId: Long?): ViewModelProvider.Factory =
            viewModelFactory { initializer { CicloViewModel(c, cicloId) } }
    }
}

// ---------------- Historial ----------------

class HistorialViewModel(c: AppContainer) : ViewModel() {
    val ciclos: StateFlow<List<CicloConConteo>?> = c.academic.historial().estado(this, null)

    companion object {
        fun factory(c: AppContainer): ViewModelProvider.Factory = viewModelFactory { initializer { HistorialViewModel(c) } }
    }
}

// ---------------- Detalle de curso ----------------

data class CursoUiState(
    val cargando: Boolean = true,
    val existe: Boolean = true,
    val curso: Curso? = null,
    val unidades: List<UnidadConEvaluaciones> = emptyList(),
    val calc: CursoCalc? = null,
    val promedio: BigDecimal = BigDecimal.ZERO,
    val estado: Estado = Estado.EN_CURSO,
    val advertencias: List<String> = emptyList(),
    val unidadesConAdvertencia: Set<Long> = emptySet(),
    val aprobatoriaMil: Long = 0,
    val soloLectura: Boolean = false,
    val tienePendientes: Boolean = false,
)

sealed interface FotoEstado {
    data object Nada : FotoEstado
    data object Leyendo : FotoEstado
    data class Fallo(val mensaje: String) : FotoEstado
    data class Revisar(val borrador: BorradorFoto) : FotoEstado
}

@OptIn(ExperimentalCoroutinesApi::class)
class CursoViewModel(private val c: AppContainer, cursoId: Long) : ViewModel() {

    val ui: StateFlow<CursoUiState> = combine(
        c.academic.curso(cursoId),
        c.settings.ajustes.map { it.notaAprobatoriaMil ?: 0L },
    ) { cc, aprob -> cc to aprob }
        .flatMapLatest { (cc, aprob) ->
            if (cc == null) flowOf(CursoUiState(cargando = false, existe = false))
            else c.academic.ciclo(cc.curso.cicloId).map { ciclo -> construir(cc, aprob, ciclo?.activo != true) }
        }
        .estado(this, CursoUiState())

    private fun construir(cc: CursoCompleto, aprob: Long, soloLectura: Boolean): CursoUiState {
        val calc = cc.aCalc()
        val adv = Calculadora.validarPorcentajes(calc)
        return CursoUiState(
            cargando = false,
            curso = cc.curso,
            unidades = cc.unidadesOrdenadas(),
            calc = calc,
            promedio = Calculadora.promedioCurso(calc),
            estado = Calculadora.estadoCurso(calc, aprob),
            advertencias = adv.map { it.mensaje() },
            unidadesConAdvertencia = adv.filterIsInstance<com.promedio.app.domain.Advertencia.PorcentajesEvaluaciones>()
                .map { it.unidadId }.toSet(),
            aprobatoriaMil = aprob,
            soloLectura = soloLectura,
            tienePendientes = Calculadora.tienePendientes(calc),
        )
    }

    fun renombrarCurso(curso: Curso, nombre: String) =
        viewModelScope.launch { c.academic.actualizarCurso(curso.copy(nombre = nombre)) }

    fun eliminarCurso(curso: Curso) = viewModelScope.launch { c.academic.eliminarCurso(curso) }

    fun guardarUnidad(
        cursoId: Long,
        existente: Unidad?,
        nombre: String,
        pctMil: Long,
        plantilla: List<Evaluacion> = emptyList(),
    ) = viewModelScope.launch { c.academic.guardarUnidad(cursoId, existente, nombre, pctMil, plantilla) }

    fun eliminarUnidad(u: Unidad) = viewModelScope.launch { c.academic.eliminarUnidad(u) }

    fun guardarEvaluacion(unidadId: Long, existente: Evaluacion?, nombre: String, pctMil: Long, notaMil: Long?) =
        viewModelScope.launch { c.academic.guardarEvaluacion(unidadId, existente, nombre, pctMil, notaMil) }

    fun eliminarEvaluacion(e: Evaluacion) = viewModelScope.launch { c.academic.eliminarEvaluacion(e) }

    // --- Agregar unidades desde una foto ---

    private val _foto = MutableStateFlow<FotoEstado>(FotoEstado.Nada)
    val foto: StateFlow<FotoEstado> = _foto.asStateFlow()

    fun uriParaCamara(): Uri = c.lectorFoto.uriParaCamara()

    fun leerFoto(uri: Uri) {
        _foto.value = FotoEstado.Leyendo
        viewModelScope.launch {
            _foto.value = try {
                val leidas = c.lectorFoto.leer(uri)
                if (leidas.isEmpty()) {
                    FotoEstado.Fallo(
                        "No encontré unidades ni porcentajes. Prueba con una captura de pantalla o una foto más nítida y de frente.",
                    )
                } else {
                    FotoEstado.Revisar(BorradorFoto(leidas))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("Promedio", "Fallo al leer la foto", e)
                FotoEstado.Fallo("No se pudo leer la imagen.")
            } finally {
                c.lectorFoto.borrarTemporales()
            }
        }
    }

    fun descartarFoto() {
        _foto.value = FotoEstado.Nada
    }

    fun guardarFoto(unidades: List<UnidadImportada>) {
        val estado = ui.value
        val curso = estado.curso ?: return
        _foto.value = FotoEstado.Nada
        viewModelScope.launch { c.academic.importarUnidades(curso.id, estado.unidades, unidades) }
    }

    companion object {
        fun factory(c: AppContainer, cursoId: Long): ViewModelProvider.Factory =
            viewModelFactory { initializer { CursoViewModel(c, cursoId) } }
    }
}
