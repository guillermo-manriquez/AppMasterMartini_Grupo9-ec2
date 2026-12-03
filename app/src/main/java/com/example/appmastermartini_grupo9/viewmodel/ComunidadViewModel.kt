package com.example.appmastermartini_grupo9.viewmodel

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.lifecycle.ViewModel
import com.example.appmastermartini_grupo9.model.ComentarioComunidad
import com.example.appmastermartini_grupo9.model.PublicacionComunidad
import com.example.appmastermartini_grupo9.model.RecetaOficial
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.repository.ComunidadRepository
import com.example.appmastermartini_grupo9.repository.ComunidadRepositoryLocal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ComunidadUiState(
    val publicaciones: List<PublicacionComunidad> = emptyList(),
    val postsLikeadosIds: Set<Int> = emptySet(),
    val postsGuardadosIds: Set<Int> = emptySet(),
    val postsRepostedIds: Set<Int> = emptySet(),
    val comentariosLikeadosIds: Set<String> = emptySet()
)

class ComunidadViewModel(
    repository: ComunidadRepository = ComunidadRepositoryLocal()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ComunidadUiState(
            publicaciones = repository.obtenerPublicacionesIniciales(),
            postsLikeadosIds = repository.obtenerLikesIniciales(),
            postsRepostedIds = repository.obtenerRepostsIniciales(),
            comentariosLikeadosIds = repository.obtenerLikesComentariosIniciales()
        )
    )
    val uiState: StateFlow<ComunidadUiState> = _uiState.asStateFlow()

    fun toggleLikePost(postId: Int) {
        _uiState.update { it.copy(postsLikeadosIds = it.postsLikeadosIds.alternar(postId)) }
    }

    fun toggleRepostPost(postId: Int) {
        _uiState.update { it.copy(postsRepostedIds = it.postsRepostedIds.alternar(postId)) }
    }

    fun toggleGuardarPost(postId: Int) {
        _uiState.update { it.copy(postsGuardadosIds = it.postsGuardadosIds.alternar(postId)) }
    }

    fun toggleLikeComentario(postId: Int, comentarioId: Int) {
        _uiState.update { it.copy(comentariosLikeadosIds = it.comentariosLikeadosIds.alternar("$postId-$comentarioId")) }
    }

    fun obtenerPostPorId(postId: Int): PublicacionComunidad? =
        _uiState.value.publicaciones.find { it.id == postId }

    fun obtenerHiloDeRecetaOficial(recetaId: Int): PublicacionComunidad? =
        _uiState.value.publicaciones.find { it.recetaOficialId == recetaId }

    fun obtenerOCrearHiloDeReceta(receta: RecetaOficial): Int {
        obtenerHiloDeRecetaOficial(receta.id)?.let { return it.id }

        val nuevoId = siguienteId()
        val nuevoHilo = PublicacionComunidad(
            id = nuevoId,
            tipoPublicacion = "Comunidad",
            autor = "Mesa Técnica Master Martini",
            rolAutor = "Hilo de consultas y resultados",
            esOficialMartini = true,
            esPropiaUsuario = false,
            haceCuanto = "Hilo abierto",
            titulo = "Consultas y resultados: ${receta.titulo}",
            descripcion = "Comparte cómo te quedó esta preparación o deja tus dudas sobre temperaturas, batido y rendimiento.",
            productosUtilizados = emptyList(),
            imagenRes = 0,
            likesBase = 8,
            repostsBase = 2,
            recetaOficialId = receta.id,
            comentarios = emptyList()
        )
        _uiState.update { it.copy(publicaciones = listOf(nuevoHilo) + it.publicaciones) }
        return nuevoId
    }

    fun agregarComentario(
        postId: Int,
        texto: String,
        autor: String,
        rol: Rol,
        parentComentarioId: Int? = null
    ): Boolean {
        val limpio = texto.trim()
        if (limpio.isEmpty() || !rol.puedeComentar) return false
        _uiState.update { estado ->
            estado.copy(publicaciones = estado.publicaciones.map { post ->
                if (post.id == postId) {
                    val nuevoComentario = ComentarioComunidad(
                        id = (post.comentarios.maxOfOrNull { it.id } ?: 0) + 1,
                        autor = autor,
                        haceCuanto = "Ahora",
                        texto = limpio,
                        esOficialMartini = false,
                        parentComentarioId = parentComentarioId
                    )
                    post.copy(comentarios = post.comentarios + nuevoComentario)
                } else {
                    post
                }
            })
        }
        return true
    }

    fun agregarComentarioAReceta(receta: RecetaOficial, texto: String, autor: String, rol: Rol): Boolean {
        if (!rol.puedeComentar || texto.isBlank()) return false
        return agregarComentario(obtenerOCrearHiloDeReceta(receta), texto, autor, rol)
    }

    fun eliminarComentario(postId: Int, comentarioId: Int, rol: Rol): Boolean {
        if (!rol.puedeEliminarComentariosAjenos) return false
        _uiState.update { estado ->
            estado.copy(publicaciones = estado.publicaciones.map { post ->
                if (post.id != postId) post
                else post.copy(comentarios = post.comentarios.filterNot {
                    it.id == comentarioId || it.parentComentarioId == comentarioId
                })
            })
        }
        return true
    }

    fun eliminarPublicacion(postId: Int, rol: Rol): Boolean {
        val post = obtenerPostPorId(postId) ?: return false
        val permitido = (post.esPropiaUsuario && rol.puedePublicar) || rol.puedeModerar
        if (!permitido) return false
        _uiState.update { it.copy(publicaciones = it.publicaciones.filterNot { p -> p.id == postId }) }
        return true
    }

    fun publicarEnForoComunidad(
        tipoPublicacion: String,
        titulo: String,
        descripcion: String,
        productosSeleccionados: List<String>,
        recetaAsociadaId: Int?,
        imagenUri: Uri?,
        @DrawableRes imagenRes: Int,
        autor: String,
        rolAutor: String,
        rol: Rol
    ): Int? {
        if (!rol.puedePublicar) return null
        val nuevoId = siguienteId()
        val nuevaPublicacion = PublicacionComunidad(
            id = nuevoId,
            tipoPublicacion = tipoPublicacion,
            autor = autor,
            rolAutor = rolAutor,
            esOficialMartini = false,
            esPropiaUsuario = true,
            haceCuanto = "Ahora",
            titulo = titulo.trim(),
            descripcion = descripcion.trim(),
            productosUtilizados = productosSeleccionados,
            imagenRes = imagenRes,
            imagenUri = imagenUri,
            likesBase = 1,
            recetaOficialId = recetaAsociadaId,
            comentarios = emptyList()
        )
        _uiState.update { it.copy(publicaciones = listOf(nuevaPublicacion) + it.publicaciones) }
        return nuevoId
    }

    fun sincronizarConUsuario(nombreActual: String) {
        _uiState.update { estado ->
            estado.copy(publicaciones = estado.publicaciones.map { post ->
                val esMio = nombreActual.isNotBlank() && post.autor.equals(nombreActual, ignoreCase = true)
                post.copy(esPropiaUsuario = esMio)
            })
        }
    }

    private fun siguienteId(): Int = (_uiState.value.publicaciones.maxOfOrNull { it.id } ?: 300) + 1

    private fun <T> Set<T>.alternar(valor: T): Set<T> = if (valor in this) this - valor else this + valor
}
