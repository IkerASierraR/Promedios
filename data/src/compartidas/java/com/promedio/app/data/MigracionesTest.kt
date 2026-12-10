package com.promedio.app.data

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.promedio.app.data.db.AppDatabase
import com.promedio.app.data.db.MIGRACIONES
import com.promedio.app.data.repo.RepositorioAcademicoRoom
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Desde cada esquema publicado hasta el actual, con datos dentro. */
@RunWith(AndroidJUnit4::class)
class MigracionesTest {
    private val nombre = "migracion-prueba.db"

    @get:Rule
    val ayudante = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun cadaVersionAnteriorLlegaALaActualConSusDatos() = runTest {
        for (desde in 1 until AppDatabase.VERSION) {
            ApplicationProvider.getApplicationContext<Context>().deleteDatabase(nombre)
            ayudante.createDatabase(nombre, desde).use { db ->
                db.execSQL("INSERT INTO ciclo (id, nombre, activo, creadoEn) VALUES (1, '2026-II', 1, 1700000000000)")
                db.execSQL("INSERT INTO curso (id, cicloId, nombre, orden) VALUES (2, 1, 'Redes ''I''', 0)")
                db.execSQL("INSERT INTO unidad (id, cursoId, nombre, porcentajeMil, orden) VALUES (3, 2, 'Unidad 1', 34000, 0)")
                db.execSQL(
                    "INSERT INTO evaluacion (id, unidadId, nombre, porcentajeMil, notaMil, orden) VALUES " +
                        "(4, 3, 'Examen', 60000, 13500, 0), (5, 3, 'Práctica', 40000, NULL, 1)",
                )
            }
            // Valida el esquema resultante contra el JSON exportado.
            ayudante.runMigrationsAndValidate(nombre, AppDatabase.VERSION, true, *MIGRACIONES).close()

            val db = Room.databaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java, nombre)
                .addMigrations(*MIGRACIONES).allowMainThreadQueries().build()
            val repo = RepositorioAcademicoRoom(db)
            val curso = repo.curso(2).first()!!
            assertEquals("2026-II", repo.cicloActivo().first()!!.nombre)
            assertEquals("Redes 'I'", curso.curso.nombre)
            assertEquals(34_000L, curso.unidades.single().unidad.porcentajeMil)
            assertEquals(listOf(13_500L, null), curso.unidades.single().evaluaciones.map { it.notaMil })
            assertNull(curso.unidades.single().unidad.eliminadoEn)
            assertEquals(0, curso.papelera.cantidad)
            db.close()
        }
    }
}
