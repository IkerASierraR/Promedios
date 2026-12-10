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

    /** Lo ya calificado y lo que falta, en pesos efectivos sobre el curso (0..1). */
    private class Avance(val aportes: BigDecimal, val pesoConNota: BigDecimal, val pesoPendiente: BigDecimal) {
        operator fun plus(o: Avance) =
            Avance(aportes + o.aportes, pesoConNota + o.pesoConNota, pesoPendiente + o.pesoPendiente)
    }

    private fun avance(curso: CursoCalc): Avance {
        var aportes = BigDecimal.ZERO
        var conNota = BigDecimal.ZERO
        var pendiente = BigDecimal.ZERO
        for (u in curso.unidades) for (e in u.evaluaciones) {
            val peso = pesoEfectivo(u, e)
            if (e.notaMil == null) {
                pendiente += peso
            } else {
                aportes += dec(e.notaMil).multiply(peso)
                conNota += peso
            }
        }
        return Avance(aportes, conNota, pendiente)
    }

    /** R12. */
    fun estadoCurso(curso: CursoCalc, reglas: Reglas): Estado =
        estado(avance(curso), dec(reglas.aprobatoriaMil), reglas.escala)

    /** Promedio simple de los cursos que ya tienen notas; null si ninguno tiene. */
    fun promedioCiclo(cursos: List<CursoCalc>, escala: Escala): BigDecimal? {
        val conNotas = cursos.filter(::tieneNotas)
        if (conNotas.isEmpty()) return null
        return conNotas.fold(BigDecimal.ZERO) { acc, c -> acc + promedioCurso(c, escala) }
            .divide(BigDecimal(conNotas.size), 10, RoundingMode.DOWN)
    }

    /** Las mismas reglas de un curso, aplicadas al promedio del ciclo. */
    fun estadoCiclo(cursos: List<CursoCalc>, reglas: Reglas): Estado {
        val conNotas = cursos.filter(::tieneNotas)
        if (conNotas.isEmpty()) return Estado.SIN_DATOS
        // Se suma en vez de promediar y se multiplica la meta: así no hay divisiones.
        val suma = conNotas.map(::avance).reduce(Avance::plus)
        return estado(suma, dec(reglas.aprobatoriaMil).multiply(BigDecimal(conNotas.size)), reglas.escala)
    }

    private fun tieneNotas(curso: CursoCalc): Boolean = avance(curso).pesoConNota.signum() > 0

    /** Todas las comparaciones son exactas, sin divisiones. */
    private fun estado(a: Avance, meta: BigDecimal, escala: Escala): Estado {
        fun conPendientesEn(notaMil: Long) = a.aportes + dec(notaMil).multiply(a.pesoPendiente)
        return when {
            a.pesoConNota.signum() == 0 -> Estado.SIN_DATOS
            conPendientesEn(escala.minMil) >= meta -> Estado.APROBADO
            conPendientesEn(escala.maxMil) < meta -> Estado.PERDIDO
            // aportes + (aportes / pesoConNota) × pesoPendiente >= meta
            a.aportes.multiply(a.pesoConNota + a.pesoPendiente) >= meta.multiply(a.pesoConNota) -> Estado.EN_CAMINO
            else -> Estado.EN_RIESGO
        }
    }

    /**
     * La misma nota en todo lo pendiente que alcanza justo para aprobar, hacia arriba a 2 decimales (R5).
     * null si no queda nada pendiente, si ya aprobó o si ya no alcanza.
     */
    fun notaNecesariaEnPendientes(curso: CursoCalc, reglas: Reglas): BigDecimal? {
        val a = avance(curso)
        if (a.pesoPendiente.signum() == 0) return null
        val faltante = dec(reglas.aprobatoriaMil) - a.aportes
        if (faltante <= dec(reglas.escala.minMil).multiply(a.pesoPendiente)) return null
        if (faltante > dec(reglas.escala.maxMil).multiply(a.pesoPendiente)) return null
        return faltante.divide(a.pesoPendiente, 2, RoundingMode.UP)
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
