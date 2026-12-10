package com.promedio.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.promedio.app.domain.Ajustes
import com.promedio.app.domain.Escala
import com.promedio.app.domain.Reglas
import com.promedio.app.domain.RepositorioAjustes
import com.promedio.app.domain.Tema
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

/** Ajustes en DataStore ("ajustes"). Las claves no se renombran: los datos de versiones anteriores dependen de ellas. */
@Singleton
class AjustesDataStore @Inject constructor(@ApplicationContext private val context: Context) : RepositorioAjustes {

    private object Claves {
        val NOTA_APROBATORIA = longPreferencesKey("notaAprobatoriaMil")
        val TEMA = stringPreferencesKey("tema")
        val ESCALA_MIN = longPreferencesKey("escalaMinMil")
        val ESCALA_MAX = longPreferencesKey("escalaMaxMil")
        val COLOR_DINAMICO = booleanPreferencesKey("colorDinamico")
    }

    override val ajustes: Flow<Ajustes> = context.dataStore.data.map { p ->
        Ajustes(
            notaAprobatoriaMil = p[Claves.NOTA_APROBATORIA],
            tema = Tema.desde(p[Claves.TEMA]),
            colorDinamico = p[Claves.COLOR_DINAMICO] ?: false,
            // Quien viene de una versión anterior no tiene escala guardada: sigue en 0–20.
            escala = Escala.crear(
                p[Claves.ESCALA_MIN] ?: Escala.PREDETERMINADA.minMil,
                p[Claves.ESCALA_MAX] ?: Escala.PREDETERMINADA.maxMil,
            ) ?: Escala.PREDETERMINADA,
        )
    }

    override suspend fun guardarReglas(reglas: Reglas) {
        context.dataStore.edit {
            it[Claves.NOTA_APROBATORIA] = reglas.aprobatoriaMil
            it[Claves.ESCALA_MIN] = reglas.escala.minMil
            it[Claves.ESCALA_MAX] = reglas.escala.maxMil
        }
    }

    override suspend fun guardarTema(tema: Tema) {
        context.dataStore.edit { it[Claves.TEMA] = tema.clave }
    }

    override suspend fun guardarColorDinamico(activo: Boolean) {
        context.dataStore.edit { it[Claves.COLOR_DINAMICO] = activo }
    }
}
