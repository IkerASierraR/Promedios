package com.promedio.app.domain.casos

import com.promedio.app.domain.Curso
import com.promedio.app.domain.Evaluacion
import com.promedio.app.domain.RepositorioAcademico
import com.promedio.app.domain.Unidad
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

data class Pendiente(val evaluacion: Evaluacion, val unidad: Unidad)

data class CursoConPendientes(val curso: Curso, val pendientes: List<Pendiente>)

/** Evaluaciones sin nota del ciclo activo, por curso. Solo los cursos que tienen alguna. */
class ObservarPendientes @Inject constructor(private val repo: RepositorioAcademico) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<CursoConPendientes>> = repo.cicloActivo().flatMapLatest { ciclo ->
        if (ciclo == null) return@flatMapLatest flowOf(emptyList())
        repo.cursosDeCiclo(ciclo.id).map { cursos ->
            cursos.map { c ->
                CursoConPendientes(
                    c.curso,
                    c.unidades.flatMap { u -> u.evaluaciones.filter { it.notaMil == null }.map { Pendiente(it, u.unidad) } },
                )
            }.filter { it.pendientes.isNotEmpty() }
        }
    }
}

class HayCicloActivo @Inject constructor(private val repo: RepositorioAcademico) {
    suspend operator fun invoke(): Boolean = repo.cicloActivo().first() != null
}
