package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.dto.PostreDto

/**
 * Contrato del repositorio de postres internacionales.
 * Implementación en la app: [PostresRepositoryRemoto] (API externa TheMealDB).
 */
interface PostresRepository {
    suspend fun obtenerPostres(): Result<List<PostreDto>>
    suspend fun obtenerDetalle(id: String): Result<PostreDto>
}
