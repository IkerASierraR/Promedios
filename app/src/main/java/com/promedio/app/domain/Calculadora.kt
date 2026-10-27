package com.promedio.app.domain

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Lógica pura de cálculo. Todo con BigDecimal exacto (R3).
 * Los valores devueltos por promedioUnidad / promedioCurso son EXACTOS;
 * para mostrarlos se truncan con [truncar] (R4).
 */
object Calculadora {

    private val CIEN = BigDecimal(100)
    private val DIEZ_MIL = BigDecimal(10_000)
    private val VEINTE = BigDecimal(20)

    private fun dec(mil: Long): BigDecimal = DecimalParser.aDecimal(mil)

    /** Peso efectivo de una evaluación en el curso (fracción 0..1) (R8). */
    fun pesoEfectivo(unidad: UnidadCalc, eval: EvalCalc): BigDecimal =
        dec(unidad.porcentajeMil).multiply(dec(eval.porcentajeMil)).divide(DIEZ_MIL)

    /** R6: Σ nota × %eval / 100, pendientes = 0. Resultado exacto. */
    fun promedioUnidad(evaluaciones: List<EvalCalc>): BigDecimal =
        evaluaciones.fold(BigDecimal.ZERO) { acc, e ->
            val nota = e.notaMil ?: return@fold acc
            acc + dec(nota).multiply(dec(e.porcentajeMil)).divide(CIEN)
        }

    /** R7 + R9: Σ promedioUnidad × %unidad / 100. Resultado exacto. */
    fun promedioCurso(unidades: List<UnidadCalc>): BigDecimal =
        unidades.fold(BigDecimal.ZERO) { acc, u ->
            acc + promedioUnidad(u.evaluaciones).multiply(dec(u.porcentajeMil)).divide(CIEN)
        }

    fun promedioCurso(curso: CursoCalc): BigDecimal = promedioCurso(curso.unidades)

    /** Trunca a 3 decimales (R4). */
    fun truncar(valor: BigDecimal): BigDecimal = valor.setScale(3, RoundingMode.DOWN)

    /** R11: comparación exacta. */
    fun aprueba(promedio: BigDecimal, aprobatoriaMil: Long): Boolean = promedio >= dec(aprobatoriaMil)

    /** Promedio suponiendo que todas las pendientes valen [notaPendientesMil]. */
    private fun promedioConPendientes(curso: CursoCalc, notaPendientesMil: Long): BigDecimal =
        promedioCurso(curso.unidades.map { u ->
            u.copy(evaluaciones = u.evaluaciones.map { e ->
                if (e.pendiente) e.copy(notaMil = notaPendientesMil) else e
            })
        })

    /** R12. */
    fun estadoCurso(curso: CursoCalc, aprobatoriaMil: Long): Estado = when {
        aprueba(promedioConPendientes(curso, 0), aprobatoriaMil) -> Estado.APROBADO
        !aprueba(promedioConPendientes(curso, DecimalParser.NOTA_MAX_MIL), aprobatoriaMil) -> Estado.DESAPROBADO
        else -> Estado.EN_CURSO
    }

    /**
     * R13–R17. [hipoteticas]: id de evaluación pendiente -> nota supuesta en milésimas (por defecto 0).
     * Las notas reales siempre tienen prioridad sobre una hipotética con el mismo id.
     */
    fun notaNecesaria(
        curso: CursoCalc,
        objetivoId: Long,
        hipoteticas: Map<Long, Long>,
        aprobatoriaMil: Long,
    ): ResultadoNecesario {
        var aportes = BigDecimal.ZERO
        var pesoObjetivo: BigDecimal? = null
        for (u in curso.unidades) {
            for (e in u.evaluaciones) {
                val peso = pesoEfectivo(u, e)
                val nota = e.notaMil
                when {
                    e.id == objetivoId -> pesoObjetivo = peso
                    nota != null -> aportes += dec(nota).multiply(peso)
                    else -> aportes += dec(hipoteticas[e.id] ?: 0L).multiply(peso)
                }
            }
        }
        val peso = requireNotNull(pesoObjetivo) { "La evaluación objetivo no pertenece al curso" }
        if (peso.signum() == 0) return ResultadoNecesario.PesoCero

        val faltante = dec(aprobatoriaMil) - aportes
        return when {
            faltante.signum() <= 0 -> ResultadoNecesario.YaAprobado
            faltante > VEINTE.multiply(peso) -> ResultadoNecesario.Imposible
            // Para valores positivos, UP == techo: sacar esa nota garantiza aprobar (R5).
            else -> ResultadoNecesario.Necesita(faltante.divide(peso, 3, RoundingMode.UP))
        }
    }

    /** R18: advertencias cuando los porcentajes no suman 100. */
    fun validarPorcentajes(curso: CursoCalc): List<Advertencia> {
        val lista = mutableListOf<Advertencia>()
        if (curso.unidades.isNotEmpty()) {
            val suma = curso.unidades.sumOf { it.porcentajeMil }
            if (suma != DecimalParser.PORCENTAJE_MAX_MIL) lista += Advertencia.PorcentajesUnidades(curso.nombre, suma)
        }
        for (u in curso.unidades) {
            if (u.evaluaciones.isEmpty()) continue
            val suma = u.evaluaciones.sumOf { it.porcentajeMil }
            if (suma != DecimalParser.PORCENTAJE_MAX_MIL) {
                lista += Advertencia.PorcentajesEvaluaciones(u.id, u.nombre, suma)
            }
        }
        return lista
    }

    fun tienePendientes(curso: CursoCalc): Boolean =
        curso.unidades.any { u -> u.evaluaciones.any { it.pendiente } }
}
