package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioDto
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioRequest
import com.example.appmastermartini_grupo9.model.Rol

interface UsuarioRepository {
    suspend fun login(correo: String, clave: String): Result<UsuarioDto>
    suspend fun registrar(request: UsuarioRequest): Result<UsuarioDto>
    suspend fun obtenerUsuario(id: Long): Result<UsuarioDto>
    suspend fun actualizar(id: Long, request: UsuarioRequest): Result<UsuarioDto>
    suspend fun eliminar(id: Long): Result<Unit>
    suspend fun listarUsuarios(): Result<List<UsuarioDto>>

    suspend fun cambiarRol(id: Long, rol: Rol, solicitanteId: Long): Result<UsuarioDto>

    suspend fun solicitarRecuperacion(correo: String): Result<String>

    suspend fun restablecerClave(correo: String, codigo: String, nuevaClave: String): Result<String>
}
