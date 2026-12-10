package com.promedio.app.domain.casos

import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.Evaluacion
import com.promedio.app.domain.RepositorioAcademico
import com.promedio.app.domain.RepositorioAjustes
import com.promedio.app.domain.Unidad
import com.promedio.app.domain.UnidadConEvaluaciones
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

/** [acumulado]: promedio de lo calificado hasta esta evaluación, incluida. */
data class PuntoCurso(val evaluacion: Evaluacion, val unidad: Unidad, val acumulado: BigDecimal)

/**
 * Nota acumulada de un curso, evaluación por evaluación, en el orden en que aparecen.
 * Las pendientes no entran: cada punto pondera solo lo que ya tiene nota. Con todo calificado,
 * el último punto es el promedio del curso.
 */
class EvolucionDeCurso @Inject constructor() {
    operator fun invoke(unidades: List<UnidadConEvaluaciones>): List<PuntoCurso> {
        var aportes = BigDecimal.ZERO
        var pesos = BigDecimal.ZERO
        return unidades.flatMap { u -> u.evaluaciones.map { u.unidad to it } }.mapNotNull { (unidad, e) ->
            val nota = e.notaMil ?: return@mapNotNull null
            val peso = DecimalParser.aDecimal(unidad.porcentajeMil).multiply(DecimalParser.aDecimal(e.porcentajeMil))
            aportes += DecimalParser.aDecimal(nota).multiply(peso)
            pesos += peso
            if (pesos.signum() == 0) null else PuntoCurso(e, unidad, aportes.divide(pesos, 10, RoundingMode.DOWN))
        }
    }
}

/** Los ciclos cerrados con sus promedios, del más antiguo al más reciente. */
class ObservarHistorico @Inject constructor(
    private val academico: RepositorioAcademico,
    private val ajustes: RepositorioAjustes,
    private val evaluar: EvaluarCiclo,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<CicloDetalle>> = academico.historial().flatMapLatest { cerrados ->
        if (cerrados.isEmpty()) return@flatMapLatest flowOf(emptyList())
        val ciclos = cerrados.map { it.ciclo }.sortedWith(compareBy({ it.creadoEn }, { it.id }))
        combine(combine(ciclos.map { academico.cursosDeCiclo(it.id) }) { it.toList() }, ajustes.ajustes) { cursos, a ->
            ciclos.mapIndexed { i, c -> evaluar(c, cursos[i], a.reglas) }
        }
    }
}
