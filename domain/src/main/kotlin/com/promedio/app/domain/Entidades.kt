package com.promedio.app.domain

data class Ciclo(val id: Long = 0, val nombre: String, val activo: Boolean, val creadoEn: Long)

data class Curso(val id: Long = 0, val cicloId: Long, val nombre: String, val orden: Int)

/** [porcentajeMil]: % sobre el curso, en milésimas. */
data class Unidad(
    val id: Long = 0,
    val cursoId: Long,
    val nombre: String,
    val porcentajeMil: Long,
    val orden: Int,
)

/** [porcentajeMil]: % sobre la unidad, en milésimas. [notaMil] null = pendiente. */
data class Evaluacion(
    val id: Long = 0,
    val unidadId: Long,
    val nombre: String,
    val porcentajeMil: Long,
    val notaMil: Long?,
    val orden: Int,
)

/** Las evaluaciones vienen ordenadas. */
data class UnidadConEvaluaciones(val unidad: Unidad, val evaluaciones: List<Evaluacion>)

/** Las unidades vienen ordenadas. */
data class CursoCompleto(val curso: Curso, val unidades: List<UnidadConEvaluaciones>)

data class CicloConConteo(val ciclo: Ciclo, val cantidadCursos: Int)

/** Unidad ya revisada por el usuario, lista para guardar. */
data class UnidadImportada(val nombre: String, val porcentajeMil: Long, val evaluaciones: List<EvalLeida>)

enum class Tema(val clave: String) {
    CLARO("claro"), OSCURO("oscuro"), SISTEMA("sistema");

    companion object {
        fun desde(clave: String?): Tema = entries.firstOrNull { it.clave == clave } ?: SISTEMA
    }
}

data class Ajustes(
    /** null -> primer arranque (R20). */
    val notaAprobatoriaMil: Long?,
    val tema: Tema,
    /** Usar los colores del fondo de pantalla (Android 12+) en vez de la paleta propia. */
    val colorDinamico: Boolean = false,
    val escala: Escala = Escala.PREDETERMINADA,
) {
    /** Si la aprobatoria guardada no cabe en la escala (no debería pasar), se usa el límite más cercano. */
    val reglas: Reglas
        get() = Reglas(escala, (notaAprobatoriaMil ?: escala.minMil).coerceIn(escala.minMil, escala.maxMil))
}

fun String.mismoNombre(otro: String): Boolean = trim().equals(otro.trim(), ignoreCase = true)

// --- Hacia los modelos de cálculo ---

fun Evaluacion.aCalc() = EvalCalc(id = id, nombre = nombre, porcentajeMil = porcentajeMil, notaMil = notaMil)

fun UnidadConEvaluaciones.aCalc() = UnidadCalc(
    id = unidad.id,
    nombre = unidad.nombre,
    porcentajeMil = unidad.porcentajeMil,
    evaluaciones = evaluaciones.map { it.aCalc() },
)

fun CursoCompleto.aCalc() = CursoCalc(id = curso.id, nombre = curso.nombre, unidades = unidades.map { it.aCalc() })
