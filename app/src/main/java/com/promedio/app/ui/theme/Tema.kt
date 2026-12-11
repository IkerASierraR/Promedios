package com.promedio.app.ui.theme

import android.content.Context
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.core.view.WindowCompat
import com.promedio.app.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.promedio.app.domain.Estado
import com.promedio.app.domain.Tema

/**
 * Identidad "Cuaderno": tinta índigo sobre papel cálido, con un acento ámbar de resaltador.
 * Los números siguen siendo los protagonistas (cifras tabulares, peso alto).
 */
@Immutable
data class ColoresEstado(
    val aprobado: Color,
    val enCurso: Color,
    val desaprobado: Color,
    val advertenciaFondo: Color,
    val advertenciaTexto: Color,
    val pendiente: Color,
    /** Acento "resaltador" para la acción ¿Cuánto necesito?. */
    val resaltador: Color,
    val sobreResaltador: Color,
    /** Fondo del bloque protagonista (encabezado de curso). */
    val tinta: Color,
    val sobreTinta: Color,
)

private val EstadoClaro = ColoresEstado(
    aprobado = Color(0xFF1F8A5B),
    enCurso = Color(0xFFD08A00),
    desaprobado = Color(0xFFC8372D),
    advertenciaFondo = Color(0xFFFFF1D6),
    advertenciaTexto = Color(0xFF6B4500),
    pendiente = Color(0xFF9A98A6),
    resaltador = Color(0xFFFFC94D),
    sobreResaltador = Color(0xFF2A1E00),
    tinta = Color(0xFF26227A),
    sobreTinta = Color(0xFFF4F1FF),
)

private val EstadoOscuro = ColoresEstado(
    aprobado = Color(0xFF6BD6A2),
    enCurso = Color(0xFFFFCB5C),
    desaprobado = Color(0xFFFF8F84),
    advertenciaFondo = Color(0xFF3A2E15),
    advertenciaTexto = Color(0xFFFFD98A),
    pendiente = Color(0xFF7D7B8C),
    resaltador = Color(0xFFFFC94D),
    sobreResaltador = Color(0xFF2A1E00),
    tinta = Color(0xFF2E2A8C),
    sobreTinta = Color(0xFFF4F1FF),
)

val LocalColoresEstado = staticCompositionLocalOf { EstadoClaro }

private val Claro = lightColorScheme(
    primary = Color(0xFF3B36B8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3E0FF),
    onPrimaryContainer = Color(0xFF14105E),
    secondary = Color(0xFF5E5A73),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8E4F3),
    onSecondaryContainer = Color(0xFF1C1A2B),
    tertiary = Color(0xFF8A5A00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDEA6),
    onTertiaryContainer = Color(0xFF2B1A00),
    surfaceVariant = Color(0xFFE7E3EC),
    onSurfaceVariant = Color(0xFF5B5868),
    outline = Color(0xFF8C8898),
    outlineVariant = Color(0xFFE2DED6),
    background = Color(0xFFF6F3EC),
    onBackground = Color(0xFF1B1A22),
    surface = Color(0xFFF6F3EC),
    onSurface = Color(0xFF1B1A22),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFDF9),
    surfaceContainer = Color(0xFFFFFDF9),
    surfaceContainerHigh = Color(0xFFF0ECE4),
    surfaceContainerHighest = Color(0xFFE9E5DC),
)

private val Oscuro = darkColorScheme(
    primary = Color(0xFFC3BFFF),
    onPrimary = Color(0xFF221D86),
    primaryContainer = Color(0xFF34309E),
    onPrimaryContainer = Color(0xFFE3E0FF),
    secondary = Color(0xFFC9C4DC),
    onSecondary = Color(0xFF312E41),
    secondaryContainer = Color(0xFF2E2C3C),
    onSecondaryContainer = Color(0xFFE8E4F3),
    tertiary = Color(0xFFFFC94D),
    onTertiary = Color(0xFF2A1E00),
    tertiaryContainer = Color(0xFF5A3D00),
    onTertiaryContainer = Color(0xFFFFDEA6),
    surfaceVariant = Color(0xFF2E2C38),
    onSurfaceVariant = Color(0xFFB7B3C4),
    outline = Color(0xFF8C8898),
    outlineVariant = Color(0xFF2F2D3A),
    background = Color(0xFF13121A),
    onBackground = Color(0xFFE7E4EE),
    surface = Color(0xFF13121A),
    onSurface = Color(0xFFE7E4EE),
    surfaceContainerLowest = Color(0xFF0E0D14),
    surfaceContainerLow = Color(0xFF1C1B25),
    surfaceContainer = Color(0xFF1C1B25),
    surfaceContainerHigh = Color(0xFF26242F),
    surfaceContainerHighest = Color(0xFF302E3A),
)

/** Nunito (variable, incluida en res/font): redondeada e informal, pero limpia. Licencia OFL. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun nunito(peso: FontWeight) = Font(
    R.font.nunito,
    weight = peso,
    variationSettings = FontVariation.Settings(FontVariation.weight(peso.weight)),
)

val Nunito = FontFamily(
    nunito(FontWeight.Normal),
    nunito(FontWeight.Medium),
    nunito(FontWeight.SemiBold),
    nunito(FontWeight.Bold),
    nunito(FontWeight.ExtraBold),
)

private val Tipografia = Typography().let { base ->
    fun TextStyle.n(peso: FontWeight? = null) = copy(fontFamily = Nunito, fontWeight = peso ?: fontWeight)
    base.copy(
        displayLarge = base.displayLarge.n(FontWeight.Bold),
        displayMedium = base.displayMedium.n(FontWeight.Bold),
        displaySmall = base.displaySmall.n(FontWeight.ExtraBold),
        headlineLarge = base.headlineLarge.n(FontWeight.ExtraBold),
        headlineMedium = base.headlineMedium.n(FontWeight.ExtraBold),
        headlineSmall = base.headlineSmall.n(FontWeight.ExtraBold),
        titleLarge = base.titleLarge.copy(fontSize = 22.sp).n(FontWeight.ExtraBold),
        titleMedium = base.titleMedium.copy(fontSize = 17.sp).n(FontWeight.Bold),
        titleSmall = base.titleSmall.n(FontWeight.Bold),
        bodyLarge = base.bodyLarge.copy(fontSize = 16.sp).n(FontWeight.Medium),
        bodyMedium = base.bodyMedium.copy(fontSize = 14.sp).n(FontWeight.Medium),
        bodySmall = base.bodySmall.n(FontWeight.Medium),
        labelLarge = base.labelLarge.n(FontWeight.Bold),
        labelMedium = base.labelMedium.n(FontWeight.SemiBold),
        labelSmall = base.labelSmall.copy(letterSpacing = 1.2.sp).n(FontWeight.ExtraBold),
    )
}

private val Formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

/** Promedio grande con cifras tabulares. */
val EstiloPromedio = TextStyle(
    fontFamily = Nunito,
    fontSize = 40.sp,
    fontWeight = FontWeight.ExtraBold,
    fontFeatureSettings = "tnum",
    letterSpacing = (-0.5).sp,
)
val EstiloNumero = TextStyle(fontFamily = Nunito, fontFeatureSettings = "tnum")

/** Material You (colores del fondo de pantalla) disponible desde Android 12. */
val soportaColorDinamico: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

internal fun esquemaDeColor(context: Context, oscuro: Boolean, colorDinamico: Boolean): ColorScheme = when {
    // La paleta propia es la predeterminada; el color del fondo de pantalla es opcional (Ajustes).
    colorDinamico && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
        if (oscuro) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    oscuro -> Oscuro
    else -> Claro
}

internal fun coloresDeEstado(oscuro: Boolean, colorDinamico: Boolean, esquema: ColorScheme): ColoresEstado =
    (if (oscuro) EstadoOscuro else EstadoClaro).let {
        if (colorDinamico && soportaColorDinamico) {
            it.copy(tinta = esquema.primaryContainer, sobreTinta = esquema.onPrimaryContainer)
        } else it
    }

/** Color de un estado dentro del tema. Siempre va acompañado de su ícono y su texto. */
internal fun colorDe(estado: Estado, esquema: ColorScheme, c: ColoresEstado): Color = when (estado) {
    Estado.APROBADO -> c.aprobado
    Estado.EN_CAMINO -> esquema.primary
    Estado.EN_RIESGO -> c.enCurso
    Estado.PERDIDO -> c.desaprobado
    Estado.SIN_DATOS -> esquema.onSurfaceVariant
}

@Composable
fun PromedioTheme(tema: Tema, colorDinamico: Boolean = false, content: @Composable () -> Unit) {
    val oscuro = when (tema) {
        Tema.CLARO -> false
        Tema.OSCURO -> true
        Tema.SISTEMA -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    // El tema elegido en Ajustes puede no ser el del sistema: la hora y la batería deben contrastar con el de la app.
    val activity = LocalActivity.current
    SideEffect {
        activity?.window?.let { w ->
            WindowCompat.getInsetsController(w, w.decorView).run {
                isAppearanceLightStatusBars = !oscuro
                isAppearanceLightNavigationBars = !oscuro
            }
        }
    }
    val esquema = esquemaDeColor(context, oscuro, colorDinamico)
    val estado = coloresDeEstado(oscuro, colorDinamico, esquema)
    CompositionLocalProvider(LocalColoresEstado provides estado) {
        MaterialTheme(
            colorScheme = esquema,
            typography = Tipografia,
            shapes = Formas,
            content = content,
        )
    }
}
