package com.promedio.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CicloEntidad::class, CursoEntidad::class, UnidadEntidad::class, EvaluacionEntidad::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cicloDao(): CicloDao
    abstract fun cursoDao(): CursoDao
    abstract fun unidadDao(): UnidadDao
    abstract fun evaluacionDao(): EvaluacionDao

    companion object {
        fun crear(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "promedio.db").build()
    }
}
