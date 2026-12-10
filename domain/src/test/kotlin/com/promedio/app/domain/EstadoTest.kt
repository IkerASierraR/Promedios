package com.promedio.app.domain

import com.promedio.app.domain.casos.EvaluarCurso
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EstadoTest {
    private val reglas = Reglas(Escala.PREDETERMINADA, 10_500)

    private fun curso(vararg evals: Pair<Long, Long?>) = CursoCompleto(
        Curso(1, 1, "C", 0),
        listOf(
            UnidadConEvaluaciones(
                Unidad(1, 1, "U", 100_000, 0),
                evals.mapIndexed { i, (pct, nota) -> Evaluacion(i + 1L, 1, "E$i", pct, nota, i) },
            ),
        ),
    )

    private fun estado(vararg evals: Pair<Long, Long?>, reglas: Reglas = this.reglas) =
        EvaluarCurso()(curso(*evals), reglas).estado

    @Test
    fun sinNingunaNota() {
        assertEquals(Estado.SIN_DATOS, estado(50_000L to null, 50_000L to null))
        assertEquals(Estado.SIN_DATOS, EvaluarCurso()(CursoCompleto(Curso(1, 1, "C", 0), emptyList()), reglas).estado)
    }

    @Test
    fun aprobadoAunqueLoPendienteSeaLaMinima() {
        assertEquals(Estado.APROBADO, estado(60_000L to 17_500L, 40_000L to null)) // 10.5 justo
        assertEquals(Estado.APROBADO, estado(100_000L to 10_500L))
    }

    @Test
    fun enCaminoSiApruebaConSuPromedioActual() {
        assertEquals(Estado.EN_CAMINO, estado(50_000L to 10_500L, 50_000L to null)) // justo
        assertEquals(Estado.EN_CAMINO, estado(50_000L to 15_000L, 50_000L to null))
    }

    @Test
    fun enRiesgoSiNecesitaMasQueSuPromedioActual() {
        assertEquals(Estado.EN_RIESGO, estado(50_000L to 10_490L, 50_000L to null))
        assertEquals(Estado.EN_RIESGO, estado(50_000L to 1_000L, 50_000L to null)) // necesita 20 justo
    }

    @Test
    fun perdidoSiNiConLaMaximaAprueba() {
        assertEquals(Estado.PERDIDO, estado(50_000L to 990L, 50_000L to null))
        assertEquals(Estado.PERDIDO, estado(100_000L to 10_490L))
    }

    @Test
    fun losMismosEstadosEnOtraEscala() {
        val chilena = Reglas(Escala(1_000, 7_000), 4_000)
        assertEquals(Estado.APROBADO, estado(50_000L to 7_000L, 50_000L to null, reglas = chilena))
        assertEquals(Estado.EN_CAMINO, estado(50_000L to 4_000L, 50_000L to null, reglas = chilena))
        assertEquals(Estado.EN_RIESGO, estado(50_000L to 3_000L, 50_000L to null, reglas = chilena))
        assertEquals(Estado.PERDIDO, estado(60_000L to 1_500L, 40_000L to null, reglas = chilena))
    }

    @Test
    fun notaQueFaltaEnLoPendiente() {
        fun falta(vararg e: Pair<Long, Long?>) = EvaluarCurso()(curso(*e), reglas).necesaria?.toPlainString()
        assertEquals("13.00", falta(50_000L to 8_000L, 50_000L to null))
        assertEquals("11.34", falta(40_000L to 9_250L, 30_000L to null, 30_000L to null)) // 11.333… hacia arriba
        assertNull("ya aprobó", falta(60_000L to 18_000L, 40_000L to null))
        assertNull("ya no alcanza", falta(90_000L to 5_000L, 10_000L to null))
        assertNull("sin pendientes", falta(100_000L to 12_000L))
        assertEquals("sin datos también se sabe", "10.50", falta(50_000L to null, 50_000L to null))
    }
}
