package com.promedio.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class EscalaTest {
    private val chilena = Escala(1_000, 7_000)

    private fun curso(vararg evals: Pair<Long, Long?>) = CursoCalc(
        1, "C",
        listOf(UnidadCalc(1, "U", 100_000, evals.mapIndexed { i, (pct, nota) -> EvalCalc(i + 1L, "E$i", pct, nota) })),
    )

    @Test
    fun limitesValidos() {
        assertNull(Escala.crear(5_000, 5_000))
        assertNull(Escala.crear(7_000, 1_000))
        assertNull(Escala.crear(0, Escala.LIMITE_MIL + 1))
        assertEquals("1–7", chilena.toString())
        assertEquals(listOf("0–20", "0–10", "1–7", "0–100"), Escala.PRESETS.map { it.toString() })
    }

    @Test
    fun laAprobatoriaDebeEstarEnLaEscala() {
        assertThrows(IllegalArgumentException::class.java) { Reglas(chilena, 10_500) }
        assertEquals(4_000L, Reglas(chilena, 4_000).aprobatoriaMil)
    }

    @Test
    fun ajustesDeUnaVersionAnteriorQuedanEnCeroAVeinte() {
        val a = Ajustes(notaAprobatoriaMil = 10_500, tema = Tema.SISTEMA)
        assertEquals(Reglas(Escala(0, 20_000), 10_500), a.reglas)
    }

    @Test
    fun laFraccionRespetaElMinimo() {
        assertEquals(0f, chilena.fraccion(BigDecimal("1")), 0.001f)
        assertEquals(0.5f, chilena.fraccion(BigDecimal("4")), 0.001f)
        assertEquals(1f, chilena.fraccion(BigDecimal("9")), 0.001f)
        assertEquals(0.5f, Escala.PREDETERMINADA.fraccion(BigDecimal("10")), 0.001f)
    }

    @Test
    fun lasPendientesCuentanLaMinima() {
        // 50% con 6 y 50% pendiente (1) -> 3.5
        val c = curso(50_000L to 6_000L, 50_000L to null)
        assertEquals(0, BigDecimal("3.5").compareTo(Calculadora.promedioCurso(c, chilena)))
        assertEquals(0, BigDecimal("6.5").compareTo(Calculadora.promedioMaximo(c, chilena)))
    }

    @Test
    fun notaNecesariaEnOtraEscala() {
        val reglas = Reglas(chilena, 4_000)
        // (4 - 3) / 0.5 = 2
        val r = Calculadora.notaNecesaria(curso(50_000L to 6_000L, 50_000L to null), 2, emptyMap(), reglas)
        assertEquals("2.00", (r as ResultadoNecesario.Necesita).valor.toPlainString())
        // Aporta 3.5 y con la mínima (1 × 0.5) llega justo a 4.
        assertEquals(
            ResultadoNecesario.YaAprobado,
            Calculadora.notaNecesaria(curso(50_000L to 7_000L, 50_000L to null), 2, emptyMap(), reglas),
        )
        // 10% con 1: necesitaría más de 7 en otro 40% con la otra mitad en la mínima.
        assertEquals(
            ResultadoNecesario.Imposible,
            Calculadora.notaNecesaria(curso(60_000L to 1_000L, 40_000L to null), 2, emptyMap(), reglas),
        )
    }

    @Test
    fun validacionDeNotas() {
        assertTrue(DecimalParser.parsearNota("0.5", chilena) is DecimalParser.Resultado.Error)
        assertEquals("La nota debe estar entre 1 y 7", (DecimalParser.parsearNota("8", chilena) as DecimalParser.Resultado.Error).mensaje)
        assertEquals(DecimalParser.Resultado.Ok(100_000L), DecimalParser.parsearNota("100", Escala(0, 100_000)))
    }
}
