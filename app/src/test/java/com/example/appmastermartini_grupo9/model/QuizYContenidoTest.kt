package com.example.appmastermartini_grupo9.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** ValidadorQuiz (antes de enviar) y el formato del texto de las lecciones (M13). */
class QuizYContenidoTest {

    private val preguntas = listOf(
        PreguntaQuiz(12, 2, "Segunda", listOf("A", "B")),
        PreguntaQuiz(11, 1, "Primera", listOf("A", "B", "C"))
    )

    @Test
    fun `quiz completo no tiene errores`() {
        assertTrue(ValidadorQuiz.validar(preguntas, mapOf(1 to 2, 2 to 0)).isEmpty())
    }

    @Test
    fun `pregunta sin responder u opcion inexistente es error`() {
        val errores = ValidadorQuiz.validar(preguntas, mapOf(1 to 3))

        assertEquals(setOf("pregunta_1", "pregunta_2"), errores.keys)
        assertEquals("Elige una respuesta", errores["pregunta_2"])
    }

    @Test
    fun `un curso sin preguntas no se puede enviar`() {
        assertEquals(setOf("quiz"), ValidadorQuiz.validar(emptyList(), emptyMap()).keys)
    }

    @Test
    fun `las respuestas se envian en el orden de las preguntas`() {
        assertEquals(listOf(2, 0), ValidadorQuiz.enOrden(preguntas, mapOf(2 to 0, 1 to 2)))
    }

    @Test
    fun `el texto de la leccion se divide en titulos, vinetas, pasos y parrafos`() {
        val texto = """
            # Objetivo
            Templar sin errores.

            - Cobertura Ariba
            1. Funde a 45 °C.
            10. Haz la prueba.
            Temperatura: 31.5 °C
        """.trimIndent()

        assertEquals(
            listOf(
                BloqueLeccion.Titulo("Objetivo"),
                BloqueLeccion.Parrafo("Templar sin errores."),
                BloqueLeccion.Vineta("Cobertura Ariba"),
                BloqueLeccion.Paso(1, "Funde a 45 °C."),
                BloqueLeccion.Paso(10, "Haz la prueba."),
                BloqueLeccion.Parrafo("Temperatura: 31.5 °C")
            ),
            bloquesLeccion(texto)
        )
    }

    @Test
    fun `texto sin formato queda como un parrafo`() {
        assertEquals(listOf(BloqueLeccion.Parrafo("Compara coberturas")), bloquesLeccion("Compara coberturas"))
        assertTrue(bloquesLeccion("").isEmpty())
    }
}
