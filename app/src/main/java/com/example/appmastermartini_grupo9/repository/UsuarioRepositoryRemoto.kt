package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.data.remote.RetrofitClient
import com.example.appmastermartini_grupo9.data.remote.UsuarioApiService
import com.example.appmastermartini_grupo9.data.remote.dto.CambioRolRequest
import com.example.appmastermartini_grupo9.data.remote.dto.LoginRequest
import com.example.appmastermartini_grupo9.data.remote.dto.RecuperarClaveRequest
import com.example.appmastermartini_grupo9.data.remote.dto.RestablecerClaveRequest
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioDto
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioRequest
import com.example.appmastermartini_grupo9.model.Rol

/**
 * Repositorio de usuarios: único punto de acceso al microservicio ms-usuarios.
 *
 * Implementación remota de [UsuarioRepository]: habla con ms-usuarios vía Retrofit.
 */
class UsuarioRepositoryRemoto(
    private val api: UsuarioApiService = RetrofitClient.usuarioApi
) : UsuarioRepository {
    override suspend fun login(correo: String, clave: String): Result<UsuarioDto> =
        llamadaSegura { api.login(LoginRequest(correo.trim(), clave)) }

    override suspend fun registrar(request: UsuarioRequest): Result<UsuarioDto> =
        llamadaSegura { api.registrar(request) }

    override suspend fun obtenerUsuario(id: Long): Result<UsuarioDto> =
        llamadaSegura { api.obtenerUsuario(id) }

    override suspend fun actualizar(id: Long, request: UsuarioRequest): Result<UsuarioDto> =
        llamadaSegura { api.actualizar(id, request) }

    override suspend fun eliminar(id: Long): Result<Unit> =
        llamadaSinCuerpo { api.eliminar(id) }

    override suspend fun listarUsuarios(): Result<List<UsuarioDto>> =
        llamadaSegura { api.listar() }

    override suspend fun cambiarRol(id: Long, rol: Rol, solicitanteId: Long): Result<UsuarioDto> =
        llamadaSegura { api.cambiarRol(id, solicitanteId, CambioRolRequest(rol.name)) }

    override suspend fun solicitarRecuperacion(correo: String): Result<String> =
        llamadaSegura { api.recuperarClave(RecuperarClaveRequest(correo.trim())) }
            .map { it.mensaje ?: MENSAJE_CODIGO_ENVIADO }

    override suspend fun restablecerClave(correo: String, codigo: String, nuevaClave: String): Result<String> =
        llamadaSegura { api.restablecerClave(RestablecerClaveRequest(correo.trim(), codigo.trim(), nuevaClave)) }
            .map { it.mensaje ?: MENSAJE_CLAVE_RESTABLECIDA }

    companion object {
        const val MENSAJE_CODIGO_ENVIADO = "Si el correo está registrado, se generó un código de recuperación"
        const val MENSAJE_CLAVE_RESTABLECIDA = "Contraseña actualizada. Ya puedes iniciar sesión"
    }
}
