package com.promedio.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

enum class Tema(val clave: String) {
    CLARO("claro"), OSCURO("oscuro"), SISTEMA("sistema");

    companion object {
        fun desde(clave: String?): Tema = entries.firstOrNull { it.clave == clave } ?: SISTEMA
    }
}

data class Ajustes(
    /** null -> primer arranque (R20). */
    val notaAprobatoriaMil: Long?,
    val tema: Tema,
    /** Usar los colores del fondo de pantalla (Android 12+) en vez de la paleta propia. */
    val colorDinamico: Boolean = false,
)

class SettingsRepository(private val context: Context) {

    private object Claves {
        val NOTA_APROBATORIA = longPreferencesKey("notaAprobatoriaMil")
        val TEMA = stringPreferencesKey("tema")
        val COLOR_DINAMICO = booleanPreferencesKey("colorDinamico")
    }

    val ajustes: Flow<Ajustes> = context.dataStore.data.map { p ->
        Ajustes(
            notaAprobatoriaMil = p[Claves.NOTA_APROBATORIA],
            tema = Tema.desde(p[Claves.TEMA]),
            colorDinamico = p[Claves.COLOR_DINAMICO] ?: false,
        )
    }

    suspend fun guardarNotaAprobatoria(milesimas: Long) {
        context.dataStore.edit { it[Claves.NOTA_APROBATORIA] = milesimas }
    }

    suspend fun guardarTema(tema: Tema) {
        context.dataStore.edit { it[Claves.TEMA] = tema.clave }
    }

    suspend fun guardarColorDinamico(activo: Boolean) {
        context.dataStore.edit { it[Claves.COLOR_DINAMICO] = activo }
    }
}
