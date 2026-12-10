package com.promedio.app.domain.casos

import com.promedio.app.domain.Advertencia
import com.promedio.app.domain.Calculadora
import com.promedio.app.domain.Ciclo
import com.promedio.app.domain.Curso
import com.promedio.app.domain.CursoCalc
import com.promedio.app.domain.CursoCompleto
import com.promedio.app.domain.Estado
import com.promedio.app.domain.RepositorioAcademico
import com.promedio.app.domain.RepositorioAjustes
import com.promedio.app.domain.ResultadoNecesario
import com.promedio.app.domain.UnidadConEvaluaciones
import com.promedio.app.domain.aCalc
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import javax.inject.Inject

data class CursoResumen(val curso: Curso, val promedio: BigDecimal, val estado: Estado)

/** Promedio y estado de un curso. */
class EvaluarCurso @Inject constructor() {
    operator fun invoke(curso: CursoCompleto, aprobatoriaMil: Long): CursoResumen {
        val calc = curso.aCalc()
        return CursoResumen(curso.curso, Calculadora.promedioCurso(calc), Calculadora.estadoCurso(calc, aprobatoriaMil))
    }
}

data class CicloDetalle(val ciclo: Ciclo, val cursos: List<CursoResumen>)

/** Un ciclo con sus cursos evaluados. Sin id: el ciclo activo. null si no existe. */
class ObservarCiclo @Inject constructor(
    private val academico: RepositorioAcademico,
    private val ajustes: RepositorioAjustes,
    private val evaluar: EvaluarCurso,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(cicloId: Long?): Flow<CicloDetalle?> {
        val ciclos = if (cicloId == null) academico.cicloActivo() else academico.ciclo(cicloId)
        return combine(ciclos, ajustes.ajustes) { ciclo, a -> ciclo to (a.notaAprobatoriaMil ?: 0L) }
            .flatMapLatest { (ciclo, aprobatoria) ->
                if (ciclo == null) flowOf(null)
                else academico.cursosDeCiclo(ciclo.id).map { lista ->
                    CicloDetalle(ciclo, lista.map { evaluar(it, aprobatoria) })
                }
            }
    }
}

data class CursoDetalle(
    val curso: Curso,
    val unidades: List<UnidadConEvaluaciones>,
    val calc: CursoCalc,
    val promedio: BigDecimal,
    val estado: Estado,
    val advertencias: List<Advertencia>,
    val aprobatoriaMil: Long,
    /** El ciclo está cerrado. */
    val soloLectura: Boolean,
    val tienePendientes: Boolean,
)

/** Todo lo que muestra la pantalla de un curso. null si el curso ya no existe. */
class ObservarCurso @Inject constructor(
    private val academico: RepositorioAcademico,
    private val ajustes: RepositorioAjustes,
    private val evaluar: EvaluarCurso,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(cursoId: Long): Flow<CursoDetalle?> =
        combine(academico.curso(cursoId), ajustes.ajustes) { curso, a -> curso to (a.notaAprobatoriaMil ?: 0L) }
            .flatMapLatest { (curso, aprobatoria) ->
                if (curso == null) flowOf(null)
                else academico.ciclo(curso.curso.cicloId).map { construir(curso, aprobatoria, it?.activo != true) }
            }

    private fun construir(curso: CursoCompleto, aprobatoriaMil: Long, soloLectura: Boolean): CursoDetalle {
        val calc = curso.aCalc()
        val resumen = evaluar(curso, aprobatoriaMil)
        return CursoDetalle(
            curso = curso.curso,
            unidades = curso.unidades,
            calc = calc,
            promedio = resumen.promedio,
            estado = resumen.estado,
            advertencias = Calculadora.validarPorcentajes(calc),
            aprobatoriaMil = aprobatoriaMil,
            soloLectura = soloLectura,
            tienePendientes = Calculadora.tienePendientes(calc),
        )
    }
}

/** ¿Qué nota hace falta en una evaluación pendiente? Las demás pendientes usan su nota supuesta. */
class CalcularNotaNecesaria @Inject constructor() {
    operator fun invoke(
        curso: CursoCalc,
        objetivoId: Long,
        hipoteticas: Map<Long, Long>,
        aprobatoriaMil: Long,
    ): ResultadoNecesario = Calculadora.notaNecesaria(curso, objetivoId, hipoteticas, aprobatoriaMil)
}

/** Nombre automático para una unidad nueva: "Unidad N" (N = siguiente número libre). */
class SugerirNombreUnidad @Inject constructor() {
    private val patron = Regex("""(?i)^\s*unidad\s+(\d+)\s*$""")

    operator fun invoke(nombres: List<String>): String {
        val mayor = nombres.mapNotNull { patron.find(it)?.groupValues?.get(1)?.toIntOrNull() }.maxOrNull() ?: 0
        return "Unidad ${maxOf(nombres.size, mayor) + 1}"
    }
}
