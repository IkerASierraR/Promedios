package com.promedio.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.promedio.app.data.db.AppDatabase
import com.promedio.app.data.repo.RepositorioAcademicoRoom
import com.promedio.app.domain.CursoCompleto
import com.promedio.app.domain.EvalLeida
import com.promedio.app.domain.UnidadImportada
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RepositorioAcademicoTest {
    private lateinit var db: AppDatabase
    private lateinit var repo: RepositorioAcademicoRoom

    @Before
    fun abrir() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AppDatabase::class.java)
            .allowMainThreadQueries().build()
        repo = RepositorioAcademicoRoom(db)
    }

    @After
    fun cerrar() {
        if (::db.isInitialized) db.close()
    }

    private suspend fun cursoNuevo(): Long = repo.crearCurso(repo.crearCiclo("2026-II"), "Redes")
    private suspend fun curso(id: Long): CursoCompleto = repo.curso(id).first()!!

    @Test
    fun textosHostilesSeGuardanLiteralmente() = runTest {
        val textos = listOf("' OR 1=1 --", "\"; DROP TABLE curso; --", "Ñandú 数学 🎓 'comillas' \"dobles\"", "%_\\")
        val ciclo = repo.crearCiclo("' OR 1=1 --")
        textos.forEach { t ->
            val id = repo.crearCurso(ciclo, t)
            repo.guardarUnidad(id, null, t, 100_000)
            val unidad = curso(id).unidades.single().unidad
            repo.guardarEvaluacion(unidad.id, null, t, 100_000, 15_000)
            val leido = curso(id)
            assertEquals(t, leido.curso.nombre)
            assertEquals(t, leido.unidades.single().unidad.nombre)
            assertEquals(t, leido.unidades.single().evaluaciones.single().nombre)
        }
        assertEquals("' OR 1=1 --", repo.cicloActivo().first()!!.nombre)
        assertEquals(textos, repo.cursosDeCiclo(ciclo).first().map { it.curso.nombre })
    }

    @Test
    fun crearUnCicloArchivaElAnterior() = runTest {
        repo.crearCiclo("A")
        repo.crearCiclo("B")
        assertEquals("B", repo.cicloActivo().first()!!.nombre)
        assertEquals(listOf("A"), repo.historial().first().map { it.ciclo.nombre })
    }

    @Test
    fun laPlantillaCopiaEvaluacionesSinNotas() = runTest {
        val id = cursoNuevo()
        repo.guardarUnidad(id, null, "Unidad 1", 50_000)
        repo.guardarEvaluacion(curso(id).unidades[0].unidad.id, null, "Examen", 60_000, 14_000)
        repo.guardarUnidad(id, null, "Unidad 2", 50_000, curso(id).unidades[0].evaluaciones)
        val copia = curso(id).unidades[1].evaluaciones.single()
        assertEquals("Examen", copia.nombre)
        assertNull(copia.notaMil)
    }

    @Test
    fun importarNoDuplicaLaUnidad() = runTest {
        val id = cursoNuevo()
        repo.guardarUnidad(id, null, "Unidad 1", 50_000)
        repo.guardarEvaluacion(curso(id).unidades[0].unidad.id, null, "Vieja", 100_000, 8_000)
        repo.importarUnidades(id, listOf(UnidadImportada("unidad 1", 34_000, listOf(EvalLeida("Nueva", 100_000, 12_000)))))
        val u = curso(id).unidades.single()
        assertEquals(34_000L, u.unidad.porcentajeMil)
        assertEquals(listOf("Nueva"), u.evaluaciones.map { it.nombre })
    }
}
