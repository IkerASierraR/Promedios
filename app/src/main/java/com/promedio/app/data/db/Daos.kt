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
    fun observarActivo(): Flow<Ciclo?>

    @Query("SELECT * FROM ciclo WHERE id = :id")
    fun observar(id: Long): Flow<Ciclo?>

    @Query(
        """SELECT ciclo.*, (SELECT COUNT(*) FROM curso WHERE curso.cicloId = ciclo.id) AS cantidadCursos
           FROM ciclo WHERE activo = 0 ORDER BY creadoEn DESC"""
    )
    fun observarHistorial(): Flow<List<CicloConConteo>>

    @Insert
    suspend fun insertar(ciclo: Ciclo): Long

    @Update
    suspend fun actualizar(ciclo: Ciclo)

    @Delete
    suspend fun eliminar(ciclo: Ciclo)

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
        return insertar(Ciclo(nombre = nombre, activo = true, creadoEn = ahora))
    }
}

@Dao
interface CursoDao {
    @Transaction
    @Query("SELECT * FROM curso WHERE cicloId = :cicloId ORDER BY orden, id")
    fun observarCompletosDeCiclo(cicloId: Long): Flow<List<CursoCompleto>>

    @Transaction
    @Query("SELECT * FROM curso WHERE id = :id")
    fun observarCompleto(id: Long): Flow<CursoCompleto?>

    @Query("SELECT COALESCE(MAX(orden), -1) + 1 FROM curso WHERE cicloId = :cicloId")
    suspend fun siguienteOrden(cicloId: Long): Int

    @Insert
    suspend fun insertar(curso: Curso): Long

    @Update
    suspend fun actualizar(curso: Curso)

    @Delete
    suspend fun eliminar(curso: Curso)
}

@Dao
interface UnidadDao {
    @Query("SELECT COALESCE(MAX(orden), -1) + 1 FROM unidad WHERE cursoId = :cursoId")
    suspend fun siguienteOrden(cursoId: Long): Int

    @Insert
    suspend fun insertar(unidad: Unidad): Long

    @Update
    suspend fun actualizar(unidad: Unidad)

    @Delete
    suspend fun eliminar(unidad: Unidad)
}

@Dao
interface EvaluacionDao {
    @Query("SELECT COALESCE(MAX(orden), -1) + 1 FROM evaluacion WHERE unidadId = :unidadId")
    suspend fun siguienteOrden(unidadId: Long): Int

    @Insert
    suspend fun insertar(evaluacion: Evaluacion): Long

    @Update
    suspend fun actualizar(evaluacion: Evaluacion)

    @Delete
    suspend fun eliminar(evaluacion: Evaluacion)
}
