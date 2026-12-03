package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioDto
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioRequest
import com.example.appmastermartini_grupo9.model.Rol

/**
 * Contrato del repositorio de usuarios. Implementación en la app: [UsuarioRepositoryRemoto] (ms-usuarios).
 */
interface UsuarioRepository {
    suspend fun login(correo: String, clave: String): Result<UsuarioDto>
    suspend fun registrar(request: UsuarioRequest): Result<UsuarioDto>
    suspend fun obtenerUsuario(id: Long): Result<UsuarioDto>
    suspend fun actualizar(id: Long, request: UsuarioRequest): Result<UsuarioDto>
    suspend fun eliminar(id: Long): Result<Unit>
    suspend fun listarUsuarios(): Result<List<UsuarioDto>>

    /** Cambia el rol de [id]; [solicitanteId] es el admin que lo pide (cabecera X-Usuario-Id). */
    suspend fun cambiarRol(id: Long, rol: Rol, solicitanteId: Long): Result<UsuarioDto>

    /** Pide un código de recuperación de 6 dígitos. Devuelve el mensaje del servidor. */
    suspend fun solicitarRecuperacion(correo: String): Result<String>

    /** Cambia la clave con el código recibido. Devuelve el mensaje del servidor. */
    suspend fun restablecerClave(correo: String, codigo: String, nuevaClave: String): Result<String>
}
