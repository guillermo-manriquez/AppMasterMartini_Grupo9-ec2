package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.model.ValidadorAuth
import com.example.appmastermartini_grupo9.repository.MENSAJE_SIN_CONEXION
import com.example.appmastermartini_grupo9.repository.UsuarioRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Flujo de recuperación de contraseña (M09): éxito y error de cada paso. */
class RecuperarClaveViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: UsuarioRepository = mockk()
    private val viewModel = RecuperarClaveViewModel(repository)

    private val correo = "demo@mastermartini.cl"
    private val codigoInvalido = "El código es incorrecto o ya expiró. Pide uno nuevo"

    private fun llegarAlPasoCodigo() {
        coEvery { repository.solicitarRecuperacion(correo) } returns Result.success("Código generado")
        viewModel.solicitarCodigo(correo)
    }

    // ---------- Paso 1: pedir el código ----------

    @Test
    fun `iniciar parte en el paso correo con el correo del login`() {
        viewModel.iniciar(" $correo ")

        assertEquals(PasoRecuperacion.CORREO, viewModel.uiState.value.paso)
        assertEquals(correo, viewModel.uiState.value.correo)
    }

    @Test
    fun `solicitar codigo correcto avanza al paso codigo`() = runTest {
        coEvery { repository.solicitarRecuperacion(correo) } returns Result.success("Código generado")

        viewModel.solicitarCodigo("  $correo ")

        val estado = viewModel.uiState.value
        assertEquals(PasoRecuperacion.CODIGO, estado.paso)
        assertEquals(correo, estado.correo)
        assertEquals("Código generado", estado.mensaje)
        assertFalse(estado.enviando)
        assertNull(estado.error)
    }

    @Test
    fun `solicitar codigo con correo invalido no llama al servidor`() = runTest {
        viewModel.solicitarCodigo("demo@")

        val estado = viewModel.uiState.value
        assertEquals(PasoRecuperacion.CORREO, estado.paso)
        assertTrue(estado.errores.containsKey(ValidadorAuth.CORREO))
        coVerify(exactly = 0) { repository.solicitarRecuperacion(any()) }
    }

    @Test
    fun `solicitar codigo sin conexion muestra el error y se queda en el paso correo`() = runTest {
        coEvery { repository.solicitarRecuperacion(any()) } returns Result.failure(Exception(MENSAJE_SIN_CONEXION))

        viewModel.solicitarCodigo(correo)

        val estado = viewModel.uiState.value
        assertEquals(PasoRecuperacion.CORREO, estado.paso)
        assertEquals(MENSAJE_SIN_CONEXION, estado.error)
        assertFalse(estado.enviando)
    }

    // ---------- Paso 2: código y nueva clave ----------

    @Test
    fun `restablecer correcto termina en el paso listo`() = runTest {
        llegarAlPasoCodigo()
        coEvery { repository.restablecerClave(correo, "482913", "Nueva2026") } returns
            Result.success("Contraseña actualizada. Ya puedes iniciar sesión")

        viewModel.restablecer(" 482913 ", "Nueva2026", "Nueva2026")

        val estado = viewModel.uiState.value
        assertEquals(PasoRecuperacion.LISTO, estado.paso)
        assertEquals("Contraseña actualizada. Ya puedes iniciar sesión", estado.mensaje)
        assertNull(estado.error)
    }

    @Test
    fun `restablecer con codigo invalido muestra el error del servidor`() = runTest {
        llegarAlPasoCodigo()
        coEvery { repository.restablecerClave(any(), any(), any()) } returns Result.failure(Exception(codigoInvalido))

        viewModel.restablecer("000000", "Nueva2026", "Nueva2026")

        val estado = viewModel.uiState.value
        assertEquals(PasoRecuperacion.CODIGO, estado.paso)
        assertEquals(codigoInvalido, estado.error)
        assertFalse(estado.enviando)
    }

    @Test
    fun `restablecer con datos invalidos no llama al servidor`() = runTest {
        llegarAlPasoCodigo()

        viewModel.restablecer("12", "abc", "xyz")

        val errores = viewModel.uiState.value.errores
        assertEquals(setOf(ValidadorAuth.CODIGO, ValidadorAuth.CLAVE, ValidadorAuth.CONFIRMACION), errores.keys)
        coVerify(exactly = 0) { repository.restablecerClave(any(), any(), any()) }
    }

    @Test
    fun `un envio correcto limpia los errores anteriores`() = runTest {
        llegarAlPasoCodigo()
        viewModel.restablecer("12", "Nueva2026", "Nueva2026")
        assertTrue(viewModel.uiState.value.errores.isNotEmpty())
        coEvery { repository.restablecerClave(any(), any(), any()) } returns Result.success("ok")

        viewModel.restablecer("482913", "Nueva2026", "Nueva2026")

        assertTrue(viewModel.uiState.value.errores.isEmpty())
        assertEquals(PasoRecuperacion.LISTO, viewModel.uiState.value.paso)
    }

    @Test
    fun `reenviar codigo pide otro para el mismo correo`() = runTest {
        llegarAlPasoCodigo()

        viewModel.reenviarCodigo()

        coVerify(exactly = 2) { repository.solicitarRecuperacion(correo) }
        assertEquals(PasoRecuperacion.CODIGO, viewModel.uiState.value.paso)
    }

    @Test
    fun `volver al correo regresa al primer paso`() = runTest {
        llegarAlPasoCodigo()

        viewModel.volverAlCorreo()

        assertEquals(PasoRecuperacion.CORREO, viewModel.uiState.value.paso)
        assertEquals(correo, viewModel.uiState.value.correo)
    }
}
