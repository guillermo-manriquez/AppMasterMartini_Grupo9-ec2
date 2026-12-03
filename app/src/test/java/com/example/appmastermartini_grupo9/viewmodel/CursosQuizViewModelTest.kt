package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.model.CursoGastronomico
import com.example.appmastermartini_grupo9.model.InscripcionCurso
import com.example.appmastermartini_grupo9.model.LeccionCurso
import com.example.appmastermartini_grupo9.model.PreguntaQuiz
import com.example.appmastermartini_grupo9.model.ResultadoQuiz
import com.example.appmastermartini_grupo9.repository.CursoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Quiz final en CursosViewModel (M13). La corrección la hace el servidor (mock):
 * aquí se prueba que el ViewModel valida, envía en orden y refleja aprobado / reprobado.
 */
class CursosQuizViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val curso = CursoGastronomico(
        id = 1, moduloNumero = 1, especialidades = emptySet(), titulo = "Bombonería", nivel = "Intermedio", chef = "Chef Matteo",
        duracion = "1h", leccionesCount = 2, insumoClave = "Ariba", resumen = "Templado", imagenRes = 0,
        lecciones = listOf(
            LeccionCurso(id = 101, numero = 1, titulo = "Cacao", duracionTexto = "10 mins"),
            LeccionCurso(id = 102, numero = 2, titulo = "Templado", duracionTexto = "20 mins")
        ),
        preguntas = listOf(
            PreguntaQuiz(11, 1, "¿Forma cristalina?", listOf("IV", "V", "VI")),
            PreguntaQuiz(12, 2, "¿Temperatura?", listOf("24 °C", "31 °C")),
            PreguntaQuiz(13, 3, "¿Conservación?", listOf("Congelador", "15-18 °C"))
        )
    )

    // Todas las lecciones completas: el quiz está disponible
    private val lista = InscripcionCurso(id = 5, cursoId = 1, leccionesCompletadas = setOf(101, 102), quizDisponible = true)

    private lateinit var repository: CursoRepository
    private lateinit var viewModel: CursosViewModel

    @Before
    fun setUp() {
        repository = mockk()
        coEvery { repository.obtenerCursos() } returns Result.success(listOf(curso))
        coEvery { repository.obtenerInscripciones(7) } returns Result.success(listOf(lista))
        coEvery { repository.obtenerCertificados(any()) } returns Result.success(emptyList())
        viewModel = CursosViewModel(repository)
        viewModel.establecerUsuario(7)
    }

    private fun estado() = viewModel.uiState.value

    private fun responderTodo() {
        viewModel.elegirRespuesta(3, 1)   // se responde en desorden a propósito
        viewModel.elegirRespuesta(1, 1)
        viewModel.elegirRespuesta(2, 0)
    }

    private fun resultado(correctas: Int, aprobado: Boolean) = ResultadoQuiz(
        correctas = correctas, total = 3, porcentaje = correctas * 100 / 3, aprobado = aprobado,
        detalle = List(3) { it < correctas },
        inscripcion = lista.copy(quizAprobado = aprobado, terminada = aprobado, quizPorcentaje = correctas * 100 / 3)
    )

    @Test
    fun `no se puede abrir el quiz con lecciones pendientes`() {
        coEvery { repository.obtenerInscripciones(8) } returns
            Result.success(listOf(InscripcionCurso(id = 6, cursoId = 1, leccionesCompletadas = setOf(101))))
        viewModel.establecerUsuario(8)

        viewModel.abrirQuiz(1)

        assertNull(estado().quiz)
        assertEquals("Completa todas las lecciones para rendir el quiz", estado().mensaje)
    }

    @Test
    fun `un invitado que intenta abrir el quiz ve el dialogo de inicio de sesion`() {
        viewModel.establecerUsuario(null)

        viewModel.abrirQuiz(1)

        assertNull(estado().quiz)
        assertTrue(estado().pedirLogin)
    }

    @Test
    fun `completar la ultima leccion avisa que falta el quiz`() {
        coEvery { repository.obtenerInscripciones(8) } returns
            Result.success(listOf(InscripcionCurso(id = 6, cursoId = 1, leccionesCompletadas = setOf(101))))
        coEvery { repository.completarLeccion(6, 102) } returns
            Result.success(InscripcionCurso(id = 6, cursoId = 1, leccionesCompletadas = setOf(101, 102), quizDisponible = true))
        viewModel.establecerUsuario(8)

        viewModel.completarLeccion(cursoId = 1, leccionId = 102)

        assertEquals(CursosViewModel.MENSAJE_QUIZ_DISPONIBLE, estado().mensaje)
        assertFalse(estado().inscripciones.getValue(1).terminada)
    }

    @Test
    fun `enviar con preguntas sin responder marca los errores y no llama al servidor`() {
        viewModel.abrirQuiz(1)
        viewModel.elegirRespuesta(1, 0)

        viewModel.enviarQuiz()

        val quiz = estado().quiz!!
        assertEquals(setOf("pregunta_2", "pregunta_3"), quiz.errores.keys)
        assertNull(quiz.resultado)
        coVerify(exactly = 0) { repository.enviarQuiz(any(), any(), any()) }

        // Al responder, el error de esa pregunta desaparece
        viewModel.elegirRespuesta(2, 1)
        assertEquals(setOf("pregunta_3"), estado().quiz!!.errores.keys)
    }

    @Test
    fun `aprobar envia las respuestas en orden y termina el curso`() {
        coEvery { repository.enviarQuiz(5, listOf(1, 0, 1), null) } returns Result.success(resultado(3, aprobado = true))
        viewModel.abrirQuiz(1)
        responderTodo()

        viewModel.enviarQuiz()

        val quiz = estado().quiz!!
        assertTrue(quiz.resultado!!.aprobado)
        assertFalse(quiz.enviando)
        assertTrue(estado().inscripciones.getValue(1).terminada)
        assertTrue(estado().inscripciones.getValue(1).quizAprobado)
        assertEquals(CursosViewModel.MENSAJE_CURSO_TERMINADO, estado().mensaje)
        coVerify(exactly = 1) { repository.enviarQuiz(5, listOf(1, 0, 1), null) }
    }

    @Test
    fun `reprobar no termina el curso y reintentar deja el quiz en blanco`() {
        coEvery { repository.enviarQuiz(5, any(), any()) } returns Result.success(resultado(1, aprobado = false))
        viewModel.abrirQuiz(1)
        responderTodo()

        viewModel.enviarQuiz()

        assertFalse(estado().quiz!!.resultado!!.aprobado)
        assertFalse(estado().inscripciones.getValue(1).terminada)
        assertEquals(33, estado().inscripciones.getValue(1).quizPorcentaje)
        assertNull(estado().mensaje)

        // Con el resultado a la vista las respuestas quedan fijas
        viewModel.elegirRespuesta(1, 2)
        assertEquals(1, estado().quiz!!.respuestas[1])

        viewModel.reintentarQuiz()
        val nuevo = estado().quiz!!
        assertTrue(nuevo.respuestas.isEmpty())
        assertNull(nuevo.resultado)
        assertEquals(1, nuevo.cursoId)
    }

    @Test
    fun `si el servidor falla se puede volver a enviar`() {
        coEvery { repository.enviarQuiz(5, any(), any()) } returns Result.failure(Exception("Sin conexión con el servidor"))
        viewModel.abrirQuiz(1)
        responderTodo()

        viewModel.enviarQuiz()

        assertFalse(estado().quiz!!.enviando)
        assertNull(estado().quiz!!.resultado)
        assertEquals("Sin conexión con el servidor", estado().mensaje)
    }

    @Test
    fun `cerrar el quiz y cerrar sesion lo descartan`() {
        viewModel.abrirQuiz(1)
        assertNotNull(estado().quiz)
        viewModel.cerrarQuiz()
        assertNull(estado().quiz)

        viewModel.abrirQuiz(1)
        viewModel.establecerUsuario(null)
        assertNull(estado().quiz)
    }
}
