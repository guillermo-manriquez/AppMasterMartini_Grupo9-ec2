package com.example.appmastermartini_grupo9.viewmodel

import com.example.appmastermartini_grupo9.model.CarpetaRecetas
import com.example.appmastermartini_grupo9.repository.ColeccionesRepository
import com.example.appmastermartini_grupo9.repository.ColeccionesRepositoryLocal
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Recetas guardadas y carpetas del usuario (ColeccionesViewModel). */
class ColeccionesViewModelTest {

    private val viewModel = ColeccionesViewModel()

    private fun estado() = viewModel.uiState.value

    @Test
    fun `al iniciar carga guardadas y carpetas del repositorio local`() {
        val repo = ColeccionesRepositoryLocal()
        assertEquals(repo.obtenerGuardadasIniciales(), estado().recetasGuardadasIds)
        assertEquals(repo.obtenerCarpetasIniciales(), estado().carpetas)
    }

    @Test
    fun `usa los datos que entrega el repositorio`() {
        val carpeta = CarpetaRecetas(id = 1, nombre = "Prueba", recetasOficialesIds = listOf(9))
        val repo = mockk<ColeccionesRepository>()
        every { repo.obtenerGuardadasIniciales() } returns setOf(9)
        every { repo.obtenerCarpetasIniciales() } returns listOf(carpeta)

        val vm = ColeccionesViewModel(repo)

        assertEquals(setOf(9), vm.uiState.value.recetasGuardadasIds)
        assertEquals(listOf(carpeta), vm.uiState.value.carpetas)
    }

    @Test
    fun `guardar y quitar receta de favoritos`() {
        val id = 999
        viewModel.toggleGuardarReceta(id)
        assertTrue(id in estado().recetasGuardadasIds)

        viewModel.toggleGuardarReceta(id)
        assertFalse(id in estado().recetasGuardadasIds)
    }

    @Test
    fun `crear carpeta, agregar y quitar recetas y eliminarla`() {
        val recetaId = 999
        viewModel.crearCarpeta("  Navidad  ", recetasInicialesIds = listOf(recetaId))
        val carpeta = estado().carpetas.first()
        assertEquals("Navidad", carpeta.nombre)
        assertEquals("Ahora", carpeta.actualizadoHace)
        assertTrue(recetaId in estado().recetasGuardadasIds)

        viewModel.toggleRecetaEnCarpeta(carpeta.id, recetaId)
        assertFalse(recetaId in estado().carpetas.first { it.id == carpeta.id }.recetasOficialesIds)
        viewModel.toggleRecetaEnCarpeta(carpeta.id, recetaId)
        assertTrue(recetaId in estado().carpetas.first { it.id == carpeta.id }.recetasOficialesIds)

        viewModel.eliminarCarpeta(carpeta.id)
        assertNull(estado().carpetas.find { it.id == carpeta.id })
    }

    @Test
    fun `cambiar una carpeta no toca las demas`() {
        val otras = estado().carpetas.drop(1)
        viewModel.toggleRecetaEnCarpeta(estado().carpetas.first().id, 999)
        assertEquals(otras, estado().carpetas.drop(1))
    }

    @Test
    fun `no se crea carpeta con nombre vacio`() {
        val antes = estado().carpetas.size
        viewModel.crearCarpeta("   ")
        assertEquals(antes, estado().carpetas.size)
    }

    @Test
    fun `olvidar receta la quita de guardadas y de todas las carpetas`() {
        val recetaId = estado().carpetas.first().recetasOficialesIds.first()

        viewModel.olvidarReceta(recetaId)

        assertFalse(recetaId in estado().recetasGuardadasIds)
        assertTrue(estado().carpetas.none { recetaId in it.recetasOficialesIds })
    }
}
