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

enum class Estado(val texto: String) {
    /** Aprueba aunque saque la mínima en todo lo pendiente. */
    APROBADO("Aprobado"),

    /** Aprueba si en lo pendiente mantiene su promedio actual. */
    EN_CAMINO("En camino"),

    /** Todavía puede aprobar, pero necesita más que su promedio actual. */
    EN_RIESGO("En riesgo"),

    /** No aprueba ni con la máxima en todo lo pendiente. */
    PERDIDO("Perdido"),

    /** Aún no tiene notas. */
    SIN_DATOS("Sin datos"),
}

sealed interface ResultadoNecesario {
    /** [valor] ya ajustado hacia arriba a 2 decimales (R5). */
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
