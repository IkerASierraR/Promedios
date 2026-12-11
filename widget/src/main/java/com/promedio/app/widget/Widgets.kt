package com.promedio.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.unit.ColorProvider
import com.promedio.app.domain.Ajustes
import com.promedio.app.domain.DecimalParser
import com.promedio.app.domain.Estado
import com.promedio.app.domain.RepositorioAjustes
import com.promedio.app.domain.Tema
import com.promedio.app.domain.casos.CicloDetalle
import com.promedio.app.domain.casos.CursoResumen
import com.promedio.app.domain.casos.CursosQueMasNecesitan
import com.promedio.app.domain.casos.ObservarCiclo
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface PuertaWidget {
    fun observarCiclo(): ObservarCiclo
    fun cursosQueMasNecesitan(): CursosQueMasNecesitan
    fun ajustes(): RepositorioAjustes
    fun estilo(): EstiloWidget
}

class CicloWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CicloWidget()
}

class CursosWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CursosWidget()
}

/** 2x1: ciclo activo, promedio y estado. */
class CicloWidget : WidgetDePromedio() {
    @Composable
    override fun Contenido(lienzo: Lienzo, ciclo: CicloDetalle) {
        val ancho = LocalSize.current.width.value
        val alto = LocalSize.current.height.value
        val anillo = (alto - 20f).coerceIn(36f, 60f)
        Row(
            GlanceModifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Encabezado(lienzo, ciclo, anillo, ancho - 24f)
        }
    }
}

/** 2x2: lo mismo y los tres cursos que más nota necesitan. */
class CursosWidget : WidgetDePromedio() {
    @Composable
    override fun Contenido(lienzo: Lienzo, ciclo: CicloDetalle) {
        val ancho = LocalSize.current.width.value - 28f
        val alto = LocalSize.current.height.value - 24f
        // En pantallas con celdas bajas entran menos cursos.
        val caben = ((alto - ANILLO - 4f) / ALTO_FILA).toInt().coerceIn(1, 3)
        Column(GlanceModifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Encabezado(lienzo, ciclo, ANILLO, ancho)
            }
            Spacer(GlanceModifier.height(4.dp))
            val cursos = lienzo.puerta.cursosQueMasNecesitan()(ciclo.cursos).take(caben)
            if (cursos.isEmpty()) {
                Box(GlanceModifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                    lienzo.Texto("Nada más que calcular", 13f, 600, lienzo.claro.textoSuave, lienzo.oscuro.textoSuave, ancho)
                }
            }
            cursos.forEach { Fila(lienzo, it, ancho) }
        }
    }

    @Composable
    private fun Fila(lienzo: Lienzo, curso: CursoResumen, ancho: Float) {
        val falta = DecimalParser.formatearTruncado(curso.necesaria!!)
        Row(GlanceModifier.fillMaxWidth().height(ALTO_FILA.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(GlanceModifier.defaultWeight()) {
                lienzo.Texto(curso.curso.nombre, 13f, 700, lienzo.claro.texto, lienzo.oscuro.texto, ancho - 52f)
                EstadoPequeno(lienzo, curso.estado, ancho - 52f)
            }
            Column(horizontalAlignment = Alignment.End) {
                lienzo.Texto("Falta", 10f, 600, lienzo.claro.textoSuave, lienzo.oscuro.textoSuave, 48f)
                lienzo.Texto(falta, 14f, 800, lienzo.claro.texto, lienzo.oscuro.texto, 52f)
            }
        }
    }

    private companion object {
        const val ANILLO = 48f
        const val ALTO_FILA = 36f
    }
}

abstract class WidgetDePromedio : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    @Composable
    internal abstract fun Contenido(lienzo: Lienzo, ciclo: CicloDetalle)

    final override suspend fun provideGlance(context: Context, id: GlanceId) {
        val puerta = EntryPointAccessors.fromApplication(context.applicationContext, PuertaWidget::class.java)
        val datos = combine(puerta.observarCiclo()(null), puerta.ajustes().ajustes) { c, a -> c to a }
        val inicial = datos.first()
        provideContent {
            val (ciclo, ajustes) = datos.collectAsState(inicial).value
            val lienzo = remember(ajustes) { Lienzo(context, puerta, ajustes) }
            Marco(lienzo, ciclo)
        }
    }

    @Composable
    private fun Marco(lienzo: Lienzo, ciclo: CicloDetalle?) {
        val context = LocalContext.current
        val abrir = context.packageManager.getLaunchIntentForPackage(context.packageName)
        var modificador = GlanceModifier
            .fillMaxSize()
            .background(
                ImageProvider(R.drawable.fondo_widget), ContentScale.FillBounds,
                ColorFilter.tint(lienzo.color { it.fondo }),
            )
            .semantics { contentDescription = descripcion(lienzo, ciclo) }
        if (abrir != null) modificador = modificador.clickable(actionStartActivity(abrir))
        Box(modificador, contentAlignment = Alignment.Center) {
            if (ciclo == null) SinCiclo(lienzo) else Contenido(lienzo, ciclo)
        }
    }

    private fun descripcion(lienzo: Lienzo, ciclo: CicloDetalle?): String {
        if (ciclo == null) return "Promedio. Sin ciclo activo, toca para crear uno"
        val cabecera = "Ciclo ${ciclo.ciclo.nombre}, promedio ${textoPromedio(ciclo)}, ${ciclo.estado.texto}"
        if (this !is CursosWidget) return cabecera
        return cabecera + lienzo.puerta.cursosQueMasNecesitan()(ciclo.cursos).joinToString("") {
            ". ${it.curso.nombre}, ${it.estado.texto}, falta ${DecimalParser.formatearTruncado(it.necesaria!!)}"
        }
    }
}

/** Colores, letra y datos que comparten los dos widgets. */
internal class Lienzo(val context: Context, val puerta: PuertaWidget, ajustes: Ajustes) {
    private val estilo = puerta.estilo()
    val escala = ajustes.escala

    // Con el tema fijo en Ajustes, las dos variantes son la misma.
    val claro = estilo.colores(context, ajustes.tema == Tema.OSCURO, ajustes.colorDinamico)
    val oscuro = estilo.colores(context, ajustes.tema != Tema.CLARO, ajustes.colorDinamico)

    fun color(elegir: (ColoresWidget) -> Color): ColorProvider = ColorProvider(day = elegir(claro), night = elegir(oscuro))

    @Composable
    fun Texto(texto: String, tamano: Float, peso: Int, dia: Color, noche: Color, anchoMaximo: Float) {
        val imagen = remember(texto, tamano, peso, anchoMaximo) {
            dibujarTexto(context, estilo.fuente, texto, tamano, peso, anchoMaximo.coerceAtLeast(8f))
        }
        Image(ImageProvider(imagen), null, colorFilter = ColorFilter.tint(ColorProvider(day = dia, night = noche)))
    }
}

private fun textoPromedio(ciclo: CicloDetalle) = ciclo.promedio?.let { DecimalParser.formatearTruncado(it) } ?: "—"

private fun iconoDe(estado: Estado) = when (estado) {
    Estado.APROBADO -> R.drawable.ic_aprobado
    Estado.EN_CAMINO -> R.drawable.ic_en_camino
    Estado.EN_RIESGO -> R.drawable.ic_en_riesgo
    Estado.PERDIDO -> R.drawable.ic_perdido
    Estado.SIN_DATOS -> R.drawable.ic_sin_datos
}

/** Anillo con el promedio, nombre del ciclo y estado. */
@Composable
private fun Encabezado(lienzo: Lienzo, ciclo: CicloDetalle, anillo: Float, ancho: Float) {
    val fraccion = ciclo.promedio?.let { lienzo.escala.fraccion(it) } ?: 0f
    val pista = remember(anillo) { dibujarAnillo(lienzo.context, 1f, anillo, 5f) }
    val arco = remember(anillo, fraccion) { dibujarAnillo(lienzo.context, fraccion, anillo, 5f) }
    Box(GlanceModifier.size(anillo.dp), contentAlignment = Alignment.Center) {
        Image(ImageProvider(pista), null, colorFilter = ColorFilter.tint(lienzo.color { it.pista }))
        Image(ImageProvider(arco), null, colorFilter = ColorFilter.tint(lienzo.color { it.estados.getValue(ciclo.estado) }))
        lienzo.Texto(textoPromedio(ciclo), anillo * 0.25f, 800, lienzo.claro.texto, lienzo.oscuro.texto, anillo - 10f)
    }
    Spacer(GlanceModifier.width(10.dp))
    val libre = ancho - anillo - 10f
    Column {
        lienzo.Texto(ciclo.ciclo.nombre, 15f, 800, lienzo.claro.texto, lienzo.oscuro.texto, libre)
        EstadoPequeno(lienzo, ciclo.estado, libre)
    }
}

@Composable
private fun EstadoPequeno(lienzo: Lienzo, estado: Estado, ancho: Float) {
    val dia = lienzo.claro.estados.getValue(estado)
    val noche = lienzo.oscuro.estados.getValue(estado)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            ImageProvider(iconoDe(estado)), null, GlanceModifier.size(13.dp),
            colorFilter = ColorFilter.tint(ColorProvider(day = dia, night = noche)),
        )
        Spacer(GlanceModifier.width(4.dp))
        lienzo.Texto(estado.texto, 12f, 700, dia, noche, ancho - 17f)
    }
}

@Composable
private fun SinCiclo(lienzo: Lienzo) {
    val ancho = LocalSize.current.width.value - 24f
    Row(GlanceModifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            GlanceModifier.size(40.dp).background(
                ImageProvider(R.drawable.fondo_icono), ContentScale.FillBounds, ColorFilter.tint(lienzo.color { it.contenedor }),
            ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                ImageProvider(R.drawable.ic_ciclo), null, GlanceModifier.size(20.dp),
                colorFilter = ColorFilter.tint(lienzo.color { it.sobreContenedor }),
            )
        }
        Spacer(GlanceModifier.width(10.dp))
        Column {
            lienzo.Texto("Sin ciclo activo", 14f, 800, lienzo.claro.texto, lienzo.oscuro.texto, ancho - 50f)
            lienzo.Texto("Toca para crear uno", 12f, 600, lienzo.claro.textoSuave, lienzo.oscuro.textoSuave, ancho - 50f)
        }
    }
}
