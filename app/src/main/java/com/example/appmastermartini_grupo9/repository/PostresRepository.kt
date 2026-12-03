package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.dto.PostreDto

interface PostresRepository {
    suspend fun obtenerPostres(): Result<List<PostreDto>>
    suspend fun obtenerDetalle(id: String): Result<PostreDto>
}
