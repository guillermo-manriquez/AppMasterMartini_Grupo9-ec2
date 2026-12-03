package com.example.appmastermartini_grupo9.viewmodel

import android.app.Application
import com.example.appmastermartini_grupo9.MainDispatcherRule
import com.example.appmastermartini_grupo9.data.EstadoDataStore
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de EstadoViewModel con un EstadoDataStore mockeado (MockK).
 * Los Flow del mock son MutableStateFlow, así se puede simular lo que hay "guardado en disco".
 */
class EstadoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var dataStore: EstadoDataStore
    private val estadoGuardado = MutableStateFlow<Boolean?>(null)
    private val sesionGuardada = MutableStateFlow<Boolean?>(null)
    private val escalaGuardada = MutableStateFlow(1.0f)
    private val onboardingGuardado = MutableStateFlow<Boolean?>(null)
    private val usuarioGuardado = MutableStateFlow(Triple("", "", ""))
    private val usuarioIdGuardado = MutableStateFlow<Long?>(null)

    @Before
    fun setUp() {
        dataStore = mockk()
        every { dataStore.obtenerEstado() } returns estadoGuardado
        every { dataStore.obtenerSesionIniciada() } returns sesionGuardada
        every { dataStore.obtenerEscalaFuente() } returns escalaGuardada
        every { dataStore.obtenerOnboardingFuenteMostrado() } returns onboardingGuardado
        every { dataStore.obtenerUsuarioGuardado() } returns usuarioGuardado
        every { dataStore.obtenerUsuarioId() } returns usuarioIdGuardado
        every { dataStore.obtenerRol() } returns MutableStateFlow("CHEF")
        coEvery { dataStore.guardarEstado(any()) } just runs
        coEvery { dataStore.guardarSesion(any(), any(), any(), any(), any(), any()) } just runs
        coEvery { dataStore.guardarEscalaFuente(any()) } just runs
        coEvery { dataStore.guardarOnboardingFuenteMostrado(any()) } just runs
    }

    private fun crearViewModel() = EstadoViewModel(mockk<Application>(relaxed = true), dataStore)

    @Test
    fun `sin nada guardado carga los valores por defecto`() {
        val vm = crearViewModel()

        assertEquals(false, vm.activo.value)
        assertEquals(false, vm.sesionIniciada.value)
        assertEquals(1.0f, vm.escalaFuente.value, 0f)
        assertEquals(false, vm.onboardingFuenteMostrado.value)
        assertFalse(vm.mostrarMensaje.value)
    }

    @Test
    fun `carga lo guardado al iniciar`() = runTest {
        estadoGuardado.value = true
        sesionGuardada.value = true
        escalaGuardada.value = 1.3f
        onboardingGuardado.value = true
        usuarioGuardado.value = Triple("Demo Martini", "demo@mastermartini.cl", "@demomartini")
        usuarioIdGuardado.value = 3L

        val vm = crearViewModel()

        assertEquals(true, vm.activo.value)
        assertEquals(true, vm.sesionIniciada.value)
        assertEquals(1.3f, vm.escalaFuente.value, 0f)
        assertEquals(true, vm.onboardingFuenteMostrado.value)
        assertEquals("Demo Martini", vm.usuarioGuardado.first().first)
        assertEquals(3L, vm.usuarioIdGuardado.first())
    }

    @Test
    fun `sigue los cambios del DataStore`() {
        val vm = crearViewModel()

        sesionGuardada.value = true
        escalaGuardada.value = 1.15f

        assertEquals(true, vm.sesionIniciada.value)
        assertEquals(1.15f, vm.escalaFuente.value, 0f)
    }

    @Test
    fun `guardarSesion persiste los datos y marca la sesion`() {
        val vm = crearViewModel()

        vm.guardarSesion(true, "Demo Martini", "demo@mastermartini.cl", "@demomartini", 3L, "CHEF")

        coVerify { dataStore.guardarSesion(true, "Demo Martini", "demo@mastermartini.cl", "@demomartini", 3L, "CHEF") }
        assertEquals(true, vm.sesionIniciada.value)
    }

    @Test
    fun `cerrar sesion guarda false`() {
        sesionGuardada.value = true
        val vm = crearViewModel()

        vm.guardarSesion(false)

        coVerify { dataStore.guardarSesion(false, "", "", "", null, null) }
        assertEquals(false, vm.sesionIniciada.value)
    }

    @Test
    fun `alternarEstado guarda el valor contrario y muestra el mensaje por 2 segundos`() = runTest {
        val vm = crearViewModel()

        vm.alternarEstado()

        coVerify { dataStore.guardarEstado(true) }
        assertEquals(true, vm.activo.value)
        assertTrue(vm.mostrarMensaje.value)

        advanceTimeBy(1999)
        assertTrue(vm.mostrarMensaje.value)
        advanceTimeBy(2)
        assertFalse(vm.mostrarMensaje.value)
    }

    @Test
    fun `alternarEstado desde activado lo desactiva`() = runTest {
        estadoGuardado.value = true
        val vm = crearViewModel()

        vm.alternarEstado()

        coVerify { dataStore.guardarEstado(false) }
        assertEquals(false, vm.activo.value)
    }

    @Test
    fun `guardarEscalaFuente persiste y actualiza la escala`() {
        val vm = crearViewModel()

        vm.guardarEscalaFuente(1.3f)

        coVerify { dataStore.guardarEscalaFuente(1.3f) }
        assertEquals(1.3f, vm.escalaFuente.value, 0f)
    }

    @Test
    fun `marcarOnboardingFuenteMostrado lo guarda como mostrado`() {
        val vm = crearViewModel()

        vm.marcarOnboardingFuenteMostrado()

        coVerify { dataStore.guardarOnboardingFuenteMostrado(true) }
        assertEquals(true, vm.onboardingFuenteMostrado.value)
    }
}
