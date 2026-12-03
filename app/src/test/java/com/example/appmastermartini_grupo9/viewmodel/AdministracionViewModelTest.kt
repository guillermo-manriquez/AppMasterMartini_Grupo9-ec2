package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.repository.UsuarioRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/** Panel de administración: listar cuentas y cambiar roles con PUT /api/usuarios/{id}/rol (M08). */
class AdministracionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: UsuarioRepository = mockk()
    private val viewModel = AdministracionViewModel(repository)

    private val adminId = 4L

    @Test
    fun `cargar usuarios los ordena por id`() = runTest {
        coEvery { repository.listarUsuarios() } returns Result.success(listOf(TestData.usuario(3), TestData.usuario(1)))

        viewModel.cargarUsuarios()

        assertEquals(listOf(1L, 3L), viewModel.uiState.value.usuarios.map { it.id })
        assertFalse(viewModel.uiState.value.cargando)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `cargar usuarios sin conexion guarda el error`() = runTest {
        coEvery { repository.listarUsuarios() } returns Result.failure(Exception("No se pudo conectar con el servidor."))

        viewModel.cargarUsuarios()

        assertEquals("No se pudo conectar con el servidor.", viewModel.uiState.value.error)
    }

    @Test
    fun `cambiar rol con exito actualiza la fila y avisa`() = runTest {
        coEvery { repository.listarUsuarios() } returns Result.success(listOf(TestData.usuario(1), TestData.usuario(2)))
        coEvery { repository.cambiarRol(2, Rol.CHEF, adminId) } returns Result.success(TestData.usuario(2, rol = "CHEF"))
        viewModel.cargarUsuarios()

        viewModel.cambiarRol(2, Rol.CHEF, solicitanteId = adminId, rolSolicitante = Rol.ADMIN)

        val estado = viewModel.uiState.value
        assertEquals("CHEF", estado.usuarios.first { it.id == 2L }.rol)
        assertEquals("CLIENTE", estado.usuarios.first { it.id == 1L }.rol)
        assertNull(estado.cambiandoId)
        assertEquals("Ana Pastelera ahora es Chef", estado.mensaje)
        coVerify { repository.cambiarRol(2, Rol.CHEF, adminId) }

        viewModel.mensajeMostrado()
        assertNull(viewModel.uiState.value.mensaje)
    }

    @Test
    fun `cambiar rol con 403 muestra el mensaje del servidor y no cambia la lista`() = runTest {
        coEvery { repository.listarUsuarios() } returns Result.success(listOf(TestData.usuario(2)))
        coEvery { repository.cambiarRol(any(), any(), any()) } returns
            Result.failure(Exception("Solo un administrador puede cambiar roles"))
        viewModel.cargarUsuarios()

        // La app cree que es admin (p. ej. rol guardado viejo) pero el servidor dice que no
        viewModel.cambiarRol(2, Rol.ADMIN, solicitanteId = 7, rolSolicitante = Rol.ADMIN)

        val estado = viewModel.uiState.value
        assertEquals("Solo un administrador puede cambiar roles", estado.mensaje)
        assertEquals("CLIENTE", estado.usuarios.single().rol)
        assertNull(estado.cambiandoId)
    }

    @Test
    fun `sin rol de admin o sin id no se llama al servidor`() = runTest {
        viewModel.cambiarRol(2, Rol.CHEF, solicitanteId = 7, rolSolicitante = Rol.CHEF)
        assertEquals("Solo un administrador con sesión puede cambiar roles", viewModel.uiState.value.mensaje)

        viewModel.cambiarRol(2, Rol.CHEF, solicitanteId = null, rolSolicitante = Rol.ADMIN)
        // INVITADO no se asigna en el servidor
        viewModel.cambiarRol(2, Rol.INVITADO, solicitanteId = adminId, rolSolicitante = Rol.ADMIN)

        coVerify(exactly = 0) { repository.cambiarRol(any(), any(), any()) }
    }
}
