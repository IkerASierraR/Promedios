package com.promedio.app.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Curso con sus unidades: % de la unidad a lista de (% de la evaluación, nota o null). */
fun cursoDePrueba(id: Long, vararg unidades: Pair<Long, List<Pair<Long, Long?>>>, cicloId: Long = 1): CursoCompleto =
    armarCurso(
        Curso(id, cicloId, "Curso $id", id.toInt()),
        unidades.mapIndexed { i, (pct, evals) ->
            val unidadId = id * 100 + i
            UnidadConEvaluaciones(
                Unidad(unidadId, id, "Unidad ${i + 1}", pct, i),
                evals.mapIndexed { j, (p, nota) -> Evaluacion(unidadId * 100 + j, unidadId, "E${j + 1}", p, nota, j) },
            )
        },
    )

class AjustesFalsos(reglas: Reglas) : RepositorioAjustes {
    override val ajustes: Flow<Ajustes> =
        flowOf(Ajustes(notaAprobatoriaMil = reglas.aprobatoriaMil, tema = Tema.SISTEMA, escala = reglas.escala))
    override suspend fun guardarReglas(reglas: Reglas) = error("no se usa")
    override suspend fun guardarTema(tema: Tema) = error("no se usa")
    override suspend fun guardarColorDinamico(activo: Boolean) = error("no se usa")
}

/** Solo lectura, con los datos que se le pasan. */
class RepositorioFalso(
    private val ciclos: List<Ciclo> = emptyList(),
    private val cursos: Map<Long, List<CursoCompleto>> = emptyMap(),
) : RepositorioAcademico {
    override fun cicloActivo(): Flow<Ciclo?> = flowOf(ciclos.find { it.activo })
    override fun ciclo(id: Long): Flow<Ciclo?> = flowOf(ciclos.find { it.id == id })
    override fun historial(): Flow<List<CicloConConteo>> = flowOf(
        ciclos.filter { !it.activo }.sortedByDescending { it.creadoEn }.map { CicloConConteo(it, cursos[it.id].orEmpty().size) },
    )
    override fun cursosDeCiclo(cicloId: Long): Flow<List<CursoCompleto>> = flowOf(cursos[cicloId].orEmpty())
    override fun curso(id: Long): Flow<CursoCompleto?> = flowOf(cursos.values.flatten().find { it.curso.id == id })

    override suspend fun crearCiclo(nombre: String): Long = error("no se usa")
    override suspend fun renombrarCiclo(ciclo: Ciclo, nombre: String) = error("no se usa")
    override suspend fun cerrarCiclo(id: Long) = error("no se usa")
    override suspend fun activarCiclo(id: Long) = error("no se usa")
    override suspend fun eliminarCiclo(ciclo: Ciclo) = error("no se usa")
    override suspend fun crearCurso(cicloId: Long, nombre: String): Long = error("no se usa")
    override suspend fun actualizarCurso(curso: Curso) = error("no se usa")
    override suspend fun eliminarCurso(curso: Curso) = error("no se usa")
    override suspend fun guardarUnidad(
        cursoId: Long, existente: Unidad?, nombre: String, porcentajeMil: Long, plantilla: List<Evaluacion>,
    ) = error("no se usa")
    override suspend fun importarUnidades(cursoId: Long, nuevas: List<UnidadImportada>) = error("no se usa")
    override suspend fun enviarAPapelera(unidad: Unidad) = error("no se usa")
    override suspend fun enviarAPapelera(evaluacion: Evaluacion) = error("no se usa")
    override suspend fun restaurar(unidadIds: List<Long>, evaluacionIds: List<Long>) = error("no se usa")
    override suspend fun eliminarDefinitivamente(unidad: Unidad) = error("no se usa")
    override suspend fun eliminarDefinitivamente(evaluacion: Evaluacion) = error("no se usa")
    override suspend fun vaciarPapelera(cursoId: Long) = error("no se usa")
    override suspend fun guardarEvaluacion(
        unidadId: Long, existente: Evaluacion?, nombre: String, porcentajeMil: Long, notaMil: Long?,
    ) = error("no se usa")
    override suspend fun contarNotasFuera(escala: Escala): Int = error("no se usa")
}
