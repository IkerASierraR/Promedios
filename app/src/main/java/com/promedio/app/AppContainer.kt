package com.promedio.app

import android.content.Context
import com.promedio.app.data.db.AppDatabase
import com.promedio.app.data.foto.LectorFoto
import com.promedio.app.data.prefs.SettingsRepository
import com.promedio.app.data.repo.AcademicRepository

/** Inyección manual de dependencias. */
class AppContainer(context: Context) {
    private val db: AppDatabase = AppDatabase.crear(context)
    val academic = AcademicRepository(db)
    val settings = SettingsRepository(context.applicationContext)
    val lectorFoto = LectorFoto(context.applicationContext)
}
