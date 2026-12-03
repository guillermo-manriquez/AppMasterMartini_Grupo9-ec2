package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaRequest

/**
 * Contrato del repositorio de recetas. Los ViewModels dependen de esta interfaz,
 * no de una implementación concreta: en la app se usa [RecetaRepositoryRemoto]
 * (ms-recetas) y en las pruebas un mock.
 */
interface RecetaRepository {
    suspend fun obtenerRecetas(categoria: String? = null): Result<List<RecetaDto>>
    suspend fun obtenerReceta(id: Long): Result<RecetaDto>
    suspend fun crearReceta(request: RecetaRequest): Result<RecetaDto>
    suspend fun actualizarReceta(id: Long, request: RecetaRequest): Result<RecetaDto>
    suspend fun eliminarReceta(id: Long): Result<Unit>
}
