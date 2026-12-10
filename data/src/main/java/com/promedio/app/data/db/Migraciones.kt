package com.promedio.app.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** v2.0: papelera de unidades y evaluaciones. */
val MIGRACION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE unidad ADD COLUMN eliminadoEn INTEGER")
        db.execSQL("ALTER TABLE evaluacion ADD COLUMN eliminadoEn INTEGER")
    }
}

/** Todas, en orden. Cada cambio de esquema agrega la suya aquí; nunca se borra la base para actualizar. */
val MIGRACIONES: Array<Migration> = arrayOf(MIGRACION_1_2)
