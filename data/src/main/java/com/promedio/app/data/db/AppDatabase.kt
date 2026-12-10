package com.promedio.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CicloEntidad::class, CursoEntidad::class, UnidadEntidad::class, EvaluacionEntidad::class],
    version = AppDatabase.VERSION,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cicloDao(): CicloDao
    abstract fun cursoDao(): CursoDao
    abstract fun unidadDao(): UnidadDao
    abstract fun evaluacionDao(): EvaluacionDao

    companion object {
        const val VERSION = 2
        const val NOMBRE = "promedio.db"

        fun crear(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NOMBRE)
                .addMigrations(*MIGRACIONES)
                .build()
    }
}
