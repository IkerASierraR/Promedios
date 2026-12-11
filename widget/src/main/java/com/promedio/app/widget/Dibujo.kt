package com.promedio.app.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.text.TextPaint
import android.text.TextUtils
import android.util.TypedValue
import androidx.core.graphics.createBitmap
import kotlin.math.ceil

/*
 * Un widget no puede usar fuentes propias, así que los textos se dibujan como imagen para conservar
 * Nunito. Se dibujan en blanco y se tiñen al mostrarlos: así siguen el tema claro u oscuro.
 */

internal fun Context.px(dp: Float): Float = dp * resources.displayMetrics.density

/** [tamano] en sp; [peso] 400–900. Si no cabe en [anchoMaximo] (dp), termina en "…". */
internal fun dibujarTexto(
    context: Context, fuente: Int, texto: String, tamano: Float, peso: Int, anchoMaximo: Float,
): Bitmap {
    val pincel = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = context.resources.getFont(fuente)
        fontVariationSettings = "'wght' $peso"
        fontFeatureSettings = "tnum"
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, tamano, context.resources.displayMetrics)
        color = Color.WHITE
    }
    val visible = TextUtils.ellipsize(texto, pincel, context.px(anchoMaximo), TextUtils.TruncateAt.END).toString()
    val medidas = pincel.fontMetrics
    val ancho = ceil(pincel.measureText(visible)).toInt().coerceAtLeast(1)
    val alto = ceil(medidas.descent - medidas.ascent).toInt().coerceAtLeast(1)
    return createBitmap(ancho, alto).also { Canvas(it).drawText(visible, 0f, -medidas.ascent, pincel) }
}

/** Arco de [fraccion] 0..1 desde arriba, como el anillo de la lista de cursos. Medidas en dp. */
internal fun dibujarAnillo(context: Context, fraccion: Float, tamano: Float, grosor: Float): Bitmap {
    val lado = context.px(tamano).toInt().coerceAtLeast(1)
    val g = context.px(grosor)
    val pincel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = g
        strokeCap = Paint.Cap.ROUND
        color = Color.WHITE
    }
    return createBitmap(lado, lado).also {
        if (fraccion > 0f) {
            Canvas(it).drawArc(g / 2, g / 2, lado - g / 2, lado - g / 2, -90f, 360f * fraccion, false, pincel)
        }
    }
}
