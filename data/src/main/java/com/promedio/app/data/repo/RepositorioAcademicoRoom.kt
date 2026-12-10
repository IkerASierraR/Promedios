package com.promedio.app.data.repo

import androidx.room.withTransaction
import com.promedio.app.data.db.AppDatabase
import com.promedio.app.data.db.CursoEntidad
import com.promedio.app.data.db.EvaluacionEntidad
import com.promedio.app.data.db.UnidadEntidad
import com.promedio.app.data.db.aDominio
import com.promedio.app.data.db.aEntidad
import com.promedio.app.domain.Ciclo
import com.promedio.app.domain.CicloConConteo
import com.promedio.app.domain.Curso
import com.promedio.app.domain.CursoCompleto
import com.promedio.app.domain.Escala
import com.promedio.app.domain.Evaluacion
import com.promedio.app.domain.RepositorioAcademico
import com.promedio.app.domain.Unidad
import com.promedio.app.domain.UnidadImportada
import com.promedio.app.domain.mismoNombre
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RepositorioAcademicoRoom @Inject constructor(private val db: AppDatabase) : RepositorioAcademico {
    private val ciclos = db.cicloDao()
    private val cursos = db.cursoDao()
    private val unidades = db.unidadDao()
    private val evaluaciones = db.evaluacionDao()

    // --- Ciclos ---
    override fun cicloActivo(): Flow<Ciclo?> = ciclos.observarActivo().map { it?.aDominio() }
    override fun ciclo(id: Long): Flow<Ciclo?> = ciclos.observar(id).map { it?.aDominio() }
    override fun historial(): Flow<List<CicloConConteo>> = ciclos.observarHistorial().map { l -> l.map { it.aDominio() } }

    override suspend fun crearCiclo(nombre: String): Long = ciclos.crearActivo(nombre.trim(), System.currentTimeMillis())
    override suspend fun renombrarCiclo(ciclo: Ciclo, nombre: String) =
        ciclos.actualizar(ciclo.copy(nombre = nombre.trim()).aEntidad())
    override suspend fun cerrarCiclo(id: Long) = ciclos.marcarInactivo(id)
    override suspend fun activarCiclo(id: Long) = ciclos.activar(id)
    override suspend fun eliminarCiclo(ciclo: Ciclo) = ciclos.eliminar(ciclo.aEntidad())

    // --- Cursos ---
    override fun cursosDeCiclo(cicloId: Long): Flow<List<CursoCompleto>> =
        cursos.observarCompletosDeCiclo(cicloId).map { l -> l.map { it.aDominio() } }
    override fun curso(id: Long): Flow<CursoCompleto?> = cursos.observarCompleto(id).map { it?.aDominio() }

    override suspend fun crearCurso(cicloId: Long, nombre: String): Long =
        cursos.insertar(CursoEntidad(cicloId = cicloId, nombre = nombre.trim(), orden = cursos.siguienteOrden(cicloId)))

    override suspend fun actualizarCurso(curso: Curso) =
        cursos.actualizar(curso.copy(nombre = curso.nombre.trim()).aEntidad())
    override suspend fun eliminarCurso(curso: Curso) = cursos.eliminar(curso.aEntidad())

    // --- Unidades ---
    override suspend fun guardarUnidad(
        cursoId: Long,
        existente: Unidad?,
        nombre: String,
        porcentajeMil: Long,
        plantilla: List<Evaluacion>,
    ) {
        if (existente == null) {
            db.withTransaction {
                val unidadId = insertarUnidad(cursoId, nombre, porcentajeMil)
                plantilla.sortedWith(compareBy({ it.orden }, { it.id })).forEachIndexed { i, e ->
                    evaluaciones.insertar(
                        EvaluacionEntidad(unidadId = unidadId, nombre = e.nombre, porcentajeMil = e.porcentajeMil,
                            notaMil = null, orden = i)
                    )
                }
            }
        } else {
            unidades.actualizar(existente.copy(nombre = nombre.trim(), porcentajeMil = porcentajeMil).aEntidad())
        }
    }

    private suspend fun insertarUnidad(cursoId: Long, nombre: String, porcentajeMil: Long): Long = unidades.insertar(
        UnidadEntidad(cursoId = cursoId, nombre = nombre.trim(), porcentajeMil = porcentajeMil,
            orden = unidades.siguienteOrden(cursoId))
    )

    override suspend fun importarUnidades(cursoId: Long, nuevas: List<UnidadImportada>) = db.withTransaction {
        val existentes = cursos.completo(cursoId)?.aDominio()?.unidades.orEmpty()
        nuevas.forEach { n ->
            val previa = existentes.find { it.unidad.nombre.mismoNombre(n.nombre) }
            val unidadId = if (previa != null) {
                unidades.actualizar(previa.unidad.copy(porcentajeMil = n.porcentajeMil).aEntidad())
                evaluaciones.marcarEliminadas(previa.evaluaciones.map { it.id }, System.currentTimeMillis())
                previa.unidad.id
            } else {
                insertarUnidad(cursoId, n.nombre, n.porcentajeMil)
            }
            n.evaluaciones.forEachIndexed { i, e ->
                evaluaciones.insertar(
                    EvaluacionEntidad(unidadId = unidadId, nombre = e.nombre.trim(), porcentajeMil = e.porcentajeMil,
                        notaMil = e.notaMil, orden = i)
                )
            }
        }
    }

    // --- Papelera ---
    override suspend fun enviarAPapelera(unidad: Unidad) =
        unidades.marcarEliminadas(listOf(unidad.id), System.currentTimeMillis())

    override suspend fun enviarAPapelera(evaluacion: Evaluacion) =
        evaluaciones.marcarEliminadas(listOf(evaluacion.id), System.currentTimeMillis())

    override suspend fun restaurar(unidadIds: List<Long>, evaluacionIds: List<Long>) = db.withTransaction {
        unidades.marcarEliminadas(unidadIds, null)
        evaluaciones.marcarEliminadas(evaluacionIds, null)
    }

    override suspend fun eliminarDefinitivamente(unidad: Unidad) = unidades.eliminar(unidad.aEntidad())
    override suspend fun eliminarDefinitivamente(evaluacion: Evaluacion) = evaluaciones.eliminar(evaluacion.aEntidad())

    override suspend fun vaciarPapelera(cursoId: Long) = db.withTransaction {
        evaluaciones.vaciarPapelera(cursoId)
        unidades.vaciarPapelera(cursoId)
    }

    // --- Evaluaciones ---
    override suspend fun guardarEvaluacion(
        unidadId: Long,
        existente: Evaluacion?,
        nombre: String,
        porcentajeMil: Long,
        notaMil: Long?,
    ) {
        if (existente == null) {
            evaluaciones.insertar(
                EvaluacionEntidad(unidadId = unidadId, nombre = nombre.trim(), porcentajeMil = porcentajeMil,
                    notaMil = notaMil, orden = evaluaciones.siguienteOrden(unidadId))
            )
        } else {
            evaluaciones.actualizar(
                existente.copy(nombre = nombre.trim(), porcentajeMil = porcentajeMil, notaMil = notaMil).aEntidad()
            )
        }
    }

    override suspend fun contarNotasFuera(escala: Escala): Int = evaluaciones.contarFuera(escala.minMil, escala.maxMil)
}
