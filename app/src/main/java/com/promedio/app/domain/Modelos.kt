package com.promedio.app.domain

import java.math.BigDecimal

/** Modelos de dominio simples, sin dependencias de Android. Valores en milésimas. */
data class EvalCalc(
    val id: Long,
    val nombre: String,
    val porcentajeMil: Long,
    val notaMil: Long?,
) {
    val pendiente: Boolean get() = notaMil == null
}

data class UnidadCalc(
    val id: Long,
    val nombre: String,
    val porcentajeMil: Long,
    val evaluaciones: List<EvalCalc>,
)

data class CursoCalc(
    val id: Long,
    val nombre: String,
    val unidades: List<UnidadCalc>,
)

enum class Estado { APROBADO, EN_CURSO, DESAPROBADO }

sealed interface ResultadoNecesario {
    /** [valor] ya ajustado hacia arriba a 3 decimales (R5). */
    data class Necesita(val valor: BigDecimal) : ResultadoNecesario
    data object YaAprobado : ResultadoNecesario
    data object Imposible : ResultadoNecesario
    data object PesoCero : ResultadoNecesario
}

sealed interface Advertencia {
    val sumaMil: Long

    data class PorcentajesUnidades(val curso: String, override val sumaMil: Long) : Advertencia
    data class PorcentajesEvaluaciones(val unidadId: Long, val unidad: String, override val sumaMil: Long) : Advertencia

    fun mensaje(): String = when (this) {
        is PorcentajesUnidades ->
            "Los porcentajes de las unidades suman ${DecimalParser.formatearCorto(sumaMil)}%, no 100%"
        is PorcentajesEvaluaciones ->
            "En \"$unidad\" los porcentajes suman ${DecimalParser.formatearCorto(sumaMil)}%, no 100%"
    }
}
