package com.promedio.app.data

import android.content.Context
import com.promedio.app.data.db.AppDatabase
import com.promedio.app.data.foto.LectorFoto
import com.promedio.app.data.prefs.AjustesDataStore
import com.promedio.app.data.repo.RepositorioAcademicoRoom
import com.promedio.app.domain.LectorDeFotos
import com.promedio.app.domain.RepositorioAcademico
import com.promedio.app.domain.RepositorioAjustes
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloDatos {
    @Binds abstract fun academico(r: RepositorioAcademicoRoom): RepositorioAcademico
    @Binds abstract fun ajustes(r: AjustesDataStore): RepositorioAjustes
    @Binds abstract fun lector(l: LectorFoto): LectorDeFotos

    companion object {
        @Provides
        @Singleton
        fun baseDeDatos(@ApplicationContext context: Context): AppDatabase = AppDatabase.crear(context)
    }
}
