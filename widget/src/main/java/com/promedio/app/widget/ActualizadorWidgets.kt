package com.promedio.app.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.promedio.app.domain.RepositorioAjustes
import com.promedio.app.domain.casos.ObservarCiclo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/** Refresca los widgets cada vez que cambian las notas, el ciclo activo o los ajustes. */
@Singleton
class ActualizadorWidgets @Inject constructor(
    @ApplicationContext private val context: Context,
    private val observarCiclo: ObservarCiclo,
    private val ajustes: RepositorioAjustes,
) {
    fun iniciar(alcance: CoroutineScope) {
        alcance.launch {
            combine(observarCiclo(null), ajustes.ajustes) { ciclo, a -> ciclo to a }
                .distinctUntilChanged()
                .collectLatest {
                    CicloWidget().updateAll(context)
                    CursosWidget().updateAll(context)
                }
        }
    }
}
