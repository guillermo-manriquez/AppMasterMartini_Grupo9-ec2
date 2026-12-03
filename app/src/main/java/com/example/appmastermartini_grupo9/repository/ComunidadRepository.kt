package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.model.PublicacionComunidad

/**
 * Contrato del foro de Comunidad: publicaciones e interacciones iniciales del usuario.
 * Implementación en la app: [ComunidadRepositoryLocal] (datos en memoria).
 */
interface ComunidadRepository {
    fun obtenerPublicacionesIniciales(): List<PublicacionComunidad>

    /** Publicaciones con "me gusta" del usuario al abrir la app. */
    fun obtenerLikesIniciales(): Set<Int>

    /** Publicaciones reposteadas por el usuario al abrir la app. */
    fun obtenerRepostsIniciales(): Set<Int>

    /** Respuestas con "me gusta", con la clave "postId-comentarioId". */
    fun obtenerLikesComentariosIniciales(): Set<String>
}
