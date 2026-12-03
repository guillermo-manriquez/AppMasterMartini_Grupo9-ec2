package com.example.appmastermartini_grupo9.model

/**
 * Rol del usuario en la app (decisión del grupo, ver docs/PROGRESO.md → "Decisiones vigentes").
 * Cada rol tiene los privilegios del anterior:
 * - INVITADO: sin cuenta, solo lectura. Existe solo en la app.
 * - CLIENTE: cuenta normal; comenta, publica recetas y en la comunidad, guarda recetas, toma cursos.
 * - CHEF: además publica recetas oficiales Master Martini.
 * - ADMIN: además modera la comunidad (borra contenido ajeno) y cambia roles.
 *
 * Toda la lógica de permisos vive aquí: las pantallas y ViewModels solo preguntan.
 */
enum class Rol(val etiqueta: String) {
    INVITADO("Invitado"),
    CLIENTE("Cliente"),
    CHEF("Chef"),
    ADMIN("Administrador");

    val puedeComentar: Boolean get() = this != INVITADO

    /** Publicar recetas propias en Descubre y publicaciones en Comunidad. */
    val puedePublicar: Boolean get() = this != INVITADO

    val puedePublicarRecetaOficial: Boolean get() = this == CHEF || this == ADMIN

    val puedeModerar: Boolean get() = this == ADMIN

    val puedeCambiarRoles: Boolean get() = this == ADMIN

    /**
     * Su propia receta la borra cualquiera con cuenta; una ajena solo un moderador,
     * y nunca una receta oficial de otro (las oficiales las administra Master Martini).
     */
    fun puedeEliminarReceta(esPropia: Boolean, esOficial: Boolean): Boolean =
        (esPropia && this != INVITADO) || (puedeModerar && !esOficial)

    /** Borrar comentarios de otros usuarios es moderación. */
    val puedeEliminarComentariosAjenos: Boolean get() = puedeModerar

    companion object {
        /** Roles que se pueden asignar desde el panel (INVITADO no existe en el servidor). */
        val asignables: List<Rol> = listOf(CLIENTE, CHEF, ADMIN)

        /**
         * Convierte el texto de ms-usuarios (o el guardado en DataStore) en un rol.
         * Una cuenta sin rol (servidor anterior a M07) o con un valor desconocido es CLIENTE:
         * nunca se dan privilegios de más por un dato raro.
         */
        fun desdeTexto(texto: String?): Rol =
            asignables.find { it.name.equals(texto?.trim(), ignoreCase = true) } ?: CLIENTE
    }
}
