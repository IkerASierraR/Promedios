package com.promedio.app.data.repo

import androidx.room.withTransaction
import com.promedio.app.data.db.AppDatabase
import com.promedio.app.data.db.Ciclo
import com.promedio.app.data.db.CicloConConteo
import com.promedio.app.data.db.Curso
import com.promedio.app.data.db.CursoCompleto
import com.promedio.app.data.db.Evaluacion
import com.promedio.app.data.db.Unidad
import com.promedio.app.data.db.UnidadConEvaluaciones
import com.promedio.app.domain.CursoCalc
import com.promedio.app.domain.EvalCalc
import com.promedio.app.domain.EvalLeida
import com.promedio.app.domain.UnidadCalc
import kotlinx.coroutines.flow.Flow

/** Unidad ya revisada por el usuario, lista para guardar. */
data class UnidadImportada(val nombre: String, val porcentajeMil: Long, val evaluaciones: List<EvalLeida>)

fun String.mismoNombre(otro: String): Boolean = trim().equals(otro.trim(), ignoreCase = true)

class AcademicRepository(private val db: AppDatabase) {
    private val ciclos = db.cicloDao()
    private val cursos = db.cursoDao()
    private val unidades = db.unidadDao()
    private val evaluaciones = db.evaluacionDao()

    // --- Ciclos ---
    fun cicloActivo(): Flow<Ciclo?> = ciclos.observarActivo()
    fun ciclo(id: Long): Flow<Ciclo?> = ciclos.observar(id)
    fun historial(): Flow<List<CicloConConteo>> = ciclos.observarHistorial()

    suspend fun crearCiclo(nombre: String): Long = ciclos.crearActivo(nombre.trim(), System.currentTimeMillis())
    suspend fun renombrarCiclo(ciclo: Ciclo, nombre: String) = ciclos.actualizar(ciclo.copy(nombre = nombre.trim()))
    suspend fun cerrarCiclo(id: Long) = ciclos.marcarInactivo(id)
    suspend fun activarCiclo(id: Long) = ciclos.activar(id)
    suspend fun eliminarCiclo(ciclo: Ciclo) = ciclos.eliminar(ciclo)

    // --- Cursos ---
    fun cursosDeCiclo(cicloId: Long): Flow<List<CursoCompleto>> = cursos.observarCompletosDeCiclo(cicloId)
    fun curso(id: Long): Flow<CursoCompleto?> = cursos.observarCompleto(id)

    suspend fun crearCurso(cicloId: Long, nombre: String): Long =
        cursos.insertar(Curso(cicloId = cicloId, nombre = nombre.trim(), orden = cursos.siguienteOrden(cicloId)))

    suspend fun actualizarCurso(curso: Curso) = cursos.actualizar(curso.copy(nombre = curso.nombre.trim()))
    suspend fun eliminarCurso(curso: Curso) = cursos.eliminar(curso)

    // --- Unidades ---
    /**
     * Crea o actualiza una unidad. Al crear, [plantilla] (opcional) son evaluaciones de otra unidad
     * cuyo nombre y % interno se copian a la nueva, sin notas (quedan pendientes).
     */
    suspend fun guardarUnidad(
        cursoId: Long,
        existente: Unidad?,
        nombre: String,
        porcentajeMil: Long,
        plantilla: List<Evaluacion> = emptyList(),
    ) {
        if (existente == null) {
            db.withTransaction {
                val unidadId = unidades.insertar(
                    Unidad(cursoId = cursoId, nombre = nombre.trim(), porcentajeMil = porcentajeMil,
                        orden = unidades.siguienteOrden(cursoId))
                )
                plantilla.sortedWith(compareBy({ it.orden }, { it.id })).forEachIndexed { i, e ->
                    evaluaciones.insertar(
                        Evaluacion(unidadId = unidadId, nombre = e.nombre, porcentajeMil = e.porcentajeMil,
                            notaMil = null, orden = i)
                    )
                }
            }
        } else {
            unidades.actualizar(existente.copy(nombre = nombre.trim(), porcentajeMil = porcentajeMil))
        }
    }

    /**
     * Guarda las unidades leídas de una foto. Si el curso ya tiene una unidad con el mismo nombre,
     * se actualiza su peso y se reemplazan sus evaluaciones, para no duplicarla.
     */
    suspend fun importarUnidades(cursoId: Long, existentes: List<UnidadConEvaluaciones>, nuevas: List<UnidadImportada>) =
        db.withTransaction {
            nuevas.forEach { n ->
                val previa = existentes.find { it.unidad.nombre.mismoNombre(n.nombre) }
                val unidadId = if (previa != null) {
                    unidades.actualizar(previa.unidad.copy(porcentajeMil = n.porcentajeMil))
                    previa.evaluaciones.forEach { evaluaciones.eliminar(it) }
                    previa.unidad.id
                } else {
                    unidades.insertar(
                        Unidad(cursoId = cursoId, nombre = n.nombre.trim(), porcentajeMil = n.porcentajeMil,
                            orden = unidades.siguienteOrden(cursoId))
                    )
                }
                n.evaluaciones.forEachIndexed { i, e ->
                    evaluaciones.insertar(
                        Evaluacion(unidadId = unidadId, nombre = e.nombre.trim(), porcentajeMil = e.porcentajeMil,
                            notaMil = e.notaMil, orden = i)
                    )
                }
            }
        }

    suspend fun eliminarUnidad(unidad: Unidad) = unidades.eliminar(unidad)

    // --- Evaluaciones ---
    suspend fun guardarEvaluacion(
        unidadId: Long,
        existente: Evaluacion?,
        nombre: String,
        porcentajeMil: Long,
        notaMil: Long?,
    ) {
        if (existente == null) {
            evaluaciones.insertar(
                Evaluacion(unidadId = unidadId, nombre = nombre.trim(), porcentajeMil = porcentajeMil,
                    notaMil = notaMil, orden = evaluaciones.siguienteOrden(unidadId))
            )
        } else {
            evaluaciones.actualizar(existente.copy(nombre = nombre.trim(), porcentajeMil = porcentajeMil, notaMil = notaMil))
        }
    }

    suspend fun eliminarEvaluacion(evaluacion: Evaluacion) = evaluaciones.eliminar(evaluacion)
}

// --- T2.6 Mapeo entidades -> dominio ---

fun Evaluacion.aCalc() = EvalCalc(id = id, nombre = nombre, porcentajeMil = porcentajeMil, notaMil = notaMil)

fun UnidadConEvaluaciones.ordenada(): UnidadConEvaluaciones =
    copy(evaluaciones = evaluaciones.sortedWith(compareBy({ it.orden }, { it.id })))

fun UnidadConEvaluaciones.aCalc() = UnidadCalc(
    id = unidad.id,
    nombre = unidad.nombre,
    porcentajeMil = unidad.porcentajeMil,
    evaluaciones = ordenada().evaluaciones.map { it.aCalc() },
)

/** Unidades ordenadas por `orden` (Room no garantiza el orden en @Relation). */
fun CursoCompleto.unidadesOrdenadas(): List<UnidadConEvaluaciones> =
    unidades.sortedWith(compareBy({ it.unidad.orden }, { it.unidad.id })).map { it.ordenada() }

fun CursoCompleto.aCalc() = CursoCalc(
    id = curso.id,
    nombre = curso.nombre,
    unidades = unidadesOrdenadas().map { it.aCalc() },
)
