package com.example.appmastermartini_grupo9.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Test

/** Preferencias, notificaciones y privacidad (ConfiguracionViewModel). */
class ConfiguracionViewModelTest {

    private val viewModel = ConfiguracionViewModel()

    @Test
    fun `valores por defecto`() {
        assertEquals(ConfiguracionUiState(), viewModel.uiState.value)
        assertEquals("Métrico (g · ml · °C)", viewModel.uiState.value.unidadesPasteleria)
        assertEquals(false, viewModel.uiState.value.notifCatalogoProductos)
    }

    @Test
    fun `unidades e idioma cambian`() {
        viewModel.cambiarUnidadesPasteleria("Imperial")
        viewModel.cambiarIdiomaApp("English")
        assertEquals("Imperial", viewModel.uiState.value.unidadesPasteleria)
        assertEquals("English", viewModel.uiState.value.idiomaApp)
    }

    @Test
    fun `preferencias y notificaciones alternan`() {
        fun valores() = viewModel.uiState.value.let {
            listOf(
                it.respuestaHaptica, it.notifPushGeneral, it.notifForoComunidad, it.notifRecetasYCursos,
                it.notifCatalogoProductos, it.boletinCorreo, it.perfilPublicoComunidad, it.altaCalidadSoloWifi
            )
        }
        val antes = valores()

        viewModel.toggleRespuestaHaptica(); viewModel.toggleNotifPushGeneral(); viewModel.toggleNotifForoComunidad()
        viewModel.toggleNotifRecetasYCursos(); viewModel.toggleNotifCatalogoProductos(); viewModel.toggleBoletinCorreo()
        viewModel.togglePerfilPublicoComunidad(); viewModel.toggleAltaCalidadSoloWifi()

        assertEquals(antes.map { !it }, valores())
    }
}
