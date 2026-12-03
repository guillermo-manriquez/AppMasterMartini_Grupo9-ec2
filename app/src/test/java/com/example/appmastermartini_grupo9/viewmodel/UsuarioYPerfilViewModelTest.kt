package com.example.appmastermartini_grupo9.viewmodel

import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Validaciones del formulario de registro local (UsuarioViewModel). */
class UsuarioViewModelTest {

    private val viewModel = UsuarioViewModel()

    @Test
    fun `formulario vacio es invalido y marca errores`() {
        assertFalse(viewModel.validarFormulario())
        val errores = viewModel.estado.value.errores
        assertNotNull(errores.nombre)
        assertNotNull(errores.correo)
        assertNotNull(errores.clave)
        assertNotNull(errores.direccion)
    }

    @Test
    fun `formulario completo es valido`() {
        viewModel.onNombreChange("Ana")
        viewModel.onCorreoChange("ana@pasteleria.cl")
        viewModel.onClaveChange("secreta1")
        viewModel.onConfirmarClaveChange("secreta1")
        viewModel.onDireccionChange("Av. Providencia 123")
        viewModel.onTelefonoChange("+56912345678")
        viewModel.onRutChange("12345678-5")
        viewModel.onAceptarTerminosChange(true)

        assertTrue(viewModel.validarFormulario())
        assertEquals("+56912345678", viewModel.estado.value.telefono)
    }

    @Test
    fun `no aceptar terminos invalida el formulario`() {
        viewModel.onNombreChange("Ana")
        viewModel.onCorreoChange("ana@pasteleria.cl")
        viewModel.onClaveChange("secreta1")
        viewModel.onDireccionChange("Calle 1")
        viewModel.onAceptarTerminosChange(false)

        assertFalse(viewModel.validarFormulario())
    }

    @Test
    fun `handle se limpia de arroba, espacios y mayusculas`() {
        viewModel.onHandleChange(" @Chef Ana ")
        assertEquals("chefana", viewModel.estado.value.handle)
    }

    @Test
    fun `editar un campo borra su error`() {
        viewModel.validarFormulario()
        viewModel.onNombreChange("Ana")
        assertNull(viewModel.estado.value.errores.nombre)
    }
}

/** Foto de perfil (cámara / galería). */
class PerfilViewModelTest {

    private val viewModel = PerfilViewModel()

    @Test
    fun `actualizar imagen con null no borra la actual y limpiar si`() {
        val uri = mockk<android.net.Uri>()
        viewModel.actualizarImagen(uri)
        viewModel.actualizarImagen(null)
        assertEquals(uri, viewModel.imagenUri.value)

        viewModel.limpiarImagen()
        assertNull(viewModel.imagenUri.value)
    }
}
