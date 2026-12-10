package com.promedio.app.domain.casos

import com.promedio.app.domain.Advertencia
import com.promedio.app.domain.Calculadora
import com.promedio.app.domain.Ciclo
import com.promedio.app.domain.Curso
import com.promedio.app.domain.CursoCalc
import com.promedio.app.domain.CursoCompleto
import com.promedio.app.domain.Estado
import com.promedio.app.domain.Papelera
import com.promedio.app.domain.Reglas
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

data class CursoResumen(
    val curso: Curso,
    val promedio: BigDecimal,
    val estado: Estado,
    /** Nota que hace falta en todo lo pendiente; null si no aplica (ver [Calculadora.notaNecesariaEnPendientes]). */
    val necesaria: BigDecimal?,
)

/** Promedio y estado de un curso. */
class EvaluarCurso @Inject constructor() {
    operator fun invoke(curso: CursoCompleto, reglas: Reglas): CursoResumen {
        val calc = curso.aCalc()
        return CursoResumen(
            curso = curso.curso,
            promedio = Calculadora.promedioCurso(calc, reglas.escala),
            estado = Calculadora.estadoCurso(calc, reglas),
            necesaria = Calculadora.notaNecesariaEnPendientes(calc, reglas),
        )
    }
}

/** [promedio]: media de los cursos que ya tienen notas; null si ninguno tiene. */
data class CicloDetalle(
    val ciclo: Ciclo,
    val cursos: List<CursoResumen>,
    val promedio: BigDecimal?,
    val estado: Estado,
)

/** Promedio y estado de un ciclo y de cada uno de sus cursos. */
class EvaluarCiclo @Inject constructor(private val evaluar: EvaluarCurso) {
    operator fun invoke(ciclo: Ciclo, cursos: List<CursoCompleto>, reglas: Reglas): CicloDetalle {
        val calc = cursos.map { it.aCalc() }
        return CicloDetalle(
            ciclo = ciclo,
            cursos = cursos.map { evaluar(it, reglas) },
            promedio = Calculadora.promedioCiclo(calc, reglas.escala),
            estado = Calculadora.estadoCiclo(calc, reglas),
        )
    }
}

/** Un ciclo con sus cursos evaluados. Sin id: el ciclo activo. null si no existe. */
class ObservarCiclo @Inject constructor(
    private val academico: RepositorioAcademico,
    private val ajustes: RepositorioAjustes,
    private val evaluar: EvaluarCiclo,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(cicloId: Long?): Flow<CicloDetalle?> {
        val ciclos = if (cicloId == null) academico.cicloActivo() else academico.ciclo(cicloId)
        return combine(ciclos, ajustes.ajustes) { ciclo, a -> ciclo to a.reglas }
            .flatMapLatest { (ciclo, reglas) ->
                if (ciclo == null) flowOf(null)
                else academico.cursosDeCiclo(ciclo.id).map { evaluar(ciclo, it, reglas) }
            }
    }
}

data class CursoDetalle(
    val curso: Curso,
    val unidades: List<UnidadConEvaluaciones>,
    /** Promedio de cada unidad, por id. */
    val promedios: Map<Long, BigDecimal>,
    val calc: CursoCalc,
    val promedio: BigDecimal,
    val estado: Estado,
    val advertencias: List<Advertencia>,
    val reglas: Reglas,
    /** El ciclo está cerrado. */
    val soloLectura: Boolean,
    val tienePendientes: Boolean,
    val papelera: Papelera,
    val evolucion: List<PuntoCurso>,
)

/** Todo lo que muestra la pantalla de un curso. null si el curso ya no existe. */
class ObservarCurso @Inject constructor(
    private val academico: RepositorioAcademico,
    private val ajustes: RepositorioAjustes,
    private val evaluar: EvaluarCurso,
    private val evolucion: EvolucionDeCurso,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(cursoId: Long): Flow<CursoDetalle?> =
        combine(academico.curso(cursoId), ajustes.ajustes) { curso, a -> curso to a.reglas }
            .flatMapLatest { (curso, reglas) ->
                if (curso == null) flowOf(null)
                else academico.ciclo(curso.curso.cicloId).map { construir(curso, reglas, it?.activo != true) }
            }

    private fun construir(curso: CursoCompleto, reglas: Reglas, soloLectura: Boolean): CursoDetalle {
        val calc = curso.aCalc()
        val resumen = evaluar(curso, reglas)
        return CursoDetalle(
            curso = curso.curso,
            unidades = curso.unidades,
            promedios = calc.unidades.associate { it.id to Calculadora.promedioUnidad(it.evaluaciones, reglas.escala) },
            calc = calc,
            promedio = resumen.promedio,
            estado = resumen.estado,
            advertencias = Calculadora.validarPorcentajes(calc),
            reglas = reglas,
            soloLectura = soloLectura,
            tienePendientes = Calculadora.tienePendientes(calc),
            papelera = curso.papelera,
            evolucion = evolucion(curso.unidades),
        )
    }
}

/** ¿Qué nota hace falta en una evaluación pendiente? Las demás pendientes usan su nota supuesta. */
class CalcularNotaNecesaria @Inject constructor() {
    operator fun invoke(
        curso: CursoCalc,
        objetivoId: Long,
        hipoteticas: Map<Long, Long>,
        reglas: Reglas,
    ): ResultadoNecesario = Calculadora.notaNecesaria(curso, objetivoId, hipoteticas, reglas)
}

/** Nombre automático para una unidad nueva: "Unidad N" (N = siguiente número libre). */
class SugerirNombreUnidad @Inject constructor() {
    private val patron = Regex("""(?i)^\s*unidad\s+(\d+)\s*$""")

    operator fun invoke(nombres: List<String>): String {
        val mayor = nombres.mapNotNull { patron.find(it)?.groupValues?.get(1)?.toIntOrNull() }.maxOrNull() ?: 0
        return "Unidad ${maxOf(nombres.size, mayor) + 1}"
    }
}
