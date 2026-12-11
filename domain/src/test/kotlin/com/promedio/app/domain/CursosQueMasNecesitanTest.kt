package com.promedio.app.domain

import com.promedio.app.domain.casos.CursosQueMasNecesitan
import com.promedio.app.domain.casos.EvaluarCurso
import org.junit.Assert.assertEquals
import org.junit.Test

class CursosQueMasNecesitanTest {
    private val reglas = Reglas(Escala.PREDETERMINADA, 10_500)
    private fun mitad(id: Long, nota: Long?) =
        EvaluarCurso()(cursoDePrueba(id, 100_000L to listOf(50_000L to nota, 50_000L to null)), reglas)

    @Test
    fun losTresMasExigentesQueAunSePuedenAprobar() {
        val cursos = listOf(
            mitad(1, 12_000), // necesita 9
            mitad(2, 5_000), // 16
            mitad(3, 500), // perdido
            mitad(4, 8_000), // 13
            mitad(5, 10_000), // 11
            EvaluarCurso()(cursoDePrueba(6, 100_000L to listOf(100_000L to 18_000L)), reglas), // aprobado
        )
        assertEquals(listOf(2L, 4L, 5L), CursosQueMasNecesitan()(cursos).map { it.curso.id })
        assertEquals(listOf("16.00", "13.00", "11.00"), CursosQueMasNecesitan()(cursos).map { it.necesaria!!.toPlainString() })
    }
}
