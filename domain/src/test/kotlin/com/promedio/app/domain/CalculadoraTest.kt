package com.promedio.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class CalculadoraTest {

    private val escala = Escala.PREDETERMINADA
    private fun reglas(aprobatoria: String) = Reglas(escala, mil(aprobatoria))

    private fun mil(texto: String): Long = DecimalParser.aMilesimas(texto)!!

    private fun eval(id: Long, pct: String, nota: String?) =
        EvalCalc(id, "Eval $id", mil(pct), nota?.let { mil(it) })

    private fun unidad(id: Long, pct: String, vararg evals: EvalCalc) =
        UnidadCalc(id, "Unidad $id", mil(pct), evals.toList())

    private fun curso(vararg unidades: UnidadCalc) = CursoCalc(1, "Curso", unidades.toList())

    // --- T1.7 casos mínimos ---

    @Test
    fun promedioUnidad_practica40_examen60() {
        // Unidad 1 (40%): Práctica 40% = 12, Examen 60% = 14 -> 13.20
        val u = unidad(1, "40", eval(1, "40", "12"), eval(2, "60", "14"))
        assertEquals("13.20", DecimalParser.formatearTruncado(Calculadora.promedioUnidad(u.evaluaciones, escala)))
        // Aporte al curso: 13.2 * 40% = 5.28
        assertEquals(0, BigDecimal("5.28").compareTo(Calculadora.promedioCurso(curso(u), escala)))
    }

    @Test
    fun promedio10_499_seTruncaYNoAprueba() {
        // 50% con 10.49 y 50% con 10.5 -> 10.495 exacto
        val c = curso(
            unidad(1, "50", eval(1, "100", "10.49")),
            unidad(2, "50", eval(2, "100", "10.5")),
        )
        val prom = Calculadora.promedioCurso(c, escala)
        assertEquals(0, BigDecimal("10.495").compareTo(prom))
        assertEquals("10.49", DecimalParser.formatearTruncado(prom))
        assertFalse(Calculadora.aprueba(prom, mil("10.5")))
        assertEquals(Estado.DESAPROBADO, Calculadora.estadoCurso(c, reglas("10.5")))
    }

    @Test
    fun necesita11_conAporte7_2YPeso0_3() {
        // U1 60%: nota 12 -> aporte 7.2. U2 40%: Práctica 25% = 0 (calificada), Examen 75% pendiente -> peso 0.3
        val c = curso(
            unidad(1, "60", eval(1, "100", "12")),
            unidad(2, "40", eval(2, "25", "0"), eval(3, "75", null)),
        )
        assertEquals(0, BigDecimal("0.3").compareTo(Calculadora.pesoEfectivo(c.unidades[1], c.unidades[1].evaluaciones[1])))
        val r = Calculadora.notaNecesaria(c, 3, emptyMap(), reglas("10.5"))
        assertTrue(r is ResultadoNecesario.Necesita)
        assertEquals("11.00", (r as ResultadoNecesario.Necesita).valor.toPlainString())
    }

    @Test
    fun necesariaMayorA20_esImposible() {
        // Aporte 0, objetivo con peso 0.3 -> necesitaría 35
        val c = curso(
            unidad(1, "70", eval(1, "100", "0")),
            unidad(2, "30", eval(2, "100", null)),
        )
        assertEquals(ResultadoNecesario.Imposible, Calculadora.notaNecesaria(c, 2, emptyMap(), reglas("10.5")))
        assertEquals(Estado.DESAPROBADO, Calculadora.estadoCurso(c, reglas("10.5")))
    }

    @Test
    fun necesariaMenorOIgualA0_esYaAprobado() {
        val c = curso(
            unidad(1, "70", eval(1, "100", "16")), // 11.2
            unidad(2, "30", eval(2, "100", null)),
        )
        assertEquals(ResultadoNecesario.YaAprobado, Calculadora.notaNecesaria(c, 2, emptyMap(), reglas("10.5")))
        assertEquals(Estado.APROBADO, Calculadora.estadoCurso(c, reglas("10.5")))
        // Exactamente igual a la aprobatoria también es YaAprobado (necesaria = 0)
        val c2 = curso(
            unidad(1, "70", eval(1, "100", "15")), // 10.5
            unidad(2, "30", eval(2, "100", null)),
        )
        assertEquals(ResultadoNecesario.YaAprobado, Calculadora.notaNecesaria(c2, 2, emptyMap(), reglas("10.5")))
    }

    @Test
    fun pesoEfectivo0_esPesoCero() {
        val c = curso(
            unidad(1, "100", eval(1, "100", "10"), eval(2, "0", null)),
        )
        assertEquals(ResultadoNecesario.PesoCero, Calculadora.notaNecesaria(c, 2, emptyMap(), reglas("10.5")))
    }

    @Test
    fun porcentajesQueSuman90_advierteYNoNormaliza() {
        val c = curso(
            unidad(1, "50", eval(1, "100", "20")),
            unidad(2, "40", eval(2, "60", "20"), eval(3, "30", "20")),
        )
        val adv = Calculadora.validarPorcentajes(c)
        assertEquals(2, adv.size)
        assertTrue(adv.any { it is Advertencia.PorcentajesUnidades && it.sumaMil == 90_000L })
        assertTrue(adv.any { it is Advertencia.PorcentajesEvaluaciones && it.sumaMil == 90_000L })
        // Sin normalizar: 20*50% + (20*90%)*40% = 10 + 7.2 = 17.2
        assertEquals(0, BigDecimal("17.2").compareTo(Calculadora.promedioCurso(c, escala)))
        assertTrue(Advertencia.PorcentajesUnidades("Curso", 90_000L).mensaje().contains("90%"))
    }

    @Test
    fun parseoComaYPunto_yRechazoDe4Decimales() {
        assertEquals(10_500L, DecimalParser.aMilesimas("10,5"))
        assertEquals(10_500L, DecimalParser.aMilesimas("10.5"))
        assertNull(DecimalParser.aMilesimas("10.555"))
        assertTrue(DecimalParser.parsearNota("10.555", escala) is DecimalParser.Resultado.Error)
        assertEquals(DecimalParser.Resultado.Error("Máximo 2 decimales"), DecimalParser.parsearNota("10,555", escala))
        assertEquals(10_550L, DecimalParser.aMilesimas("10.55"))
        assertEquals(DecimalParser.Resultado.Ok(10_500L), DecimalParser.parsearNota("10,5", escala))
    }

    // --- Casos adicionales ---

    @Test
    fun necesaria_seAjustaHaciaArriba() {
        // U1 70% nota 10 -> 7; objetivo 30% -> (10.5 - 7)/0.3 = 11.6666... -> 11.67
        val c = curso(
            unidad(1, "70", eval(1, "100", "10")),
            unidad(2, "30", eval(2, "100", null)),
        )
        val r = Calculadora.notaNecesaria(c, 2, emptyMap(), reglas("10.5")) as ResultadoNecesario.Necesita
        assertEquals("11.67", r.valor.toPlainString())
    }

    @Test
    fun hipoteticas_seUsanParaLasDemasPendientes() {
        // U1 50% pendiente (hipotética 12 -> 6), U2 50% objetivo -> (10.5 - 6)/0.5 = 9
        val c = curso(
            unidad(1, "50", eval(1, "100", null)),
            unidad(2, "50", eval(2, "100", null)),
        )
        val r = Calculadora.notaNecesaria(c, 2, mapOf(1L to mil("12")), reglas("10.5")) as ResultadoNecesario.Necesita
        assertEquals("9.00", r.valor.toPlainString())
        // Sin hipotética (=0): 10.5 / 0.5 = 21 -> imposible
        assertEquals(ResultadoNecesario.Imposible, Calculadora.notaNecesaria(c, 2, emptyMap(), reglas("10.5")))
        assertEquals(Estado.EN_CURSO, Calculadora.estadoCurso(c, reglas("10.5")))
    }

    @Test
    fun parser_rangosYFormatos() {
        assertTrue(DecimalParser.parsearNota("20.001", escala) is DecimalParser.Resultado.Error)
        assertTrue(DecimalParser.parsearNota("", escala) is DecimalParser.Resultado.Error)
        assertTrue(DecimalParser.parsearNota("abc", escala) is DecimalParser.Resultado.Error)
        assertTrue(DecimalParser.parsearPorcentaje("100.001") is DecimalParser.Resultado.Error)
        assertEquals(DecimalParser.Resultado.Ok(20_000L), DecimalParser.parsearNota("20", escala))
        assertEquals(DecimalParser.Resultado.Ok(0L), DecimalParser.parsearNota("0", escala))
        assertEquals(12_000L, DecimalParser.aMilesimas("12."))
        assertEquals("10.50", DecimalParser.formatear(10_500))
        assertEquals("11.75", DecimalParser.formatear(11_750))
        assertEquals("10.5", DecimalParser.formatearCorto(10_500))
        assertEquals("30", DecimalParser.formatearCorto(30_000))
    }
}
