package com.promedio.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CicloDao {
    @Query("SELECT * FROM ciclo WHERE activo = 1 LIMIT 1")
    fun observarActivo(): Flow<CicloEntidad?>

    @Query("SELECT * FROM ciclo WHERE id = :id")
    fun observar(id: Long): Flow<CicloEntidad?>

    @Query(
        """SELECT ciclo.*, (SELECT COUNT(*) FROM curso WHERE curso.cicloId = ciclo.id) AS cantidadCursos
           FROM ciclo WHERE activo = 0 ORDER BY creadoEn DESC"""
    )
    fun observarHistorial(): Flow<List<CicloConteo>>

    @Insert
    suspend fun insertar(ciclo: CicloEntidad): Long

    @Update
    suspend fun actualizar(ciclo: CicloEntidad)

    @Delete
    suspend fun eliminar(ciclo: CicloEntidad)

    @Query("UPDATE ciclo SET activo = 0")
    suspend fun desactivarTodos()

    @Query("UPDATE ciclo SET activo = 1 WHERE id = :id")
    suspend fun marcarActivo(id: Long)

    @Query("UPDATE ciclo SET activo = 0 WHERE id = :id")
    suspend fun marcarInactivo(id: Long)

    /** Activa un ciclo y desactiva los demás en una sola transacción. */
    @Transaction
    suspend fun activar(id: Long) {
        desactivarTodos()
        marcarActivo(id)
    }

    /** Crea un ciclo nuevo como activo (el anterior pasa al historial). */
    @Transaction
    suspend fun crearActivo(nombre: String, ahora: Long): Long {
        desactivarTodos()
        return insertar(CicloEntidad(nombre = nombre, activo = true, creadoEn = ahora))
    }
}

@Dao
interface CursoDao {
    @Transaction
    @Query("SELECT * FROM curso WHERE cicloId = :cicloId ORDER BY orden, id")
    fun observarCompletosDeCiclo(cicloId: Long): Flow<List<CursoRelacion>>

    @Transaction
    @Query("SELECT * FROM curso WHERE id = :id")
    fun observarCompleto(id: Long): Flow<CursoRelacion?>

    @Transaction
    @Query("SELECT * FROM curso WHERE id = :id")
    suspend fun completo(id: Long): CursoRelacion?

    @Query("SELECT COALESCE(MAX(orden), -1) + 1 FROM curso WHERE cicloId = :cicloId")
    suspend fun siguienteOrden(cicloId: Long): Int

    @Insert
    suspend fun insertar(curso: CursoEntidad): Long

    @Update
    suspend fun actualizar(curso: CursoEntidad)

    @Delete
    suspend fun eliminar(curso: CursoEntidad)
}

@Dao
interface UnidadDao {
    @Query("SELECT COALESCE(MAX(orden), -1) + 1 FROM unidad WHERE cursoId = :cursoId")
    suspend fun siguienteOrden(cursoId: Long): Int

    @Insert
    suspend fun insertar(unidad: UnidadEntidad): Long

    @Update
    suspend fun actualizar(unidad: UnidadEntidad)

    @Delete
    suspend fun eliminar(unidad: UnidadEntidad)

    @Query("UPDATE unidad SET eliminadoEn = :momento WHERE id IN (:ids)")
    suspend fun marcarEliminadas(ids: List<Long>, momento: Long?)

    @Query("DELETE FROM unidad WHERE cursoId = :cursoId AND eliminadoEn IS NOT NULL")
    suspend fun vaciarPapelera(cursoId: Long)
}

@Dao
interface EvaluacionDao {
    @Query("SELECT COALESCE(MAX(orden), -1) + 1 FROM evaluacion WHERE unidadId = :unidadId")
    suspend fun siguienteOrden(unidadId: Long): Int

    @Insert
    suspend fun insertar(evaluacion: EvaluacionEntidad): Long

    @Update
    suspend fun actualizar(evaluacion: EvaluacionEntidad)

    @Delete
    suspend fun eliminar(evaluacion: EvaluacionEntidad)

    @Query("UPDATE evaluacion SET eliminadoEn = :momento WHERE id IN (:ids)")
    suspend fun marcarEliminadas(ids: List<Long>, momento: Long?)

    @Query(
        """DELETE FROM evaluacion WHERE eliminadoEn IS NOT NULL
           AND unidadId IN (SELECT id FROM unidad WHERE cursoId = :cursoId)"""
    )
    suspend fun vaciarPapelera(cursoId: Long)

    @Query("SELECT COUNT(*) FROM evaluacion WHERE notaMil < :minMil OR notaMil > :maxMil")
    suspend fun contarFuera(minMil: Long, maxMil: Long): Int
}
