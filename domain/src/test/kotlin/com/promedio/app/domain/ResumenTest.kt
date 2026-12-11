package com.promedio.app.domain

import com.promedio.app.domain.casos.EvaluarCiclo
import com.promedio.app.domain.casos.EvaluarCurso
import com.promedio.app.domain.casos.ObservarCiclo
import com.promedio.app.domain.casos.ObservarResumen
import com.promedio.app.domain.casos.ResumirCiclo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ResumenTest {
    private val reglas = Reglas(Escala.PREDETERMINADA, 10_500)
    private fun nota(id: Long, nota: Long?) = cursoDePrueba(id, 100_000L to listOf(100_000L to nota))

    private suspend fun resumen(id: Long, ciclos: List<Ciclo>, cursos: Map<Long, List<CursoCompleto>>) =
        RepositorioFalso(ciclos, cursos).let { repo ->
            ObservarResumen(repo, ObservarCiclo(repo, AjustesFalsos(reglas), EvaluarCiclo(EvaluarCurso())), ResumirCiclo())(id).first()
        }

    private val ciclos = listOf(
        Ciclo(1, "2025-II", false, 100), Ciclo(2, "2026-I", false, 200), Ciclo(3, "2026-II", false, 300),
    )

    @Test
    fun resumenCompleto() = runTest {
        val r = resumen(
            2, ciclos,
            mapOf(
                1L to listOf(nota(10, 12_000)),
                2L to listOf(nota(20, 15_000), nota(21, 8_000), nota(22, 18_000), nota(23, null)),
                3L to listOf(nota(30, 20_000)),
            ),
        )!!
        assertEquals("13.66", DecimalParser.formatearTruncado(r.promedio!!))
        assertEquals(Estado.APROBADO, r.estado)
        assertEquals(2, r.aprobados)
        assertEquals(4, r.cursos.size)
        assertEquals(22L, r.mejor!!.curso.id)
        assertEquals(21L, r.masBajo!!.curso.id)
        // Compara con el anterior, no con el posterior: 13.66 - 12.00
        assertEquals("2025-II", r.comparacion!!.anterior.nombre)
        assertEquals("1.66", r.comparacion.diferencia.toPlainString())
    }

    @Test
    fun laDiferenciaPuedeSerNegativa() = runTest {
        val r = resumen(2, ciclos, mapOf(1L to listOf(nota(10, 15_000)), 2L to listOf(nota(20, 14_500))))!!
        assertEquals("-0.50", r.comparacion!!.diferencia.toPlainString())
        assertNull("con un solo curso no hay más bajo", r.masBajo)
    }

    @Test
    fun sinCicloAnteriorOSinNotasNoHayComparacion() = runTest {
        assertNull(resumen(1, ciclos, mapOf(1L to listOf(nota(10, 12_000))))!!.comparacion)
        assertNull(resumen(2, ciclos, mapOf(1L to listOf(nota(10, null)), 2L to listOf(nota(20, 12_000))))!!.comparacion)
        val vacio = resumen(2, ciclos, emptyMap())!!
        assertNull(vacio.promedio)
        assertNull(vacio.mejor)
        assertEquals(Estado.SIN_DATOS, vacio.estado)
        assertNull(resumen(99, ciclos, emptyMap()))
    }
}
