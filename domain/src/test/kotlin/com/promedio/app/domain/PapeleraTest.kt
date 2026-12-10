package com.promedio.app.domain

import com.promedio.app.domain.casos.RestaurarDePapelera
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.lang.reflect.Proxy
import java.math.BigDecimal

class PapeleraTest {
    private val curso = Curso(1, 1, "Redes", 0)
    private fun unidad(id: Long, eliminadoEn: Long? = null) = Unidad(id, 1, "Unidad $id", 50_000, id.toInt(), eliminadoEn)
    private fun eval(id: Long, unidadId: Long, nota: Long?, eliminadoEn: Long? = null) =
        Evaluacion(id, unidadId, "E$id", 100_000, nota, id.toInt(), eliminadoEn)

    @Test
    fun loEliminadoNoCuentaEnElPromedio() {
        val c = armarCurso(
            curso,
            listOf(
                UnidadConEvaluaciones(unidad(2, eliminadoEn = 9), listOf(eval(3, 2, 20_000))),
                UnidadConEvaluaciones(unidad(1), listOf(eval(2, 1, 20_000, eliminadoEn = 5), eval(1, 1, 10_000))),
            ),
        )
        assertEquals(listOf(1L), c.unidades.map { it.unidad.id })
        assertEquals(listOf(1L), c.unidades.single().evaluaciones.map { it.id })
        assertEquals(0, BigDecimal("5").compareTo(Calculadora.promedioCurso(c.aCalc(), Escala.PREDETERMINADA)))
        assertEquals(2, c.papelera.cantidad)
        assertEquals(listOf(3L), c.papelera.unidades.single().evaluaciones.map { it.id })
        assertFalse(c.papelera.evaluaciones.single().unidadEliminada)
    }

    @Test
    fun laPapeleraVaDeLoMasReciente() {
        val c = armarCurso(
            curso,
            listOf(UnidadConEvaluaciones(unidad(1), listOf(eval(1, 1, null, 5), eval(2, 1, null, 9), eval(3, 1, null, 7)))),
        )
        assertEquals(listOf(2L, 3L, 1L), c.papelera.evaluaciones.map { it.evaluacion.id })
    }

    @Test
    fun restaurarUnaEvaluacionTraeSuUnidadSoloSiEstabaEliminada() = runTest {
        val llamadas = mutableListOf<Pair<Any?, Any?>>()
        val repo = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(RepositorioAcademico::class.java)) { _, m, args ->
            if (m.name == "restaurar") llamadas += args[0] to args[1]
            Unit
        } as RepositorioAcademico
        val restaurar = RestaurarDePapelera(repo)
        restaurar(EvaluacionEliminada(eval(1, 1, null, 5), unidad(1, eliminadoEn = 6)))
        restaurar(EvaluacionEliminada(eval(2, 3, null, 5), unidad(3)))
        restaurar(unidad(4, eliminadoEn = 1))
        assertEquals(
            listOf<Pair<Any?, Any?>>(
                listOf(1L) to listOf(1L),
                emptyList<Long>() to listOf(2L),
                listOf(4L) to emptyList<Long>(),
            ),
            llamadas,
        )
    }
}
