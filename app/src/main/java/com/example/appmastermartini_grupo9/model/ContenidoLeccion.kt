package com.example.appmastermartini_grupo9.model

/**
 * Texto de una lección dividido en bloques para dibujarlo con formato.
 * Formato que manda ms-cursos (una línea por bloque):
 *   "# Título de sección" · "- viñeta" · "1. paso numerado" · cualquier otra línea = párrafo.
 */
sealed class BloqueLeccion {
    data class Titulo(val texto: String) : BloqueLeccion()
    data class Vineta(val texto: String) : BloqueLeccion()
    data class Paso(val numero: Int, val texto: String) : BloqueLeccion()
    data class Parrafo(val texto: String) : BloqueLeccion()
}

private val PASO = Regex("""^(\d+)\.\s+(.+)$""")

fun bloquesLeccion(texto: String): List<BloqueLeccion> = texto.lines()
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .map { linea ->
        val paso = PASO.matchEntire(linea)
        when {
            linea.startsWith("# ") -> BloqueLeccion.Titulo(linea.removePrefix("# ").trim())
            linea.startsWith("- ") -> BloqueLeccion.Vineta(linea.removePrefix("- ").trim())
            paso != null -> BloqueLeccion.Paso(paso.groupValues[1].toInt(), paso.groupValues[2].trim())
            else -> BloqueLeccion.Parrafo(linea)
        }
    }
