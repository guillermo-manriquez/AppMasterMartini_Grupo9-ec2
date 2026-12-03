package com.example.appmastermartini_grupo9.repository

import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.data.remote.PostresApiService
import com.example.appmastermartini_grupo9.data.remote.UsuarioApiService
import com.example.appmastermartini_grupo9.data.remote.dto.CambioRolRequest
import com.example.appmastermartini_grupo9.data.remote.dto.LoginRequest
import com.example.appmastermartini_grupo9.data.remote.dto.MensajeDto
import com.example.appmastermartini_grupo9.data.remote.dto.RecuperarClaveRequest
import com.example.appmastermartini_grupo9.data.remote.dto.RestablecerClaveRequest
import com.example.appmastermartini_grupo9.data.remote.dto.PostresResponse
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioRequest
import com.example.appmastermartini_grupo9.model.Rol
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class UsuarioRepositoryTest {

    private val api: UsuarioApiService = mockk()
    private val repository = UsuarioRepositoryRemoto(api)
    private val request = UsuarioRequest(nombre = "Ana", correo = "ana@pasteleria.cl", clave = "secreta1")

    @Test
    fun `login correcto devuelve el usuario`() = runTest {
        coEvery { api.login(LoginRequest("ana@pasteleria.cl", "secreta1")) } returns Response.success(TestData.usuario())

        // El correo se envía sin espacios extra
        val resultado = repository.login("  ana@pasteleria.cl ", "secreta1")

        assertEquals("Ana Pastelera", resultado.getOrNull()?.nombre)
    }

    @Test
    fun `login con clave incorrecta devuelve el 401 del backend`() = runTest {
        coEvery { api.login(any()) } returns TestData.errorHttp(401, """{"status":401,"mensaje":"Correo o clave incorrectos"}""")

        assertEquals("Correo o clave incorrectos", repository.login("a@b.cl", "mala").exceptionOrNull()?.message)
    }

    @Test
    fun `registrar con correo repetido devuelve el 409`() = runTest {
        coEvery { api.registrar(request) } returns TestData.errorHttp(409, """{"status":409,"mensaje":"El correo ya está registrado"}""")

        assertEquals("El correo ya está registrado", repository.registrar(request).exceptionOrNull()?.message)
    }

    @Test
    fun `registrar, obtener, actualizar y eliminar exitosos`() = runTest {
        coEvery { api.registrar(request) } returns Response.success(201, TestData.usuario(1))
        coEvery { api.obtenerUsuario(1) } returns Response.success(TestData.usuario(1))
        coEvery { api.actualizar(1, request) } returns Response.success(TestData.usuario(1))
        coEvery { api.eliminar(1) } returns Response.success(204, Unit)

        assertTrue(repository.registrar(request).isSuccess)
        assertTrue(repository.obtenerUsuario(1).isSuccess)
        assertTrue(repository.actualizar(1, request).isSuccess)
        assertTrue(repository.eliminar(1).isSuccess)
        coVerify { api.eliminar(1) }
    }

    // ---------- Roles (M08) ----------

    @Test
    fun `login trae el rol de la cuenta`() = runTest {
        coEvery { api.login(any()) } returns Response.success(TestData.usuario(rol = "ADMIN"))

        assertEquals("ADMIN", repository.login("admin@mastermartini.cl", "Admin2026").getOrNull()?.rol)
    }

    @Test
    fun `listar usuarios y cambiar rol envian la cabecera del admin`() = runTest {
        coEvery { api.listar() } returns Response.success(listOf(TestData.usuario(1), TestData.usuario(2)))
        coEvery { api.cambiarRol(2, 4, CambioRolRequest("CHEF")) } returns Response.success(TestData.usuario(2, rol = "CHEF"))

        assertEquals(2, repository.listarUsuarios().getOrNull()?.size)
        assertEquals("CHEF", repository.cambiarRol(2, Rol.CHEF, solicitanteId = 4).getOrNull()?.rol)
        coVerify { api.cambiarRol(2, 4, CambioRolRequest("CHEF")) }
    }

    @Test
    fun `cambiar rol sin ser admin devuelve el 403 del backend`() = runTest {
        coEvery { api.cambiarRol(any(), any(), any()) } returns
            TestData.errorHttp(403, """{"status":403,"mensaje":"Solo un administrador puede cambiar roles"}""")

        assertEquals(
            "Solo un administrador puede cambiar roles",
            repository.cambiarRol(2, Rol.ADMIN, solicitanteId = 1).exceptionOrNull()?.message
        )
    }

    // ---------- Recuperación de contraseña (M09) ----------

    @Test
    fun `solicitarRecuperacion envia el correo limpio y devuelve el mensaje del 202`() = runTest {
        coEvery { api.recuperarClave(RecuperarClaveRequest("demo@mastermartini.cl")) } returns
            Response.success(202, MensajeDto("Si el correo está registrado, se generó un código"))

        val resultado = repository.solicitarRecuperacion(" demo@mastermartini.cl ")

        assertEquals("Si el correo está registrado, se generó un código", resultado.getOrNull())
    }

    @Test
    fun `restablecerClave correcto devuelve el mensaje`() = runTest {
        coEvery { api.restablecerClave(RestablecerClaveRequest("demo@mastermartini.cl", "482913", "Nueva2026")) } returns
            Response.success(MensajeDto(null))

        val resultado = repository.restablecerClave("demo@mastermartini.cl ", " 482913", "Nueva2026")

        assertEquals(UsuarioRepositoryRemoto.MENSAJE_CLAVE_RESTABLECIDA, resultado.getOrNull())
    }

    @Test
    fun `restablecerClave con codigo invalido devuelve el 400 del backend`() = runTest {
        coEvery { api.restablecerClave(any()) } returns TestData.errorHttp(
            400,
            """{"status":400,"mensaje":"Error de validación","errores":{"codigo":"El código es incorrecto o ya expiró. Pide uno nuevo"}}"""
        )

        val resultado = repository.restablecerClave("demo@mastermartini.cl", "000000", "Nueva2026")

        assertEquals("El código es incorrecto o ya expiró. Pide uno nuevo", resultado.exceptionOrNull()?.message)
    }
}

/** API externa TheMealDB simulada con MockK. */
class PostresRepositoryTest {

    private val api: PostresApiService = mockk()
    private val repository = PostresRepositoryRemoto(api)

    @Test
    fun `obtenerPostres pide la categoria Dessert y devuelve la lista`() = runTest {
        coEvery { api.listarPorCategoria("Dessert") } returns
            Response.success(PostresResponse(listOf(TestData.postre("1"), TestData.postre("2"))))

        val resultado = repository.obtenerPostres()

        assertEquals(2, resultado.getOrNull()?.size)
        coVerify { api.listarPorCategoria("Dessert") }
    }

    @Test
    fun `si TheMealDB responde meals null se devuelve lista vacia`() = runTest {
        coEvery { api.listarPorCategoria(any()) } returns Response.success(PostresResponse(null))

        assertEquals(emptyList<Any>(), repository.obtenerPostres().getOrNull())
    }

    @Test
    fun `obtenerDetalle devuelve el primer resultado`() = runTest {
        coEvery { api.obtenerDetalle("52768") } returns Response.success(PostresResponse(listOf(TestData.postre())))

        assertEquals("Apple Frangipan Tart", repository.obtenerDetalle("52768").getOrNull()?.strMeal)
    }

    @Test
    fun `obtenerDetalle sin resultados falla`() = runTest {
        coEvery { api.obtenerDetalle(any()) } returns Response.success(PostresResponse(null))

        assertEquals("No se encontró el postre", repository.obtenerDetalle("0").exceptionOrNull()?.message)
    }
}
