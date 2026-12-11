package com.promedio.app.widget

import android.content.Context
import androidx.annotation.FontRes
import androidx.compose.ui.graphics.Color
import com.promedio.app.domain.Estado

/** Colores del tema de la app que usan los widgets. */
class ColoresWidget(
    val fondo: Color,
    val texto: Color,
    val textoSuave: Color,
    /** Parte vacía del anillo. */
    val pista: Color,
    val contenedor: Color,
    val sobreContenedor: Color,
    val estados: Map<Estado, Color>,
)

/** Lo implementa :app con su propio tema, para que la paleta y la letra vivan en un solo lugar. */
interface EstiloWidget {
    @get:FontRes val fuente: Int
    fun colores(context: Context, oscuro: Boolean, colorDinamico: Boolean): ColoresWidget
}
