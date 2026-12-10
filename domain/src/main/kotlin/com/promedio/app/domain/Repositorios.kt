package com.promedio.app.domain

import kotlinx.coroutines.flow.Flow

interface RepositorioAcademico {
    // --- Ciclos ---
    fun cicloActivo(): Flow<Ciclo?>
    fun ciclo(id: Long): Flow<Ciclo?>
    fun historial(): Flow<List<CicloConConteo>>

    /** Crea un ciclo y lo deja activo; el anterior pasa al historial. */
    suspend fun crearCiclo(nombre: String): Long
    suspend fun renombrarCiclo(ciclo: Ciclo, nombre: String)
    suspend fun cerrarCiclo(id: Long)
    suspend fun activarCiclo(id: Long)
    suspend fun eliminarCiclo(ciclo: Ciclo)

    // --- Cursos ---
    fun cursosDeCiclo(cicloId: Long): Flow<List<CursoCompleto>>
    fun curso(id: Long): Flow<CursoCompleto?>
    suspend fun crearCurso(cicloId: Long, nombre: String): Long
    suspend fun actualizarCurso(curso: Curso)
    suspend fun eliminarCurso(curso: Curso)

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
    )

    /**
     * Guarda las unidades leídas de una foto. Si el curso ya tiene una unidad con el mismo nombre,
     * se actualiza su peso y sus evaluaciones anteriores van a la papelera, para no duplicarla.
     */
    suspend fun importarUnidades(cursoId: Long, nuevas: List<UnidadImportada>)

    // --- Papelera ---
    suspend fun enviarAPapelera(unidad: Unidad)
    suspend fun enviarAPapelera(evaluacion: Evaluacion)

    /** Saca de la papelera todo lo indicado, en una sola transacción. */
    suspend fun restaurar(unidadIds: List<Long> = emptyList(), evaluacionIds: List<Long> = emptyList())

    /** Borra la unidad con todas sus evaluaciones. No se puede deshacer. */
    suspend fun eliminarDefinitivamente(unidad: Unidad)
    suspend fun eliminarDefinitivamente(evaluacion: Evaluacion)
    suspend fun vaciarPapelera(cursoId: Long)

    // --- Evaluaciones ---
    suspend fun guardarEvaluacion(
        unidadId: Long,
        existente: Evaluacion?,
        nombre: String,
        porcentajeMil: Long,
        notaMil: Long?,
    )

    /** Cuántas notas guardadas, de cualquier ciclo, no caben en [escala]. */
    suspend fun contarNotasFuera(escala: Escala): Int
}

interface RepositorioAjustes {
    val ajustes: Flow<Ajustes>
    suspend fun guardarReglas(reglas: Reglas)
    suspend fun guardarTema(tema: Tema)
    suspend fun guardarColorDinamico(activo: Boolean)
}

/** Lee una tabla de notas de una imagen, en el mismo celular. Las rutas son URI en texto. */
interface LectorDeFotos {
    /** Archivo temporal donde la app de cámara guarda la foto. */
    fun uriParaCamara(): String

    /** Lee la imagen y borra los archivos temporales, haya salido bien o no. */
    suspend fun leer(uri: String, escala: Escala): List<UnidadLeida>
}
