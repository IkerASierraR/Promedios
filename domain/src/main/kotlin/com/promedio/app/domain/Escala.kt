package com.promedio.app.domain

import java.math.BigDecimal

/** Nota mínima y máxima posibles, en milésimas. */
data class Escala(val minMil: Long, val maxMil: Long) {
    init {
        require(minMil in 0 until maxMil && maxMil <= LIMITE_MIL) { "Escala no válida: $minMil a $maxMil" }
    }

    val minima: String get() = DecimalParser.formatearCorto(minMil)
    val maxima: String get() = DecimalParser.formatearCorto(maxMil)

    operator fun contains(notaMil: Long): Boolean = notaMil in minMil..maxMil

    /** Posición 0..1 de una nota dentro de la escala, para dibujar anillos, reglas y gráficos. */
    fun fraccion(valor: BigDecimal): Float =
        ((valor.toFloat() * 1000 - minMil) / (maxMil - minMil)).coerceIn(0f, 1f)

    override fun toString(): String = "$minima–$maxima"

    companion object {
        /** Tope razonable para una escala personalizada: 1000. */
        const val LIMITE_MIL = 1_000_000L

        val PREDETERMINADA = Escala(0, 20_000)
        val PRESETS = listOf(PREDETERMINADA, Escala(0, 10_000), Escala(1_000, 7_000), Escala(0, 100_000))

        /** null si los límites no forman una escala válida. */
        fun crear(minMil: Long, maxMil: Long): Escala? =
            if (minMil in 0 until maxMil && maxMil <= LIMITE_MIL) Escala(minMil, maxMil) else null
    }
}

/** Con qué se califica: la escala y la nota para aprobar, que siempre está dentro de ella. */
data class Reglas(val escala: Escala, val aprobatoriaMil: Long) {
    init {
        require(aprobatoriaMil in escala) { "La aprobatoria debe estar dentro de la escala" }
    }
}
