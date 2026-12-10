package com.promedio.app.ui

import com.promedio.app.domain.Escala
import com.promedio.app.ui.componentes.marcasDelEje
import org.junit.Assert.assertEquals
import org.junit.Test

class GraficosTest {
    private fun marcas(min: Long, max: Long) = marcasDelEje(Escala(min, max)).map { it / 1000.0 }

    @Test
    fun elEjeSeAjustaALaEscala() {
        assertEquals(listOf(0.0, 5.0, 10.0, 15.0, 20.0), marcas(0, 20_000))
        assertEquals(listOf(0.0, 2.0, 4.0, 6.0, 8.0, 10.0), marcas(0, 10_000))
        assertEquals(listOf(1.0, 3.0, 5.0, 7.0), marcas(1_000, 7_000))
        assertEquals(listOf(0.0, 20.0, 40.0, 60.0, 80.0, 100.0), marcas(0, 100_000))
        assertEquals(listOf(0.0, 1.0, 2.0, 3.0, 4.0, 4.5), marcas(0, 4_500))
        assertEquals(listOf(0.0, 0.5), marcas(0, 500))
    }
}
