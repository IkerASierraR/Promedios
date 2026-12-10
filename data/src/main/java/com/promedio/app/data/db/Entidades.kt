package com.promedio.app.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.promedio.app.domain.Ciclo
import com.promedio.app.domain.CicloConConteo
import com.promedio.app.domain.Curso
import com.promedio.app.domain.Evaluacion
import com.promedio.app.domain.Unidad
import com.promedio.app.domain.UnidadConEvaluaciones
import com.promedio.app.domain.armarCurso

@Entity(tableName = "ciclo")
data class CicloEntidad(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val activo: Boolean,
    val creadoEn: Long,
)

@Entity(
    tableName = "curso",
    foreignKeys = [ForeignKey(
        entity = CicloEntidad::class,
        parentColumns = ["id"],
        childColumns = ["cicloId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("cicloId")],
)
data class CursoEntidad(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cicloId: Long,
    val nombre: String,
    val orden: Int,
)

@Entity(
    tableName = "unidad",
    foreignKeys = [ForeignKey(
        entity = CursoEntidad::class,
        parentColumns = ["id"],
        childColumns = ["cursoId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("cursoId")],
)
data class UnidadEntidad(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cursoId: Long,
    val nombre: String,
    /** % sobre el curso, en milésimas. */
    val porcentajeMil: Long,
    val orden: Int,
    /** Desde el esquema 2: momento en que se mandó a la papelera. */
    val eliminadoEn: Long? = null,
)

@Entity(
    tableName = "evaluacion",
    foreignKeys = [ForeignKey(
        entity = UnidadEntidad::class,
        parentColumns = ["id"],
        childColumns = ["unidadId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("unidadId")],
)
data class EvaluacionEntidad(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val unidadId: Long,
    val nombre: String,
    /** % sobre la unidad, en milésimas. */
    val porcentajeMil: Long,
    /** null = pendiente. */
    val notaMil: Long?,
    val orden: Int,
    /** Desde el esquema 2: momento en que se mandó a la papelera. */
    val eliminadoEn: Long? = null,
)

/** Relaciones curso -> unidades -> evaluaciones. */
data class UnidadRelacion(
    @Embedded val unidad: UnidadEntidad,
    @Relation(parentColumn = "id", entityColumn = "unidadId")
    val evaluaciones: List<EvaluacionEntidad>,
)

data class CursoRelacion(
    @Embedded val curso: CursoEntidad,
    @Relation(entity = UnidadEntidad::class, parentColumn = "id", entityColumn = "cursoId")
    val unidades: List<UnidadRelacion>,
)

data class CicloConteo(
    @Embedded val ciclo: CicloEntidad,
    val cantidadCursos: Int,
)

// --- Entidades <-> dominio ---

fun CicloEntidad.aDominio() = Ciclo(id, nombre, activo, creadoEn)
fun Ciclo.aEntidad() = CicloEntidad(id, nombre, activo, creadoEn)
fun CursoEntidad.aDominio() = Curso(id, cicloId, nombre, orden)
fun Curso.aEntidad() = CursoEntidad(id, cicloId, nombre, orden)
fun UnidadEntidad.aDominio() = Unidad(id, cursoId, nombre, porcentajeMil, orden, eliminadoEn)
fun Unidad.aEntidad() = UnidadEntidad(id, cursoId, nombre, porcentajeMil, orden, eliminadoEn)
fun EvaluacionEntidad.aDominio() = Evaluacion(id, unidadId, nombre, porcentajeMil, notaMil, orden, eliminadoEn)
fun Evaluacion.aEntidad() = EvaluacionEntidad(id, unidadId, nombre, porcentajeMil, notaMil, orden, eliminadoEn)
fun CicloConteo.aDominio() = CicloConConteo(ciclo.aDominio(), cantidadCursos)

fun CursoRelacion.aDominio() = armarCurso(
    curso.aDominio(),
    unidades.map { u -> UnidadConEvaluaciones(u.unidad.aDominio(), u.evaluaciones.map { it.aDominio() }) },
)
