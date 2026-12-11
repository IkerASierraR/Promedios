package com.promedio.app.ui.theme

import android.content.Context
import com.promedio.app.R
import com.promedio.app.domain.Estado
import com.promedio.app.widget.ColoresWidget
import com.promedio.app.widget.EstiloWidget
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

/** Los widgets toman la letra y los colores de este mismo tema. */
class EstiloWidgetApp @Inject constructor() : EstiloWidget {
    override val fuente: Int = R.font.nunito

    override fun colores(context: Context, oscuro: Boolean, colorDinamico: Boolean): ColoresWidget {
        val esquema = esquemaDeColor(context, oscuro, colorDinamico)
        val estados = coloresDeEstado(oscuro, colorDinamico, esquema)
        return ColoresWidget(
            fondo = esquema.surfaceContainerLow,
            texto = esquema.onSurface,
            textoSuave = esquema.onSurfaceVariant,
            pista = esquema.surfaceContainerHighest,
            contenedor = esquema.primaryContainer,
            sobreContenedor = esquema.onPrimaryContainer,
            estados = Estado.entries.associateWith { colorDe(it, esquema, estados) },
        )
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloEstilo {
    @Binds abstract fun estilo(e: EstiloWidgetApp): EstiloWidget
}
