package com.promedio.app.ui.componentes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.Escala
import com.promedio.app.ui.LocalReglas
import com.promedio.app.ui.theme.EstiloNumero
import java.math.BigDecimal

/** [etiqueta]: texto corto bajo el eje. [valor] null = sin datos: ocupa su lugar, pero no se dibuja. */
data class PuntoGrafico(val etiqueta: String, val valor: BigDecimal?)

enum class FormaGrafico { BARRAS, LINEA }

private val PASOS = listOf(1L, 2L, 5L, 10L, 20L, 25L, 50L, 100L, 200L, 250L, 500L).map { it * 1000 }

/** Valores del eje vertical, en milésimas: de 3 a 6 divisiones redondas, siempre con los dos extremos. */
internal fun marcasDelEje(escala: Escala): List<Long> {
    val rango = escala.maxMil - escala.minMil
    val paso = PASOS.firstOrNull { rango / it in 2..5 && rango >= it * 2 } ?: return listOf(escala.minMil, escala.maxMil)
    val marcas = generateSequence(escala.minMil) { it + paso }.takeWhile { it < escala.maxMil }.toList()
    // Si la última división queda muy pegada al máximo, sobra.
    val ultima = marcas.last()
    return (if (escala.maxMil - ultima < paso / 2) marcas.dropLast(1) else marcas) + escala.maxMil
}

/** "Ingeniería de software" -> "Ingeni. de softw.": que ninguna palabra se parta entre dos líneas. */
internal fun abreviar(nombre: String): String = nombre.split(" ").joinToString(" ") { if (it.length > 8) it.take(6) + "." else it }

/**
 * Gráfico de una sola serie. El eje vertical es la escala de notas completa y la línea punteada,
 * la nota aprobatoria. Se toca una barra o un punto para elegirlo.
 */
@Composable
fun GraficoNotas(
    puntos: List<PuntoGrafico>,
    forma: FormaGrafico,
    seleccion: Int?,
    onSeleccion: (Int) -> Unit,
    descripcion: String,
    modifier: Modifier = Modifier,
    alto: Dp = 232.dp,
) {
    val esquema = MaterialTheme.colorScheme
    val reglas = LocalReglas.current
    val medidor = rememberTextMeasurer()
    val estiloEje = MaterialTheme.typography.labelMedium.merge(EstiloNumero).copy(color = esquema.onSurfaceVariant)
    val estiloValor = estiloEje.merge(TextStyle(fontWeight = FontWeight.ExtraBold, color = esquema.onSurface))
    val marcas = remember(reglas.escala) { marcasDelEje(reglas.escala) }

    val entrada = remember { Animatable(0f) }
    LaunchedEffect(Unit) { entrada.animateTo(1f, tween(500, easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f))) }

    BoxWithConstraints(modifier.fillMaxWidth().semantics { contentDescription = descripcion }) {
        val anchoEje = 34.dp
        val minimo = if (forma == FormaGrafico.BARRAS) 60.dp else 32.dp
        val util = maxWidth - anchoEje
        // Si no caben, el gráfico se desplaza en horizontal y el eje se queda quieto.
        val anchoPunto = maxOf(minimo, util / puntos.size.coerceAtLeast(1))
        val arriba = 22.dp
        val abajo = if (forma == FormaGrafico.BARRAS) 38.dp else 24.dp

        Row(Modifier.height(alto)) {
            Canvas(Modifier.width(anchoEje).height(alto)) {
                val base = size.height - abajo.toPx()
                val tope = arriba.toPx()
                marcas.forEach { m ->
                    val y = base - (base - tope) * reglas.escala.fraccion(DecimalParser.aDecimal(m))
                    val t = medidor.measure(DecimalParser.formatearCorto(m), estiloEje)
                    drawText(t, topLeft = Offset(size.width - t.size.width - 8.dp.toPx(), y - t.size.height / 2f))
                }
            }
            val desplazamiento = rememberScrollState()
            LaunchedEffect(desplazamiento.maxValue) {
                // En una línea lo último es lo más nuevo: se empieza por ahí.
                if (forma == FormaGrafico.LINEA) desplazamiento.scrollTo(desplazamiento.maxValue)
            }
            Row(Modifier.horizontalScroll(desplazamiento)) {
                Canvas(
                    Modifier
                        .width(anchoPunto * puntos.size)
                        .height(alto)
                        .pointerInput(puntos) {
                            detectTapGestures { p ->
                                val i = (p.x / anchoPunto.toPx()).toInt().coerceIn(0, puntos.lastIndex)
                                if (puntos[i].valor != null) onSeleccion(i)
                            }
                        },
                ) {
                    val base = size.height - abajo.toPx()
                    val tope = arriba.toPx()
                    val paso = anchoPunto.toPx()
                    fun y(v: BigDecimal) = base - (base - tope) * reglas.escala.fraccion(v)
                    fun x(i: Int) = paso * (i + 0.5f)

                    marcas.forEach { m ->
                        val yy = y(DecimalParser.aDecimal(m))
                        drawLine(esquema.outlineVariant, Offset(0f, yy), Offset(size.width, yy), 1.dp.toPx())
                    }

                    when (forma) {
                        FormaGrafico.BARRAS -> puntos.forEachIndexed { i, p ->
                            val v = p.valor ?: return@forEachIndexed
                            val ancho = minOf(28.dp.toPx(), paso * 0.5f)
                            val alturaFinal = (base - y(v)).coerceAtLeast(2.dp.toPx())
                            val altura = alturaFinal * entrada.value
                            val r = CornerRadius(minOf(6.dp.toPx(), altura))
                            drawPath(
                                Path().apply {
                                    addRoundRect(
                                        RoundRect(
                                            Rect(Offset(x(i) - ancho / 2, base - altura), Size(ancho, altura)),
                                            topLeft = r, topRight = r,
                                        ),
                                    )
                                },
                                esquema.primary.copy(alpha = if (seleccion == null || seleccion == i) 1f else 0.4f),
                            )
                        }
                        FormaGrafico.LINEA -> clipRect(right = size.width * entrada.value) {
                            val conValor = puntos.mapIndexedNotNull { i, p -> p.valor?.let { Offset(x(i), y(it)) } }
                            if (conValor.size > 1) {
                                drawPath(
                                    Path().apply {
                                        moveTo(conValor[0].x, conValor[0].y)
                                        conValor.drop(1).forEach { lineTo(it.x, it.y) }
                                    },
                                    esquema.primary,
                                    style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                                )
                            }
                            puntos.forEachIndexed { i, p ->
                                val v = p.valor ?: return@forEachIndexed
                                val radio = if (i == seleccion) 7.dp else 4.dp
                                drawCircle(esquema.surfaceContainerLow, radio.toPx() + 2.dp.toPx(), Offset(x(i), y(v)))
                                drawCircle(esquema.primary, radio.toPx(), Offset(x(i), y(v)))
                            }
                        }
                    }

                    // La aprobatoria va encima de las barras para que siempre se vea.
                    val yMeta = y(DecimalParser.aDecimal(reglas.aprobatoriaMil))
                    drawLine(
                        esquema.onSurface.copy(alpha = 0.7f), Offset(0f, yMeta), Offset(size.width, yMeta), 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                    )

                    puntos.forEachIndexed { i, p ->
                        val maximo = Constraints(maxWidth = (paso - 6.dp.toPx()).toInt().coerceAtLeast(1))
                        val t = medidor.measure(
                            if (forma == FormaGrafico.BARRAS) abreviar(p.etiqueta) else p.etiqueta,
                            (if (i == seleccion) estiloValor else estiloEje).copy(textAlign = TextAlign.Center),
                            maxLines = if (forma == FormaGrafico.BARRAS) 2 else 1,
                            overflow = TextOverflow.Ellipsis,
                            constraints = maximo,
                        )
                        drawText(t, topLeft = Offset(x(i) - t.size.width / 2f, base + 6.dp.toPx()))

                        // En la línea solo se rotula el punto elegido; en las barras, todas.
                        val v = p.valor
                        if (v != null && (forma == FormaGrafico.BARRAS || i == seleccion)) {
                            val n = medidor.measure(DecimalParser.formatearTruncado(v), estiloValor)
                            val izquierda = (x(i) - n.size.width / 2f).coerceIn(0f, size.width - n.size.width)
                            val separacion = if (forma == FormaGrafico.BARRAS) 3.dp else 11.dp
                            val arribaDelPunto = y(v) - n.size.height - separacion.toPx()
                            // Fondo propio: ni la cuadrícula ni la aprobatoria tachan el número.
                            drawRoundRect(
                                esquema.surfaceContainerLow.copy(alpha = entrada.value),
                                Offset(izquierda - 3.dp.toPx(), arribaDelPunto),
                                Size(n.size.width + 6.dp.toPx(), n.size.height.toFloat()),
                                CornerRadius(4.dp.toPx()),
                            )
                            drawText(n, topLeft = Offset(izquierda, arribaDelPunto), alpha = entrada.value)
                        }
                    }
                }
            }
        }
    }
}

/** Explica la línea punteada, fuera del gráfico para no tapar los datos. */
@Composable
fun LeyendaAprobatoria(modifier: Modifier = Modifier) {
    val esquema = MaterialTheme.colorScheme
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.size(width = 22.dp, height = 2.dp)) {
            drawLine(
                esquema.onSurface.copy(alpha = 0.7f), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
            )
        }
        Text(
            "Nota aprobatoria: ${DecimalParser.formatear(LocalReglas.current.aprobatoriaMil)}",
            style = MaterialTheme.typography.labelMedium.merge(EstiloNumero),
            color = esquema.onSurfaceVariant,
        )
    }
}
