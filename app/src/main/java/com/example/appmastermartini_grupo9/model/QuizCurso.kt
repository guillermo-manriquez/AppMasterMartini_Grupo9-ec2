package com.example.appmastermartini_grupo9.model

data class QuizEnCurso(
    val cursoId: Int,
    val respuestas: Map<Int, Int> = emptyMap(),
    val errores: Map<String, String> = emptyMap(),
    val enviando: Boolean = false,
    val resultado: ResultadoQuiz? = null
)

object ValidadorQuiz {

    const val PORCENTAJE_APROBACION = 60

    fun campo(numeroPregunta: Int) = "pregunta_$numeroPregunta"

    fun validar(preguntas: List<PreguntaQuiz>, respuestas: Map<Int, Int>): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        if (preguntas.isEmpty()) errores["quiz"] = "Este curso no tiene quiz"
        preguntas.forEach { p ->
            val elegida = respuestas[p.numero]
            if (elegida == null || elegida !in p.opciones.indices) errores[campo(p.numero)] = "Elige una respuesta"
        }
        return errores
    }

    fun enOrden(preguntas: List<PreguntaQuiz>, respuestas: Map<Int, Int>): List<Int> =
        preguntas.sortedBy { it.numero }.map { respuestas.getValue(it.numero) }
}
