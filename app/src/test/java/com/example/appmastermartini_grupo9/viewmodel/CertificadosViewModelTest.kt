package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.model.Certificado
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Certificados en CursosViewModel (M14): carga de "Mis certificados", error y reintento,
 * y la felicitación con el certificado recién emitido al aprobar el quiz.
 */
class CertificadosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val curso = CursoGastronomico(
        id = 1, moduloNumero = 1, especialidades = emptySet(), titulo = "Bombonería", nivel = "Intermedio", chef = "Chef Matteo",
        duracion = "1h", leccionesCount = 1, insumoClave = "Ariba", resumen = "Templado", imagenRes = 0,
        lecciones = listOf(LeccionCurso(id = 101, numero = 1, titulo = "Cacao", duracionTexto = "10 mins")),
        preguntas = listOf(PreguntaQuiz(11, 1, "¿Forma cristalina?", listOf("IV", "V")))
    )

    private val pendiente = InscripcionCurso(id = 5, cursoId = 1, leccionesCompletadas = setOf(101), quizDisponible = true)

    private fun certificado(codigo: String = "MM-ABCD-EFGH", cursoId: Int = 1) = Certificado(
        codigo = codigo, usuarioId = 7, usuarioNombre = "Valentina Soto", cursoId = cursoId,
        cursoTitulo = "Bombonería", chef = "Chef Matteo", horas = 1, fechaEmision = "2026-12-02T19:00:00"
    )

    private fun aprobado(certificado: Certificado?) = ResultadoQuiz(
        correctas = 1, total = 1, porcentaje = 100, aprobado = true, detalle = listOf(true),
        inscripcion = pendiente.copy(terminada = true, quizAprobado = true, quizPorcentaje = 100),
        certificado = certificado
    )

    private lateinit var repository: CursoRepository
    private lateinit var viewModel: CursosViewModel

    @Before
    fun setUp() {
        repository = mockk()
        coEvery { repository.obtenerCursos() } returns Result.success(listOf(curso))
        coEvery { repository.obtenerInscripciones(7) } returns Result.success(listOf(pendiente))
        coEvery { repository.obtenerCertificados(7) } returns Result.success(emptyList())
        viewModel = CursosViewModel(repository)
    }

    private fun estado() = viewModel.uiState.value

    private fun rendirQuizAprobado() {
        viewModel.abrirQuiz(1)
        viewModel.elegirRespuesta(1, 0)
        viewModel.enviarQuiz()
    }

    @Test
    fun `al iniciar sesion carga los certificados del usuario`() {
        coEvery { repository.obtenerCertificados(7) } returns Result.success(listOf(certificado()))

        viewModel.establecerUsuario(7)

        assertEquals(listOf("MM-ABCD-EFGH"), estado().certificados.map { it.codigo })
        assertFalse(estado().cargandoCertificados)
        assertNull(estado().errorCertificados)
    }

    @Test
    fun `invitado no pide certificados al servidor`() {
        viewModel.cargarCertificados()

        assertTrue(estado().certificados.isEmpty())
        coVerify(exactly = 0) { repository.obtenerCertificados(any()) }
    }

    @Test
    fun `si falla la carga guarda el error y reintentar lo corrige`() {
        coEvery { repository.obtenerCertificados(7) } returns Result.failure(Exception("Sin conexión con el servidor"))
        viewModel.establecerUsuario(7)

        assertEquals("Sin conexión con el servidor", estado().errorCertificados)
        assertTrue(estado().certificados.isEmpty())

        coEvery { repository.obtenerCertificados(7) } returns Result.success(listOf(certificado()))
        viewModel.cargarCertificados()

        assertNull(estado().errorCertificados)
        assertEquals(1, estado().certificados.size)
    }

    @Test
    fun `aprobar el quiz envia el nombre y muestra la felicitacion con el certificado`() {
        coEvery { repository.enviarQuiz(5, listOf(0), "Valentina Soto") } returns Result.success(aprobado(certificado()))
        viewModel.establecerUsuario(7)
        viewModel.establecerNombre("  Valentina Soto ")

        rendirQuizAprobado()

        assertEquals("MM-ABCD-EFGH", estado().certificadoNuevo?.codigo)
        assertEquals(listOf("MM-ABCD-EFGH"), estado().certificados.map { it.codigo })
        coVerify(exactly = 1) { repository.enviarQuiz(5, listOf(0), "Valentina Soto") }
    }

    @Test
    fun `nombre en blanco se envia como null`() {
        coEvery { repository.enviarQuiz(5, listOf(0), null) } returns Result.success(aprobado(certificado()))
        viewModel.establecerUsuario(7)
        viewModel.establecerNombre("   ")

        rendirQuizAprobado()

        coVerify(exactly = 1) { repository.enviarQuiz(5, listOf(0), null) }
    }

    @Test
    fun `volver a rendir un curso terminado no repite la felicitacion ni duplica el certificado`() {
        coEvery { repository.obtenerInscripciones(7) } returns
            Result.success(listOf(pendiente.copy(terminada = true, quizAprobado = true)))
        coEvery { repository.obtenerCertificados(7) } returns Result.success(listOf(certificado()))
        coEvery { repository.enviarQuiz(5, any(), any()) } returns Result.success(aprobado(certificado()))
        viewModel.establecerUsuario(7)

        rendirQuizAprobado()

        assertNull(estado().certificadoNuevo)
        assertEquals(1, estado().certificados.size)
    }

    @Test
    fun `cerrar la felicitacion cierra tambien el quiz`() {
        coEvery { repository.enviarQuiz(5, any(), any()) } returns Result.success(aprobado(certificado()))
        viewModel.establecerUsuario(7)
        rendirQuizAprobado()

        viewModel.cerrarFelicitacion()

        assertNull(estado().certificadoNuevo)
        assertNull(estado().quiz)
        assertEquals(1, estado().certificados.size) // sigue en "Mis certificados"
    }

    @Test
    fun `cerrar sesion limpia los certificados`() {
        coEvery { repository.obtenerCertificados(7) } returns Result.success(listOf(certificado()))
        viewModel.establecerUsuario(7)

        viewModel.establecerUsuario(null)

        assertTrue(estado().certificados.isEmpty())
        assertNull(estado().certificadoNuevo)
    }
}
