package com.promedio.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.promedio.app.domain.UnidadImportada
import com.promedio.app.domain.Calculadora
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.Escala
import com.promedio.app.domain.EvalCalc
import com.promedio.app.domain.EvalLeida
import com.promedio.app.domain.UnidadCalc
import com.promedio.app.domain.UnidadLeida
import com.promedio.app.ui.componentes.valorDecimal
import java.math.BigDecimal

/** Lo leído de la foto, editable mientras el usuario lo revisa. Nada se guarda hasta que confirma. */
class BorradorFoto(leidas: List<UnidadLeida>, private val escala: Escala) {
    val unidades = mutableStateListOf<UnidadBorrador>().apply { addAll(leidas.map { UnidadBorrador(it, escala) }) }

    /** null si no queda ninguna unidad o si falta o es inválido algún campo. */
    fun listo(): List<UnidadImportada>? =
        unidades.map { it.listo() ?: return null }.takeIf { it.isNotEmpty() }

    /** Promedio del curso con lo que hay ahora en los campos; null si alguno es inválido. */
    fun promedio(): BigDecimal? = listo()?.let { lista ->
        Calculadora.promedioCurso(
            lista.map { u ->
                UnidadCalc(0, u.nombre, u.porcentajeMil, u.evaluaciones.map { EvalCalc(0, it.nombre, it.porcentajeMil, it.notaMil) })
            },
            escala,
        )
    }
}

class UnidadBorrador(leida: UnidadLeida, private val escala: Escala) {
    val nombre = leida.nombre
    val promedioImpresoMil = leida.promedioImpresoMil
    var porcentaje by mutableStateOf(leida.porcentajeMil?.let { DecimalParser.formatearCorto(it) } ?: "")
    val evaluaciones = mutableStateListOf<EvalBorrador>().apply { addAll(leida.evaluaciones.map { EvalBorrador(it, escala) }) }

    fun listo(): UnidadImportada? {
        val pct = valorDecimal(porcentaje, DecimalParser::parsearPorcentaje) ?: return null
        return UnidadImportada(nombre, pct, evaluaciones.map { it.listo() ?: return null })
    }

    /** Promedio con lo que hay ahora en los campos; null si alguno es inválido. */
    fun promedio(): BigDecimal? {
        val evals = evaluaciones.map { it.listo() ?: return null }
        return Calculadora.promedioUnidad(evals.map { EvalCalc(0, it.nombre, it.porcentajeMil, it.notaMil) }, escala)
    }

    /** ¿El promedio calculado es el impreso en la foto? null si la foto no lo trae o hay campos inválidos. */
    fun coincide(): Boolean? {
        val impreso = promedioImpresoMil ?: return null
        return ((promedio() ?: return null) - DecimalParser.aDecimal(impreso)).abs() <= TOLERANCIA
    }

    private companion object {
        val TOLERANCIA = BigDecimal("0.01")
    }
}

class EvalBorrador(leida: EvalLeida, private val escala: Escala) {
    var nombre by mutableStateOf(leida.nombre)
    var porcentaje by mutableStateOf(DecimalParser.formatearCorto(leida.porcentajeMil))
    var nota by mutableStateOf(leida.notaMil?.let { DecimalParser.formatearCorto(it) } ?: "")

    fun porcentajeValido() = valorDecimal(porcentaje, DecimalParser::parsearPorcentaje) != null
    private fun valorNota() = valorDecimal(nota) { DecimalParser.parsearNota(it, escala) }
    fun notaValida() = nota.isBlank() || valorNota() != null

    fun listo(): EvalLeida? {
        val pct = valorDecimal(porcentaje, DecimalParser::parsearPorcentaje) ?: return null
        if (nombre.isBlank() || !notaValida()) return null
        return EvalLeida(nombre.trim(), pct, if (nota.isBlank()) null else valorNota())
    }
}
