package com.example.appmastermartini_grupo9.model

enum class Rol(val etiqueta: String) {
    INVITADO("Invitado"),
    CLIENTE("Cliente"),
    CHEF("Chef"),
    ADMIN("Administrador");

    val puedeComentar: Boolean get() = this != INVITADO

    val puedePublicar: Boolean get() = this != INVITADO

    val puedePublicarRecetaOficial: Boolean get() = this == CHEF || this == ADMIN

    val puedeModerar: Boolean get() = this == ADMIN

    val puedeCambiarRoles: Boolean get() = this == ADMIN

    fun puedeEliminarReceta(esPropia: Boolean, esOficial: Boolean): Boolean =
        (esPropia && this != INVITADO) || (puedeModerar && !esOficial)

    val puedeEliminarComentariosAjenos: Boolean get() = puedeModerar

    companion object {
        val asignables: List<Rol> = listOf(CLIENTE, CHEF, ADMIN)

        fun desdeTexto(texto: String?): Rol =
            asignables.find { it.name.equals(texto?.trim(), ignoreCase = true) } ?: CLIENTE
    }
}
