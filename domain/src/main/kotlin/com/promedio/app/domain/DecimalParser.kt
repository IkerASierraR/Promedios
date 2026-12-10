package com.promedio.app.domain

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Convierte texto <-> milésimas (Long). Nunca usa Double/Float.
 * Acepta "," o "." como separador decimal y máximo 2 decimales (R2).
 * Se guarda en milésimas para mantener aritmética entera exacta.
 */
object DecimalParser {

    private val PATRON = Regex("""^\d{1,6}([.,]\d{0,2})?$""")
    private val DEMASIADOS_DECIMALES = Regex("""^\d+[.,]\d{3,}$""")

    const val NOTA_MAX_MIL = 20_000L
    const val PORCENTAJE_MAX_MIL = 100_000L

    sealed interface Resultado {
        data class Ok(val milesimas: Long) : Resultado
        data class Error(val mensaje: String) : Resultado
    }

    /** Devuelve milésimas o null si el formato no es válido. No valida rango. */
    fun aMilesimas(texto: String): Long? {
        val t = texto.trim()
        if (t.isEmpty() || !PATRON.matches(t)) return null
        val normal = t.replace(',', '.').removeSuffix(".")
        return BigDecimal(normal).movePointRight(3).longValueExact()
    }

    /** Parseo con validación de rango y mensaje de error en línea. */
    fun parsear(texto: String, minMil: Long, maxMil: Long, etiqueta: String = "El valor"): Resultado {
        val t = texto.trim()
        if (t.isEmpty()) return Resultado.Error("Campo obligatorio")
        if (DEMASIADOS_DECIMALES.matches(t)) return Resultado.Error("Máximo 2 decimales")
        val mil = aMilesimas(t) ?: return Resultado.Error("Número no válido")
        if (mil < minMil || mil > maxMil) {
            return Resultado.Error("$etiqueta debe estar entre ${formatearCorto(minMil)} y ${formatearCorto(maxMil)}")
        }
        return Resultado.Ok(mil)
    }

    fun parsearNota(texto: String) = parsear(texto, 0, NOTA_MAX_MIL, "La nota")
    fun parsearPorcentaje(texto: String) = parsear(texto, 0, PORCENTAJE_MAX_MIL, "El porcentaje")

    /** 10500 -> "10.50" (trunca si hubiera un tercer decimal). */
    fun formatear(milesimas: Long): String = aDecimal(milesimas).setScale(2, RoundingMode.DOWN).toPlainString()

    /** 10500 -> "10.5"; 30000 -> "30" (para campos de edición y porcentajes). */
    fun formatearCorto(milesimas: Long): String {
        val d = aDecimal(milesimas).stripTrailingZeros()
        return (if (d.scale() < 0) d.setScale(0) else d).toPlainString()
    }

    fun aDecimal(milesimas: Long): BigDecimal = BigDecimal.valueOf(milesimas, 3)

    /** Trunca a 2 decimales y formatea (R4). */
    fun formatearTruncado(valor: BigDecimal): String = valor.setScale(2, RoundingMode.DOWN).toPlainString()
}
