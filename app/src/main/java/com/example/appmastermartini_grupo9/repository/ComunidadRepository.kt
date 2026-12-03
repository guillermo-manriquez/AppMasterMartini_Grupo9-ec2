package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.model.PublicacionComunidad

interface ComunidadRepository {
    fun obtenerPublicacionesIniciales(): List<PublicacionComunidad>

    fun obtenerLikesIniciales(): Set<Int>

    fun obtenerRepostsIniciales(): Set<Int>

    fun obtenerLikesComentariosIniciales(): Set<String>
}
