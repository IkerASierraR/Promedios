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

    private fun dec(mil: Long): BigDecimal = DecimalParser.aDecimal(mil)

    /** Peso efectivo de una evaluación en el curso (fracción 0..1) (R8). */
    fun pesoEfectivo(unidad: UnidadCalc, eval: EvalCalc): BigDecimal =
        dec(unidad.porcentajeMil).multiply(dec(eval.porcentajeMil)).divide(DIEZ_MIL)

    /** R6: Σ nota × %eval / 100; las pendientes cuentan la nota mínima de la escala. Resultado exacto. */
    fun promedioUnidad(evaluaciones: List<EvalCalc>, escala: Escala): BigDecimal =
        evaluaciones.fold(BigDecimal.ZERO) { acc, e ->
            acc + dec(e.notaMil ?: escala.minMil).multiply(dec(e.porcentajeMil)).divide(CIEN)
        }

    /** R7 + R9: Σ promedioUnidad × %unidad / 100. Resultado exacto. */
    fun promedioCurso(unidades: List<UnidadCalc>, escala: Escala): BigDecimal =
        unidades.fold(BigDecimal.ZERO) { acc, u ->
            acc + promedioUnidad(u.evaluaciones, escala).multiply(dec(u.porcentajeMil)).divide(CIEN)
        }

    fun promedioCurso(curso: CursoCalc, escala: Escala): BigDecimal = promedioCurso(curso.unidades, escala)

    /** Trunca a 2 decimales (R4). */
    fun truncar(valor: BigDecimal): BigDecimal = valor.setScale(2, RoundingMode.DOWN)

    /** R11: comparación exacta. */
    fun aprueba(promedio: BigDecimal, aprobatoriaMil: Long): Boolean = promedio >= dec(aprobatoriaMil)

    /** El mejor promedio posible: todas las pendientes con la nota máxima. */
    fun promedioMaximo(curso: CursoCalc, escala: Escala): BigDecimal =
        promedioCurso(curso.unidades.map { u ->
            u.copy(evaluaciones = u.evaluaciones.map { e -> if (e.pendiente) e.copy(notaMil = escala.maxMil) else e })
        }, escala)

    /** R12. */
    fun estadoCurso(curso: CursoCalc, reglas: Reglas): Estado = when {
        aprueba(promedioCurso(curso, reglas.escala), reglas.aprobatoriaMil) -> Estado.APROBADO
        !aprueba(promedioMaximo(curso, reglas.escala), reglas.aprobatoriaMil) -> Estado.DESAPROBADO
        else -> Estado.EN_CURSO
    }

    /**
     * R13–R17. [hipoteticas]: id de evaluación pendiente -> nota supuesta en milésimas (por defecto, la mínima).
     * Las notas reales siempre tienen prioridad sobre una hipotética con el mismo id.
     */
    fun notaNecesaria(
        curso: CursoCalc,
        objetivoId: Long,
        hipoteticas: Map<Long, Long>,
        reglas: Reglas,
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
                    else -> aportes += dec(hipoteticas[e.id] ?: reglas.escala.minMil).multiply(peso)
                }
            }
        }
        val peso = requireNotNull(pesoObjetivo) { "La evaluación objetivo no pertenece al curso" }
        if (peso.signum() == 0) return ResultadoNecesario.PesoCero

        val faltante = dec(reglas.aprobatoriaMil) - aportes
        return when {
            faltante <= dec(reglas.escala.minMil).multiply(peso) -> ResultadoNecesario.YaAprobado
            faltante > dec(reglas.escala.maxMil).multiply(peso) -> ResultadoNecesario.Imposible
            // Para valores positivos, UP == techo: sacar esa nota garantiza aprobar (R5).
            else -> ResultadoNecesario.Necesita(faltante.divide(peso, 2, RoundingMode.UP))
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
