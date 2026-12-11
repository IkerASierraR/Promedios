package com.promedio.app.domain

import com.promedio.app.domain.casos.HayCicloActivo
import com.promedio.app.domain.casos.ObservarPendientes
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PendientesTest {
    @Test
    fun soloLoPendienteDelCicloActivo() = runTest {
        val repo = RepositorioFalso(
            listOf(Ciclo(1, "Actual", true, 2), Ciclo(2, "Viejo", false, 1)),
            mapOf(
                1L to listOf(
                    cursoDePrueba(1, 50_000L to listOf(50_000L to 12_000L, 50_000L to null), 50_000L to listOf(100_000L to null)),
                    cursoDePrueba(2, 100_000L to listOf(100_000L to 15_000L)),
                ),
                2L to listOf(cursoDePrueba(3, 100_000L to listOf(100_000L to null))),
            ),
        )
        val p = ObservarPendientes(repo)().first()
        assertEquals(listOf(1L), p.map { it.curso.id })
        assertEquals(listOf("Unidad 1 E2", "Unidad 2 E1"), p.single().pendientes.map { "${it.unidad.nombre} ${it.evaluacion.nombre}" })
        assertTrue(HayCicloActivo(repo)())
    }

    @Test
    fun sinCicloActivo() = runTest {
        assertTrue(ObservarPendientes(RepositorioFalso())().first().isEmpty())
        assertFalse(HayCicloActivo(RepositorioFalso())())
    }
}
