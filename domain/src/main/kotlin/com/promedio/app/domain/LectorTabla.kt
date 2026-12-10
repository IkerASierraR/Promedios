package com.promedio.app.domain

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** Palabra reconocida en la foto, con su centro, bordes y alto en píxeles. */
data class Palabra(
    val texto: String,
    val x: Float,
    val y: Float,
    val izquierda: Float,
    val derecha: Float,
    val alto: Float,
)

data class EvalLeida(val nombre: String, val porcentajeMil: Long, val notaMil: Long?)

data class UnidadLeida(
    val nombre: String,
    /** null si no se encontró el peso de la unidad. */
    val porcentajeMil: Long?,
    val evaluaciones: List<EvalLeida>,
    /** Promedio de la unidad impreso en la foto: sirve para comprobar la lectura. */
    val promedioImpresoMil: Long? = null,
)

/**
 * Interpreta una tabla de notas (Unidad · Criterio · Peso · Nota · Fecha · Descripción)
 * a partir de las palabras reconocidas. No depende de Android ni del motor de reconocimiento.
 */
object LectorTabla {

    private const val NUM = """\d{1,3}(?:[.,]\d{1,2})?"""

    /** "Unidad II 34 %". El reconocedor puede confundir la I con l, | o 1. */
    private val UNIDAD = Regex("""(?i)^unidad\s*([ivxl|!1]{1,5}|\d{1,2}\b(?!\s*%))?\s*(?:($NUM)\s*%?)?$""")

    /** "100 % 10.85": fila de totales, sin nombre delante. */
    private fun total(digitos: Int) = Regex("""^$NUM\s*%\s*(\d{1,$digitos}(?:[.,]\d{1,2})?)?$""")

    /** "Evaluacion 01 35 % 12 Oct 07 2026 Examen de unidad". */
    private val EVALUACION = Regex("""^(.*?\p{L}.*?)\s+($NUM)\s*%\s*(.*)$""")
    private fun nota(digitos: Int) = Regex("""^(\d{1,$digitos}(?:[.,]\d{1,2})?)(?=\s|$)(?!\s+\d{4}\b)\s*(.*)$""")
    private val FECHA = Regex("""^(?:\p{L}{3,4}\.?\s*\d{1,2},?\s*\d{4}|\d{1,4}[/-]\d{1,2}[/-]\d{1,4})\s*(.*)$""")
    private val ENCABEZADO = Regex("""(?i)\b(criterio|nota|descripci[oó]n)\b""")

    private const val MAX_NOMBRE = 60

    /**
     * [escala]: una nota fuera de ella es un error de lectura y queda pendiente.
     * [anguloGrados]: inclinación del texto en la foto; se endereza antes de armar las filas.
     */
    fun leer(palabras: List<Palabra>, escala: Escala, anguloGrados: Float = 0f): List<UnidadLeida> {
        // Tantos dígitos enteros como la nota máxima: 2 en 0–20, 3 en 0–100.
        val digitos = (escala.maxMil / 1000).toString().length
        val patronTotal = total(digitos)
        val patronNota = nota(digitos)
        val unidades = mutableListOf<Borrador>()
        var actual: Borrador? = null
        for (fila in filas(enderezar(palabras, anguloGrados))) {
            val texto = textoDe(fila)

            val unidad = UNIDAD.find(texto)
            if (unidad != null && (unidad.groupValues[1].isNotEmpty() || unidad.groupValues[2].isNotEmpty())) {
                val numero = numeroDeUnidad(unidad.groupValues[1])
                    ?.takeIf { n -> unidades.none { it.numero == n } }
                    ?: ((unidades.maxOfOrNull { it.numero } ?: 0) + 1)
                actual = Borrador(numero, porcentaje(unidad.groupValues[2])).also { unidades += it }
                continue
            }

            val total = patronTotal.find(texto)
            if (total != null) {
                actual?.promedio = nota(total.groupValues[1], escala)
                actual?.cerrada = true
                continue
            }

            val eval = EVALUACION.find(texto)
            val pct = eval?.let { porcentaje(it.groupValues[2]) }
            if (eval != null && pct != null && !ENCABEZADO.containsMatchIn(eval.groupValues[1])) {
                val destino = actual?.takeUnless { it.cerrada }
                    ?: Borrador((unidades.maxOfOrNull { it.numero } ?: 0) + 1, null).also { unidades += it; actual = it }
                destino.evaluaciones += evaluacion(eval.groupValues[1], pct, eval.groupValues[3], patronNota, escala)
            }
        }
        return unidades.filter { it.evaluaciones.isNotEmpty() || it.porcentaje != null }.map {
            UnidadLeida("Unidad ${it.numero}", it.porcentaje, it.evaluaciones.toList(), it.promedio)
        }
    }

    private class Borrador(val numero: Int, val porcentaje: Long?) {
        val evaluaciones = mutableListOf<EvalLeida>()
        var promedio: Long? = null
        var cerrada = false
    }

    /** Usa la descripción como nombre ("Examen de unidad"); si no hay, el criterio ("Evaluacion 01"). */
    private fun evaluacion(criterio: String, pct: Long, resto: String, patronNota: Regex, escala: Escala): EvalLeida {
        val conNota = patronNota.find(resto)
        val trasNota = conNota?.groupValues?.get(2) ?: resto
        val descripcion = FECHA.find(trasNota)?.groupValues?.get(1) ?: trasNota
        val nombre = descripcion.trim().takeIf { d -> d.count { it.isLetter() } >= 3 } ?: criterio.trim()
        return EvalLeida(nombre.replace(Regex("""\s*/\s*"""), "/").take(MAX_NOMBRE), pct, conNota?.let { nota(it.groupValues[1], escala) })
    }

    /**
     * Une la fila en un texto y arregla el "%", que el reconocedor suele leer como "9%":
     * "25 %" llega como "25 9%" (pegado al número, a menos de un renglón) o como "259%".
     */
    private fun textoDe(fila: List<Palabra>): String {
        val partes = fila.mapIndexed { i, p ->
            val previa = fila.getOrNull(i - 1)
            val signoSuelto = previa != null && SIGNO_MAL_LEIDO.matches(p.texto) && NUMERO.matches(previa.texto) &&
                p.izquierda - previa.derecha < p.alto
            val pegado = PORCENTAJE_PEGADO.find(p.texto)?.groupValues?.get(1)
            when {
                signoSuelto -> "%"
                pegado != null && pegado.toInt() > 100 -> "${pegado.dropLast(1)}%"
                else -> p.texto
            }
        }
        return partes.joinToString(" ").trim()
    }

    private val NUMERO = Regex("^$NUM$")
    private val SIGNO_MAL_LEIDO = Regex("""^\d%$""")
    private val PORCENTAJE_PEGADO = Regex("""^(\d{3,4})%$""")

    private fun nota(texto: String, escala: Escala): Long? = DecimalParser.aMilesimas(texto)?.takeIf { it in escala }

    private fun porcentaje(texto: String): Long? =
        DecimalParser.aMilesimas(texto)?.takeIf { it <= DecimalParser.PORCENTAJE_MAX_MIL }

    private fun numeroDeUnidad(texto: String): Int? {
        if (texto.isEmpty()) return null
        texto.toIntOrNull()?.let { n -> if (texto.any { it != '1' }) return n }
        // Romano: l, |, ! y 1 son casi siempre una I mal leída.
        val romano = texto.uppercase().map { if (it in "L|!1") 'I' else it }.joinToString("")
        return listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X").indexOf(romano)
            .takeIf { it >= 0 }?.plus(1)
    }

    private fun enderezar(palabras: List<Palabra>, grados: Float): List<Palabra> {
        if (abs(grados) < 0.2f) return palabras
        val r = Math.toRadians(-grados.toDouble())
        val c = cos(r).toFloat()
        val s = sin(r).toFloat()
        return palabras.map {
            it.copy(
                x = it.x * c - it.y * s,
                y = it.x * s + it.y * c,
                izquierda = it.izquierda * c - it.y * s,
                derecha = it.derecha * c - it.y * s,
            )
        }
    }

    /** Agrupa por altura: dos palabras son de la misma fila si sus centros distan menos de medio renglón. */
    private fun filas(palabras: List<Palabra>): List<List<Palabra>> {
        if (palabras.isEmpty()) return emptyList()
        val alto = palabras.map { it.alto }.sorted()[palabras.size / 2]
        val filas = mutableListOf<MutableList<Palabra>>()
        for (p in palabras.sortedBy { it.y }) {
            val fila = filas.lastOrNull()?.takeIf { f -> abs(f.map { it.y }.average() - p.y) < alto * 0.55f }
            if (fila != null) fila += p else filas += mutableListOf(p)
        }
        return filas.map { f -> f.sortedBy { it.izquierda } }
    }
}
