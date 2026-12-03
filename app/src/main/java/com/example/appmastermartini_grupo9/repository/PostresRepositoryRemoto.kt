package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.PostresApiService
import com.example.appmastermartini_grupo9.data.remote.RetrofitClient
import com.example.appmastermartini_grupo9.data.remote.dto.PostreDto

class PostresRepositoryRemoto(
    private val api: PostresApiService = RetrofitClient.postresApi
) : PostresRepository {
    override suspend fun obtenerPostres(): Result<List<PostreDto>> =
        llamadaSegura { api.listarPorCategoria("Dessert") }
            .map { respuesta -> respuesta.meals.orEmpty() }

    override suspend fun obtenerDetalle(id: String): Result<PostreDto> =
        llamadaSegura { api.obtenerDetalle(id) }
            .mapCatching { respuesta ->
                respuesta.meals?.firstOrNull() ?: throw Exception("No se encontró el postre")
            }
}
