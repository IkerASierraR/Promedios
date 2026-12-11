package com.promedio.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.promedio.app.domain.Ajustes
import com.promedio.app.domain.Ciclo
import com.promedio.app.domain.CicloConConteo
import com.promedio.app.domain.Curso
import com.promedio.app.domain.CursoCalc
import com.promedio.app.domain.Evaluacion
import com.promedio.app.domain.EvaluacionEliminada
import com.promedio.app.domain.Escala
import com.promedio.app.domain.LectorDeFotos
import com.promedio.app.domain.Reglas
import com.promedio.app.domain.RepositorioAcademico
import com.promedio.app.domain.RepositorioAjustes
import com.promedio.app.domain.Tema
import com.promedio.app.domain.Unidad
import com.promedio.app.domain.UnidadImportada
import com.promedio.app.domain.casos.CalcularNotaNecesaria
import com.promedio.app.domain.casos.CicloDetalle
import com.promedio.app.domain.casos.CursoDetalle
import com.promedio.app.domain.casos.ObservarCiclo
import com.promedio.app.domain.casos.ObservarCurso
import com.promedio.app.domain.casos.ObservarHistorico
import com.promedio.app.domain.casos.ObservarResumen
import com.promedio.app.domain.casos.RestaurarDePapelera
import com.promedio.app.domain.casos.ResumenCiclo
import com.promedio.app.domain.casos.SugerirNombreUnidad
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

internal fun <T> Flow<T>.estado(vm: ViewModel, inicial: T): StateFlow<T> =
    stateIn(vm.viewModelScope, SharingStarted.WhileSubscribed(5_000), inicial)

/** Dato observado: distingue "cargando" de "no existe" ([valor] null). */
data class Carga<T>(val cargando: Boolean = true, val valor: T? = null)

// ---------------- Ajustes / Primer arranque ----------------

@HiltViewModel
class AjustesViewModel @Inject constructor(
    private val repo: RepositorioAjustes,
    private val academico: RepositorioAcademico,
) : ViewModel() {
    /** null mientras carga. */
    val ajustes: StateFlow<Ajustes?> = repo.ajustes.estado(this, null)

    fun guardarReglas(reglas: Reglas) = viewModelScope.launch { repo.guardarReglas(reglas) }

    /** Notas ya guardadas que quedarían fuera de una escala nueva. */
    suspend fun notasFuera(escala: Escala): Int = academico.contarNotasFuera(escala)
    fun guardarTema(tema: Tema) = viewModelScope.launch { repo.guardarTema(tema) }
    fun guardarColorDinamico(activo: Boolean) = viewModelScope.launch { repo.guardarColorDinamico(activo) }
}

// ---------------- Ciclo (Inicio y Ciclo pasado) ----------------

/** [cicloId] null = ciclo activo. */
@HiltViewModel(assistedFactory = CicloViewModel.Factory::class)
class CicloViewModel @AssistedInject constructor(
    @Assisted cicloId: Long?,
    private val repo: RepositorioAcademico,
    observarCiclo: ObservarCiclo,
) : ViewModel() {

    val ui: StateFlow<Carga<CicloDetalle>> = observarCiclo(cicloId).map { Carga(false, it) }.estado(this, Carga())

    fun crearCiclo(nombre: String) = viewModelScope.launch { repo.crearCiclo(nombre) }
    fun renombrarCiclo(ciclo: Ciclo, nombre: String) = viewModelScope.launch { repo.renombrarCiclo(ciclo, nombre) }
    fun cerrarCiclo(ciclo: Ciclo) = viewModelScope.launch { repo.cerrarCiclo(ciclo.id) }
    fun reactivarCiclo(ciclo: Ciclo) = viewModelScope.launch { repo.activarCiclo(ciclo.id) }
    fun eliminarCiclo(ciclo: Ciclo) = viewModelScope.launch { repo.eliminarCiclo(ciclo) }
    fun crearCurso(cicloId: Long, nombre: String) = viewModelScope.launch { repo.crearCurso(cicloId, nombre) }

    @AssistedFactory
    interface Factory {
        fun crear(cicloId: Long?): CicloViewModel
    }
}

// ---------------- Evolución ----------------

/** [cicloId] null = ciclo activo. */
@HiltViewModel(assistedFactory = EvolucionCicloViewModel.Factory::class)
class EvolucionCicloViewModel @AssistedInject constructor(
    @Assisted cicloId: Long?,
    observarCiclo: ObservarCiclo,
    observarHistorico: ObservarHistorico,
) : ViewModel() {
    val ciclo: StateFlow<Carga<CicloDetalle>> = observarCiclo(cicloId).map { Carga(false, it) }.estado(this, Carga())

    /** null mientras carga. */
    val historico: StateFlow<List<CicloDetalle>?> = observarHistorico().estado(this, null)

    @AssistedFactory
    interface Factory {
        fun crear(cicloId: Long?): EvolucionCicloViewModel
    }
}

@HiltViewModel(assistedFactory = EvolucionCursoViewModel.Factory::class)
class EvolucionCursoViewModel @AssistedInject constructor(
    @Assisted cursoId: Long,
    observarCurso: ObservarCurso,
) : ViewModel() {
    val ui: StateFlow<Carga<CursoDetalle>> = observarCurso(cursoId).map { Carga(false, it) }.estado(this, Carga())

    @AssistedFactory
    interface Factory {
        fun crear(cursoId: Long): EvolucionCursoViewModel
    }
}

// ---------------- Resumen del ciclo ----------------

@HiltViewModel(assistedFactory = ResumenViewModel.Factory::class)
class ResumenViewModel @AssistedInject constructor(
    @Assisted cicloId: Long,
    observarResumen: ObservarResumen,
) : ViewModel() {
    val ui: StateFlow<Carga<ResumenCiclo>> = observarResumen(cicloId).map { Carga(false, it) }.estado(this, Carga())

    @AssistedFactory
    interface Factory {
        fun crear(cicloId: Long): ResumenViewModel
    }
}

// ---------------- Historial ----------------

@HiltViewModel
class HistorialViewModel @Inject constructor(repo: RepositorioAcademico) : ViewModel() {
    val ciclos: StateFlow<List<CicloConConteo>?> = repo.historial().estado(this, null)
}

// ---------------- Detalle de curso ----------------

sealed interface FotoEstado {
    data object Nada : FotoEstado
    data object Leyendo : FotoEstado
    data class Fallo(val mensaje: String) : FotoEstado
    data class Revisar(val borrador: BorradorFoto) : FotoEstado
}

@HiltViewModel(assistedFactory = CursoViewModel.Factory::class)
class CursoViewModel @AssistedInject constructor(
    @Assisted private val cursoId: Long,
    private val repo: RepositorioAcademico,
    private val lector: LectorDeFotos,
    private val ajustes: RepositorioAjustes,
    private val sugerirNombre: SugerirNombreUnidad,
    private val restaurarDePapelera: RestaurarDePapelera,
    private val calcularNecesaria: CalcularNotaNecesaria,
    observarCurso: ObservarCurso,
) : ViewModel() {

    val ui: StateFlow<Carga<CursoDetalle>> = observarCurso(cursoId).map { Carga(false, it) }.estado(this, Carga())

    fun nombreSugerido(): String = sugerirNombre(ui.value.valor?.unidades.orEmpty().map { it.unidad.nombre })

    fun notaNecesaria(curso: CursoCalc, objetivoId: Long, hipoteticas: Map<Long, Long>, reglas: Reglas) =
        calcularNecesaria(curso, objetivoId, hipoteticas, reglas)

    fun renombrarCurso(curso: Curso, nombre: String) =
        viewModelScope.launch { repo.actualizarCurso(curso.copy(nombre = nombre)) }

    fun eliminarCurso(curso: Curso) = viewModelScope.launch { repo.eliminarCurso(curso) }

    fun guardarUnidad(existente: Unidad?, nombre: String, pctMil: Long, plantilla: List<Evaluacion> = emptyList()) =
        viewModelScope.launch { repo.guardarUnidad(cursoId, existente, nombre, pctMil, plantilla) }

    fun enviarAPapelera(u: Unidad) = viewModelScope.launch { repo.enviarAPapelera(u) }
    fun enviarAPapelera(e: Evaluacion) = viewModelScope.launch { repo.enviarAPapelera(e) }

    fun guardarEvaluacion(unidadId: Long, existente: Evaluacion?, nombre: String, pctMil: Long, notaMil: Long?) =
        viewModelScope.launch { repo.guardarEvaluacion(unidadId, existente, nombre, pctMil, notaMil) }

    // --- Papelera ---

    fun restaurar(u: Unidad) = viewModelScope.launch { restaurarDePapelera(u) }
    fun restaurar(e: EvaluacionEliminada) = viewModelScope.launch { restaurarDePapelera(e) }
    fun eliminarDefinitivamente(u: Unidad) = viewModelScope.launch { repo.eliminarDefinitivamente(u) }
    fun eliminarDefinitivamente(e: Evaluacion) = viewModelScope.launch { repo.eliminarDefinitivamente(e) }
    fun vaciarPapelera() = viewModelScope.launch { repo.vaciarPapelera(cursoId) }

    // --- Agregar unidades desde una foto ---

    private val _foto = MutableStateFlow<FotoEstado>(FotoEstado.Nada)
    val foto: StateFlow<FotoEstado> = _foto.asStateFlow()

    fun uriParaCamara(): String = lector.uriParaCamara()

    fun leerFoto(uri: String) {
        _foto.value = FotoEstado.Leyendo
        viewModelScope.launch {
            _foto.value = try {
                val escala = ajustes.ajustes.first().escala
                val leidas = lector.leer(uri, escala)
                if (leidas.isEmpty()) {
                    FotoEstado.Fallo(
                        "No encontré unidades ni porcentajes. Prueba con una captura de pantalla o una foto más nítida y de frente.",
                    )
                } else {
                    FotoEstado.Revisar(BorradorFoto(leidas, escala))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                FotoEstado.Fallo("No se pudo leer la imagen.")
            }
        }
    }

    fun descartarFoto() {
        _foto.value = FotoEstado.Nada
    }

    fun guardarFoto(unidades: List<UnidadImportada>) {
        _foto.value = FotoEstado.Nada
        viewModelScope.launch { repo.importarUnidades(cursoId, unidades) }
    }

    @AssistedFactory
    interface Factory {
        fun crear(cursoId: Long): CursoViewModel
    }
}
