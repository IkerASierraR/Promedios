package com.promedio.app.domain.casos

import com.promedio.app.domain.Calculadora
import com.promedio.app.domain.Ciclo
import com.promedio.app.domain.Estado
import com.promedio.app.domain.RepositorioAcademico
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.math.BigDecimal
import javax.inject.Inject

/** [diferencia]: promedio de este ciclo menos el del anterior, con los valores que se muestran (2 decimales). */
data class Comparacion(val anterior: Ciclo, val diferencia: BigDecimal)

data class ResumenCiclo(
    val ciclo: Ciclo,
    /** null si ningún curso tiene notas. */
    val promedio: BigDecimal?,
    val estado: Estado,
    val cursos: List<CursoResumen>,
    val aprobados: Int,
    val mejor: CursoResumen?,
    /** null si solo un curso tiene notas. */
    val masBajo: CursoResumen?,
    /** null si no hay un ciclo anterior con notas. */
    val comparacion: Comparacion?,
)

class ResumirCiclo @Inject constructor() {
    /** [anterior]: el ciclo que se creó justo antes, si existe. */
    operator fun invoke(detalle: CicloDetalle, anterior: CicloDetalle?): ResumenCiclo {
        val conNotas = detalle.cursos.filter { it.estado != Estado.SIN_DATOS }
        val promedio = detalle.promedio
        val previo = anterior?.promedio
        return ResumenCiclo(
            ciclo = detalle.ciclo,
            promedio = promedio,
            estado = detalle.estado,
            cursos = detalle.cursos,
            aprobados = detalle.cursos.count { it.estado == Estado.APROBADO },
            mejor = conNotas.maxByOrNull { it.promedio },
            masBajo = if (conNotas.size > 1) conNotas.minByOrNull { it.promedio } else null,
            comparacion = if (promedio != null && previo != null) {
                Comparacion(anterior.ciclo, Calculadora.truncar(promedio) - Calculadora.truncar(previo))
            } else null,
        )
    }
}

/** Resumen de un ciclo, cerrado o no. null si no existe. No se guarda nada: se calcula al mostrarlo. */
class ObservarResumen @Inject constructor(
    private val academico: RepositorioAcademico,
    private val observarCiclo: ObservarCiclo,
    private val resumir: ResumirCiclo,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(cicloId: Long): Flow<ResumenCiclo?> =
        combine(observarCiclo(cicloId), academico.historial()) { detalle, cerrados ->
            val previo = detalle?.let { d ->
                cerrados.map { it.ciclo }
                    .filter { it.id != d.ciclo.id && it.creadoEn <= d.ciclo.creadoEn }
                    .maxByOrNull { it.creadoEn }
            }
            detalle to previo
        }.flatMapLatest { (detalle, previo) ->
            when {
                detalle == null -> flowOf(null)
                previo == null -> flowOf(resumir(detalle, null))
                else -> combine(flowOf(detalle), observarCiclo(previo.id)) { d, p -> resumir(d, p) }
            }
        }
}
