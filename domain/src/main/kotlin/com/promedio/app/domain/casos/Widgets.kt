package com.promedio.app.domain.casos

import javax.inject.Inject

/**
 * Los cursos que todavía se pueden aprobar pero exigen la nota más alta en lo pendiente, de mayor a menor.
 * No entran los ya aprobados, los perdidos ni los que no tienen nada pendiente.
 */
class CursosQueMasNecesitan @Inject constructor() {
    operator fun invoke(cursos: List<CursoResumen>, cantidad: Int = 3): List<CursoResumen> =
        cursos.filter { it.necesaria != null }.sortedByDescending { it.necesaria }.take(cantidad)
}
