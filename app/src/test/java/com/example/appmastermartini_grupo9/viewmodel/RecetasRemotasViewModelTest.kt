package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.repository.RecetaRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Prueba la lógica del ViewModel del CRUD de recetas.
 * Se MOCKEA el RecetaRepository (MockK) para controlar qué "responde el servidor"
 * y verificar cómo cambia el estado de la pantalla (uiState).
 */
class RecetasRemotasViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: RecetaRepository
    private lateinit var viewModel: RecetasRemotasViewModel

    @Before
    fun setUp() {
        repository = mockk()
        viewModel = RecetasRemotasViewModel(repository)
    }

    private fun llenarFormularioValido() = viewModel.onFormularioChange {
        it.copy(
            titulo = "Mousse de chocolate",
            porciones = "8",
            tiempoMinutos = "45",
            ingredientes = "Ariba 70%\nDecor Up",
            pasos = "Fundir\nMontar"
        )
    }

    @Test
    fun `cargarRecetas exitoso llena la lista y quita el estado de carga`() = runTest {
        coEvery { repository.obtenerRecetas(null) } returns Result.success(listOf(TestData.receta(1), TestData.receta(2)))

        viewModel.cargarRecetas()

        val estado = viewModel.uiState.value
        assertEquals(2, estado.recetas.size)
        assertFalse(estado.cargando)
        assertNull(estado.error)
    }

    @Test
    fun `cargarRecetas con error guarda el mensaje`() = runTest {
        coEvery { repository.obtenerRecetas(any()) } returns Result.failure(Exception("Servidor apagado"))

        viewModel.cargarRecetas()

        assertEquals("Servidor apagado", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `filtrarPorCategoria guarda el filtro y consulta con esa categoria`() = runTest {
        coEvery { repository.obtenerRecetas("Gelato") } returns Result.success(listOf(TestData.receta(categoria = "Gelato")))

        viewModel.filtrarPorCategoria("Gelato")

        assertEquals("Gelato", viewModel.uiState.value.categoriaFiltro)
        coVerify { repository.obtenerRecetas("Gelato") }
    }

    @Test
    fun `guardar con formulario invalido NO llama al servidor y muestra errores`() = runTest {
        viewModel.nuevoFormulario()

        viewModel.guardarReceta("Ana")

        val errores = viewModel.uiState.value.formulario.errores
        assertTrue(errores.containsKey("titulo"))
        assertTrue(errores.containsKey("ingredientes"))
        coVerify(exactly = 0) { repository.crearReceta(any()) }
    }

    @Test
    fun `guardar receta nueva hace POST, marca exito y recarga la lista`() = runTest {
        coEvery { repository.crearReceta(any()) } returns Result.success(TestData.receta(10))
        coEvery { repository.obtenerRecetas(any()) } returns Result.success(listOf(TestData.receta(10)))
        viewModel.nuevoFormulario()
        llenarFormularioValido()

        viewModel.guardarReceta("Ana", 7)

        val estado = viewModel.uiState.value
        assertTrue(estado.guardadoExitoso)
        assertEquals("Receta publicada en el servidor", estado.mensaje)
        assertEquals(1, estado.recetas.size)
        coVerify { repository.crearReceta(match { it.titulo == "Mousse de chocolate" && it.porciones == 8 && it.autorId == 7L }) }
    }

    @Test
    fun `editar receta existente hace PUT con su id`() = runTest {
        coEvery { repository.actualizarReceta(5, any()) } returns Result.success(TestData.receta(5))
        coEvery { repository.obtenerRecetas(any()) } returns Result.success(emptyList())
        viewModel.editarReceta(TestData.receta(5))

        viewModel.guardarReceta("Ana")

        assertEquals("Receta actualizada", viewModel.uiState.value.mensaje)
        coVerify { repository.actualizarReceta(5, any()) }
        coVerify(exactly = 0) { repository.crearReceta(any()) }
    }

    @Test
    fun `si el servidor rechaza el guardado se informa el error y no se cierra el formulario`() = runTest {
        coEvery { repository.crearReceta(any()) } returns Result.failure(Exception("Sin conexión"))
        llenarFormularioValido()

        viewModel.guardarReceta("Ana")

        assertFalse(viewModel.uiState.value.guardadoExitoso)
        assertFalse(viewModel.uiState.value.guardando)
        assertEquals("Sin conexión", viewModel.uiState.value.mensaje)
    }

    @Test
    fun `eliminarReceta quita la receta de la lista`() = runTest {
        coEvery { repository.obtenerRecetas(any()) } returns Result.success(listOf(TestData.receta(1), TestData.receta(2)))
        coEvery { repository.eliminarReceta(1) } returns Result.success(Unit)
        viewModel.cargarRecetas()

        viewModel.eliminarReceta(1)

        assertEquals(listOf(2L), viewModel.uiState.value.recetas.map { it.id })
        assertEquals("Receta eliminada", viewModel.uiState.value.mensaje)
    }

    @Test
    fun `eliminarReceta con error mantiene la lista`() = runTest {
        coEvery { repository.obtenerRecetas(any()) } returns Result.success(listOf(TestData.receta(1)))
        coEvery { repository.eliminarReceta(1) } returns Result.failure(Exception("No existe"))
        viewModel.cargarRecetas()

        viewModel.eliminarReceta(1)

        assertEquals(1, viewModel.uiState.value.recetas.size)
        assertEquals("No existe", viewModel.uiState.value.mensaje)
    }

    @Test
    fun `cambiar un campo borra los errores y los avisos se pueden limpiar`() = runTest {
        viewModel.validarFormulario()
        assertTrue(viewModel.uiState.value.formulario.errores.isNotEmpty())

        viewModel.onFormularioChange { it.copy(titulo = "Nuevo") }
        assertTrue(viewModel.uiState.value.formulario.errores.isEmpty())

        coEvery { repository.eliminarReceta(any()) } returns Result.success(Unit)
        viewModel.eliminarReceta(1)
        viewModel.mensajeMostrado()
        viewModel.cierreFormularioProcesado()
        assertNull(viewModel.uiState.value.mensaje)
        assertFalse(viewModel.uiState.value.guardadoExitoso)
    }
}
