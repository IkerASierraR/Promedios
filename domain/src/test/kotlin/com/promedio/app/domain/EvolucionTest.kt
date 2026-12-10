package com.promedio.app.domain

import com.promedio.app.domain.casos.EvaluarCiclo
import com.promedio.app.domain.casos.EvaluarCurso
import com.promedio.app.domain.casos.EvolucionDeCurso
import com.promedio.app.domain.casos.ObservarHistorico
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EvolucionTest {
    private val reglas = Reglas(Escala.PREDETERMINADA, 10_500)
    private val evaluarCiclo = EvaluarCiclo(EvaluarCurso())

    private fun texto(valor: java.math.BigDecimal?) = valor?.let { DecimalParser.formatearTruncado(it) }

    @Test
    fun acumuladoEvaluacionPorEvaluacionSinPendientes() {
        val curso = cursoDePrueba(1, 50_000L to listOf(40_000L to 10_000L, 60_000L to null), 50_000L to listOf(100_000L to 16_000L))
        val puntos = EvolucionDeCurso()(curso.unidades)
        // 10; luego (10 × 0.20 + 16 × 0.50) / 0.70 = 14.285…
        assertEquals(listOf("10.00", "14.28"), puntos.map { texto(it.acumulado) })
        assertEquals(listOf("Unidad 1", "Unidad 2"), puntos.map { it.unidad.nombre })
    }

    @Test
    fun conTodoCalificadoTerminaEnElPromedioDelCurso() {
        val curso = cursoDePrueba(1, 34_000L to listOf(100_000L to 13_000L), 66_000L to listOf(30_000L to 8_000L, 70_000L to 15_000L))
        val ultimo = EvolucionDeCurso()(curso.unidades).last().acumulado
        assertEquals(0, ultimo.compareTo(Calculadora.promedioCurso(curso.aCalc(), reglas.escala)))
    }

    @Test
    fun sinNotasNoHayPuntos() {
        assertTrue(EvolucionDeCurso()(cursoDePrueba(1, 100_000L to listOf(100_000L to null)).unidades).isEmpty())
    }

    @Test
    fun promedioDelCicloIgnoraCursosSinNotas() {
        val ciclo = Ciclo(1, "2026-II", true, 0)
        fun conNota(id: Long, nota: Long?) = cursoDePrueba(id, 100_000L to listOf(100_000L to nota))
        val d = evaluarCiclo(ciclo, listOf(conNota(1, 12_000), conNota(2, 15_000), conNota(3, null)), reglas)
        assertEquals("13.50", texto(d.promedio))
        assertEquals(Estado.APROBADO, d.estado)

        val vacio = evaluarCiclo(ciclo, listOf(conNota(3, null)), reglas)
        assertNull(vacio.promedio)
        assertEquals(Estado.SIN_DATOS, vacio.estado)
        assertEquals(Estado.PERDIDO, evaluarCiclo(ciclo, listOf(conNota(1, 5_000), conNota(2, 15_000)), reglas).estado)
    }

    @Test
    fun estadoDelCicloConPendientes() {
        val ciclo = Ciclo(1, "2026-II", true, 0)
        fun mitad(id: Long, nota: Long) = cursoDePrueba(id, 100_000L to listOf(50_000L to nota, 50_000L to null))
        assertEquals(Estado.EN_CAMINO, evaluarCiclo(ciclo, listOf(mitad(1, 8_000), mitad(2, 13_000)), reglas).estado)
        assertEquals(Estado.EN_RIESGO, evaluarCiclo(ciclo, listOf(mitad(1, 8_000), mitad(2, 12_000)), reglas).estado)
    }

    @Test
    fun historicoDelMasAntiguoAlMasReciente() = runTest {
        val repo = RepositorioFalso(
            listOf(Ciclo(3, "2026-II", true, 300), Ciclo(2, "2026-I", false, 200), Ciclo(1, "2025-II", false, 100)),
            mapOf(
                1L to listOf(cursoDePrueba(1, 100_000L to listOf(100_000L to 11_000L))),
                2L to listOf(cursoDePrueba(2, 100_000L to listOf(100_000L to 14_000L))),
            ),
        )
        val h = ObservarHistorico(repo, AjustesFalsos(reglas), evaluarCiclo)().first()
        assertEquals(listOf("2025-II" to "11.00", "2026-I" to "14.00"), h.map { it.ciclo.nombre to texto(it.promedio) })
        assertTrue(ObservarHistorico(RepositorioFalso(), AjustesFalsos(reglas), evaluarCiclo)().first().isEmpty())
    }
}
