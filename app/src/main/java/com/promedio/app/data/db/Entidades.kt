package com.promedio.app.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "ciclo")
data class Ciclo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val activo: Boolean,
    val creadoEn: Long,
)

@Entity(
    tableName = "curso",
    foreignKeys = [ForeignKey(
        entity = Ciclo::class,
        parentColumns = ["id"],
        childColumns = ["cicloId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("cicloId")],
)
data class Curso(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cicloId: Long,
    val nombre: String,
    val orden: Int,
)

@Entity(
    tableName = "unidad",
    foreignKeys = [ForeignKey(
        entity = Curso::class,
        parentColumns = ["id"],
        childColumns = ["cursoId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("cursoId")],
)
data class Unidad(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cursoId: Long,
    val nombre: String,
    /** % sobre el curso, en milésimas. */
    val porcentajeMil: Long,
    val orden: Int,
)

@Entity(
    tableName = "evaluacion",
    foreignKeys = [ForeignKey(
        entity = Unidad::class,
        parentColumns = ["id"],
        childColumns = ["unidadId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("unidadId")],
)
data class Evaluacion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val unidadId: Long,
    val nombre: String,
    /** % sobre la unidad, en milésimas. */
    val porcentajeMil: Long,
    /** null = pendiente. */
    val notaMil: Long?,
    val orden: Int,
)

/** Relaciones curso -> unidades -> evaluaciones. */
data class UnidadConEvaluaciones(
    @Embedded val unidad: Unidad,
    @Relation(parentColumn = "id", entityColumn = "unidadId")
    val evaluaciones: List<Evaluacion>,
)

data class CursoCompleto(
    @Embedded val curso: Curso,
    @Relation(entity = Unidad::class, parentColumn = "id", entityColumn = "cursoId")
    val unidades: List<UnidadConEvaluaciones>,
)

data class CicloConConteo(
    @Embedded val ciclo: Ciclo,
    val cantidadCursos: Int,
)
