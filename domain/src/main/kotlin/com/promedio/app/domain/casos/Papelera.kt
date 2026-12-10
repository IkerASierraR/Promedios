package com.promedio.app.domain.casos

import com.promedio.app.domain.EvaluacionEliminada
import com.promedio.app.domain.RepositorioAcademico
import com.promedio.app.domain.Unidad
import javax.inject.Inject

/** Devuelve algo de la papelera al curso. Una evaluación trae también su unidad si estaba eliminada. */
class RestaurarDePapelera @Inject constructor(private val repo: RepositorioAcademico) {
    suspend operator fun invoke(unidad: Unidad) = repo.restaurar(unidadIds = listOf(unidad.id))

    suspend operator fun invoke(eliminada: EvaluacionEliminada) = repo.restaurar(
        unidadIds = if (eliminada.unidadEliminada) listOf(eliminada.unidad.id) else emptyList(),
        evaluacionIds = listOf(eliminada.evaluacion.id),
    )
}
