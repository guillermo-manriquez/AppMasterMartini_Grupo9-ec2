package com.example.appmastermartini_grupo9.model

/**
 * Quiz final de un curso mientras el usuario lo responde.
 * [respuestas]: número de pregunta -> índice de la opción elegida.
 * [resultado] queda en null hasta que el servidor corrige.
 */
data class QuizEnCurso(
    val cursoId: Int,
    val respuestas: Map<Int, Int> = emptyMap(),
    val errores: Map<String, String> = emptyMap(),
    val enviando: Boolean = false,
    val resultado: ResultadoQuiz? = null
)

/**
 * Validación del quiz antes de enviarlo. La corrección (qué respuesta es la buena y el 60%)
 * la hace ms-cursos: la app nunca recibe las respuestas correctas.
 */
object ValidadorQuiz {

    const val PORCENTAJE_APROBACION = 60

    fun campo(numeroPregunta: Int) = "pregunta_$numeroPregunta"

    /** Devuelve un error por cada pregunta sin responder o con una opción que no existe. */
    fun validar(preguntas: List<PreguntaQuiz>, respuestas: Map<Int, Int>): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        if (preguntas.isEmpty()) errores["quiz"] = "Este curso no tiene quiz"
        preguntas.forEach { p ->
            val elegida = respuestas[p.numero]
            if (elegida == null || elegida !in p.opciones.indices) errores[campo(p.numero)] = "Elige una respuesta"
        }
        return errores
    }

    /** Respuestas en el orden de las preguntas, como las espera el servidor. Llamar después de [validar]. */
    fun enOrden(preguntas: List<PreguntaQuiz>, respuestas: Map<Int, Int>): List<Int> =
        preguntas.sortedBy { it.numero }.map { respuestas.getValue(it.numero) }
}
