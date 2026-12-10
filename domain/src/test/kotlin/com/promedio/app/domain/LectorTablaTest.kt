package com.promedio.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class LectorTablaTest {

    private fun leer(palabras: List<Palabra>, escala: Escala = Escala.PREDETERMINADA, angulo: Float = 0f) =
        LectorTabla.leer(palabras, escala, angulo)

    private fun fila(y: Int, vararg celdas: Pair<Int, String>): List<Palabra> = celdas.flatMap { (x0, texto) ->
        var x = x0.toFloat()
        texto.split(" ").map { t ->
            val ancho = t.length * 6f
            Palabra(t, x + ancho / 2, y.toFloat(), x, x + ancho, 10f).also { x += ancho + 4 }
        }
    }

    private fun encabezado(y: Int) = fila(
        y, 78 to "Unidad", 151 to "Criterio", 252 to "Peso C.", 299 to "Peso U.", 346 to "Nota", 385 to "Fecha", 485 to "Descripción",
    )

    private fun eval(y: Int, n: Int, pct: Int, nota: String?, fecha: String, desc: String) =
        fila(y, *listOfNotNull(151 to "Evaluacion 0$n", 252 to "$pct %", nota?.let { 346 to it }, 385 to fecha, 485 to desc).toTypedArray()) +
            fila(y + 15, 385 to "10:46:00:000AM")

    private fun tabla(y: Int, romano: String, peso: Int, notas: List<String?>, total: String): List<Palabra> =
        encabezado(y) + fila(y + 27, 78 to "Unidad $romano", 299 to "$peso %") +
            eval(y + 54, 1, 35, notas[0], "Oct 07 2026", "Examen de unidad") +
            eval(y + 96, 2, 25, notas[1], "Oct 29 2026", "Practica calificada/laboratorios") +
            eval(y + 138, 3, 35, notas[2], "Nov 30 2026", "Trabajos de investigacion/expos") +
            eval(y + 180, 4, 5, notas[3], "Oct 28 2026", "Actitudinal") +
            fila(y + 221, 260 to "100 %", 346 to total)

    /** Misma disposición que la captura del sistema de notas de la universidad, con notas inventadas. */
    private val captura = fila(17, 8 to "CURSO DE EJEMPLO I") +
        tabla(51, "I", 34, listOf("13", "15", "9", "16"), "12.25") +
        tabla(316, "II", 34, listOf("8", "12", "14", "10"), "11.20") +
        tabla(580, "III", 32, listOf("10", "16", null, "18"), "8.40") +
        fila(844, 217 to "El promedio actual del curso es: 10")

    private fun comprobarCaptura(u: List<UnidadLeida>) {
        assertEquals(listOf("Unidad 1", "Unidad 2", "Unidad 3"), u.map { it.nombre })
        assertEquals(listOf(34_000L, 34_000L, 32_000L), u.map { it.porcentajeMil })
        assertEquals(listOf(12_250L, 11_200L, 8_400L), u.map { it.promedioImpresoMil })
        u.forEach {
            assertEquals(listOf(35_000L, 25_000L, 35_000L, 5_000L), it.evaluaciones.map { e -> e.porcentajeMil })
            assertEquals(
                listOf("Examen de unidad", "Practica calificada/laboratorios", "Trabajos de investigacion/expos", "Actitudinal"),
                it.evaluaciones.map { e -> e.nombre },
            )
            // El promedio calculado coincide con el impreso.
            val calc = Calculadora.promedioUnidad(it.evaluaciones.map { e -> EvalCalc(0, e.nombre, e.porcentajeMil, e.notaMil) }, Escala.PREDETERMINADA)
            assertEquals(0, calc.compareTo(DecimalParser.aDecimal(it.promedioImpresoMil!!)))
        }
        assertNull("la nota vacía queda pendiente", u[2].evaluaciones[2].notaMil)
    }

    @Test
    fun leeLaCapturaCompleta() = comprobarCaptura(leer(captura))

    @Test
    fun leeUnaFotoInclinada() {
        val r = Math.toRadians(4.0)
        val c = cos(r).toFloat()
        val s = sin(r).toFloat()
        val girada = captura.map {
            it.copy(x = it.x * c - it.y * s, y = it.x * s + it.y * c, izquierda = it.izquierda * c - it.y * s, derecha = it.derecha * c - it.y * s)
        }
        comprobarCaptura(leer(girada, angulo = 4f))
    }

    /** Formas en que ML Kit devuelve "25 %" en capturas reales. */
    @Test
    fun signoPorcentajeLeidoComoNueve() {
        comprobarCaptura(leer(captura.map { if (it.texto == "%") it.copy(texto = "9%") else it }))
        val pegado = leer(
            fila(0, 78 to "Unidad I", 299 to "349%") + fila(30, 151 to "Evaluacion 02", 252 to "259%", 346 to "15") +
                fila(60, 151 to "Evaluacion 04", 252 to "5 9%", 346 to "14") + fila(90, 260 to "1009%", 346 to "4.45"),
        ).single()
        assertEquals(34_000L, pegado.porcentajeMil)
        assertEquals(listOf(25_000L, 5_000L), pegado.evaluaciones.map { it.porcentajeMil })
        assertEquals(4_450L, pegado.promedioImpresoMil)
    }

    @Test
    fun romanosMalLeidos() {
        val u = leer(
            fila(0, 78 to "Unidad l", 299 to "50 %") + fila(30, 151 to "Examen", 252 to "100%", 346 to "15") +
                fila(60, 78 to "Unidad |l", 299 to "50%") + fila(90, 151 to "Examen", 252 to "100 %", 346 to "12,5"),
        )
        assertEquals(listOf("Unidad 1", "Unidad 2"), u.map { it.nombre })
        assertEquals(listOf(15_000L, 12_500L), u.map { it.evaluaciones.single().notaMil })
    }

    @Test
    fun evaluacionesSinUnidadQuedanSinPeso() {
        val u = leer(fila(0, 10 to "Practica", 200 to "40 %", 300 to "15") + fila(30, 10 to "Examen", 200 to "60 %"))
        assertNull(u.single().porcentajeMil)
        assertEquals(listOf(15_000L, null), u.single().evaluaciones.map { it.notaMil })
    }

    @Test
    fun elDiaDeLaFechaNoEsUnaNota() {
        val u = leer(fila(0, 10 to "Evaluacion 03", 200 to "35 %", 385 to "01 2026", 485 to "Trabajos"))
        assertNull(u.single().evaluaciones.single().notaMil)
    }

    @Test
    fun fotoSinTablaNoDevuelveNada() {
        assertTrue(leer(fila(0, 10 to "Hola esto es una foto cualquiera")).isEmpty())
        assertTrue(leer(emptyList()).isEmpty())
    }

    @Test
    fun laEscalaDecideQueNotasSonValidas() {
        fun nota(texto: String, escala: Escala) =
            leer(fila(0, 10 to "Examen final", 200 to "100 %", 300 to texto), escala).single().evaluaciones.single().notaMil
        assertEquals(85_000L, nota("85", Escala(0, 100_000)))
        assertEquals(100_000L, nota("100", Escala(0, 100_000)))
        assertNull("85 no cabe en 0–20", nota("85", Escala.PREDETERMINADA))
        assertEquals(6_500L, nota("6.5", Escala(1_000, 7_000)))
        assertNull("0 no cabe en 1–7", nota("0", Escala(1_000, 7_000)))
    }
}
