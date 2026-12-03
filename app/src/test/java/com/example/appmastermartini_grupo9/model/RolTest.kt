package com.example.appmastermartini_grupo9.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Permisos de cada uno de los 4 roles (M08). */
class RolTest {

    /** Tabla de permisos esperada: una fila por rol, en el orden INVITADO, CLIENTE, CHEF, ADMIN. */
    private fun permisos(rol: Rol) = listOf(
        rol.puedeComentar,
        rol.puedePublicar,
        rol.puedePublicarRecetaOficial,
        rol.puedeModerar,
        rol.puedeEliminarComentariosAjenos,
        rol.puedeCambiarRoles
    )

    @Test
    fun `invitado solo lee`() {
        assertEquals(listOf(false, false, false, false, false, false), permisos(Rol.INVITADO))
    }

    @Test
    fun `cliente comenta y publica`() {
        assertEquals(listOf(true, true, false, false, false, false), permisos(Rol.CLIENTE))
    }

    @Test
    fun `chef ademas publica recetas oficiales`() {
        assertEquals(listOf(true, true, true, false, false, false), permisos(Rol.CHEF))
    }

    @Test
    fun `admin ademas modera y cambia roles`() {
        assertEquals(listOf(true, true, true, true, true, true), permisos(Rol.ADMIN))
    }

    @Test
    fun `cada rol tiene permisos distintos`() {
        assertEquals(4, Rol.entries.map { permisos(it) }.toSet().size)
    }

    @Test
    fun `eliminar receta segun el rol, si es propia y si es oficial`() {
        // Propia: cualquiera con cuenta
        Rol.asignables.forEach { assertTrue(it.puedeEliminarReceta(esPropia = true, esOficial = false)) }
        assertTrue(Rol.CHEF.puedeEliminarReceta(esPropia = true, esOficial = true))
        assertFalse(Rol.INVITADO.puedeEliminarReceta(esPropia = true, esOficial = false))
        // Ajena: solo el moderador, y nunca una oficial
        assertFalse(Rol.CLIENTE.puedeEliminarReceta(esPropia = false, esOficial = false))
        assertFalse(Rol.CHEF.puedeEliminarReceta(esPropia = false, esOficial = false))
        assertTrue(Rol.ADMIN.puedeEliminarReceta(esPropia = false, esOficial = false))
        assertFalse(Rol.ADMIN.puedeEliminarReceta(esPropia = false, esOficial = true))
    }

    @Test
    fun `desde texto del servidor`() {
        assertEquals(Rol.CLIENTE, Rol.desdeTexto("CLIENTE"))
        assertEquals(Rol.CHEF, Rol.desdeTexto("chef"))
        assertEquals(Rol.ADMIN, Rol.desdeTexto(" ADMIN "))
    }

    @Test
    fun `texto nulo o desconocido es cliente, nunca mas privilegios`() {
        assertEquals(Rol.CLIENTE, Rol.desdeTexto(null))
        assertEquals(Rol.CLIENTE, Rol.desdeTexto(""))
        assertEquals(Rol.CLIENTE, Rol.desdeTexto("JEFE"))
        // INVITADO no existe en el servidor: una cuenta con sesión no queda como invitado
        assertEquals(Rol.CLIENTE, Rol.desdeTexto("INVITADO"))
    }

    @Test
    fun `roles asignables y etiquetas`() {
        assertEquals(listOf(Rol.CLIENTE, Rol.CHEF, Rol.ADMIN), Rol.asignables)
        assertEquals("Administrador", Rol.ADMIN.etiqueta)
    }
}
