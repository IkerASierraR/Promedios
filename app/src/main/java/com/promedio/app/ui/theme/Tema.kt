package com.promedio.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.promedio.app.data.prefs.Tema

/** Colores de estado (design.md §1). */
@Immutable
data class ColoresEstado(
    val aprobado: Color,
    val enCurso: Color,
    val desaprobado: Color,
    val advertenciaFondo: Color,
    val advertenciaTexto: Color,
    val pendiente: Color,
)

private val EstadoClaro = ColoresEstado(
    aprobado = Color(0xFF2E7D32),
    enCurso = Color(0xFFF9A825),
    desaprobado = Color(0xFFC62828),
    advertenciaFondo = Color(0xFFFFF8E1),
    advertenciaTexto = Color(0xFF6D4C00),
    pendiente = Color(0xFF8A8D99),
)

private val EstadoOscuro = ColoresEstado(
    aprobado = Color(0xFF81C784),
    enCurso = Color(0xFFFFD54F),
    desaprobado = Color(0xFFEF9A9A),
    advertenciaFondo = Color(0xFF3A3220),
    advertenciaTexto = Color(0xFFFFE082),
    pendiente = Color(0xFF8A8D99),
)

val LocalColoresEstado = staticCompositionLocalOf { EstadoClaro }

private val Claro = lightColorScheme(
    primary = Color(0xFF3F51B5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF001257),
    secondary = Color(0xFF5A5D72),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFE1F9),
    onSecondaryContainer = Color(0xFF171B2C),
    tertiary = Color(0xFF76546E),
    tertiaryContainer = Color(0xFFFFD7F2),
    surfaceVariant = Color(0xFFE2E1EC),
    onSurfaceVariant = Color(0xFF45464F),
    outline = Color(0xFF767680),
    outlineVariant = Color(0xFFC6C5D0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFE6E7EF),
    background = Color(0xFFF7F8FC),
    onBackground = Color(0xFF1A1B21),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1B21),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF0F1F8),
)

private val Oscuro = darkColorScheme(
    primary = Color(0xFFB9C3FF),
    onPrimary = Color(0xFF08218A),
    primaryContainer = Color(0xFF2B3A97),
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = Color(0xFFC3C5DD),
    onSecondary = Color(0xFF2C2F42),
    secondaryContainer = Color(0xFF424659),
    onSecondaryContainer = Color(0xFFDFE1F9),
    tertiary = Color(0xFFE5BAD8),
    tertiaryContainer = Color(0xFF5D3C55),
    surfaceVariant = Color(0xFF45464F),
    onSurfaceVariant = Color(0xFFC6C5D0),
    outline = Color(0xFF90909A),
    outlineVariant = Color(0xFF45464F),
    surfaceContainerLowest = Color(0xFF0D0E13),
    surfaceContainerHighest = Color(0xFF33343C),
    background = Color(0xFF121318),
    onBackground = Color(0xFFE3E2E9),
    surface = Color(0xFF1E1F26),
    onSurface = Color(0xFFE3E2E9),
    surfaceContainer = Color(0xFF1E1F26),
    surfaceContainerLow = Color(0xFF1E1F26),
    surfaceContainerHigh = Color(0xFF292A32),
)

private val Tipografia = Typography().let { base ->
    base.copy(
        titleLarge = base.titleLarge.copy(fontSize = 22.sp),
        titleMedium = base.titleMedium.copy(fontSize = 20.sp),
        bodyLarge = base.bodyLarge.copy(fontSize = 16.sp),
        bodyMedium = base.bodyMedium.copy(fontSize = 14.sp),
    )
}

/** Promedio grande con cifras tabulares (design.md). */
val EstiloPromedio = TextStyle(fontSize = 44.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum")
val EstiloNumero = TextStyle(fontFeatureSettings = "tnum")

/** Material You (colores del fondo de pantalla) disponible desde Android 12. */
val soportaColorDinamico: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@Composable
fun PromedioTheme(tema: Tema, content: @Composable () -> Unit) {
    val oscuro = when (tema) {
        Tema.CLARO -> false
        Tema.OSCURO -> true
        Tema.SISTEMA -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val esquema = when {
        // Material You siempre activo (Android 12+); en versiones anteriores, paleta índigo.
        soportaColorDinamico ->
            if (oscuro) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        oscuro -> Oscuro
        else -> Claro
    }
    CompositionLocalProvider(LocalColoresEstado provides if (oscuro) EstadoOscuro else EstadoClaro) {
        MaterialTheme(
            colorScheme = esquema,
            typography = Tipografia,
            content = content,
        )
    }
}
