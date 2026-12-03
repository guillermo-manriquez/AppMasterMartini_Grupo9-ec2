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
    /** Claves "postId-comentarioId" de las respuestas con "me gusta". */
    val comentariosLikeadosIds: Set<String> = emptySet()
)

/**
 * Foro de Comunidad: publicaciones, likes, reposts, guardados, comentarios
 * e hilos de consulta vinculados a recetas de Descubre.
 *
 * No conoce la sesión: quien llama pasa el autor y su [Rol]; cada acción revisa el permiso
 * (aunque la pantalla ya oculte el botón) y no hace nada si el rol no lo permite.
 */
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

    /**
     * Si la receta ya tiene un hilo de consulta en Comunidad, devuelve su ID.
     * Si no existe aún, abre un hilo limpio de consulta técnica vinculado a esa receta.
     */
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

    /** Devuelve false si el rol no puede comentar o el texto está vacío. */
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

    /** Comenta en el hilo de la receta (lo crea si no existe). Un invitado no abre hilos vacíos. */
    fun agregarComentarioAReceta(receta: RecetaOficial, texto: String, autor: String, rol: Rol): Boolean {
        if (!rol.puedeComentar || texto.isBlank()) return false
        return agregarComentario(obtenerOCrearHiloDeReceta(receta), texto, autor, rol)
    }

    /** Moderación: borra un comentario de cualquier usuario. Devuelve false si el rol no modera. */
    fun eliminarComentario(postId: Int, comentarioId: Int, rol: Rol): Boolean {
        if (!rol.puedeEliminarComentariosAjenos) return false
        _uiState.update { estado ->
            estado.copy(publicaciones = estado.publicaciones.map { post ->
                if (post.id != postId) post
                // También se van las respuestas a ese comentario, para no dejarlas colgando
                else post.copy(comentarios = post.comentarios.filterNot {
                    it.id == comentarioId || it.parentComentarioId == comentarioId
                })
            })
        }
        return true
    }

    /** Borra una publicación propia, o una ajena si el rol modera. */
    fun eliminarPublicacion(postId: Int, rol: Rol): Boolean {
        val post = obtenerPostPorId(postId) ?: return false
        val permitido = (post.esPropiaUsuario && rol.puedePublicar) || rol.puedeModerar
        if (!permitido) return false
        _uiState.update { it.copy(publicaciones = it.publicaciones.filterNot { p -> p.id == postId }) }
        return true
    }

    /**
     * Publica una consulta técnica, dato de oficio o foto de "Así me quedó" en el foro.
     * Devuelve el ID de la nueva publicación, o null si el rol no puede publicar.
     */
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

    /** Marca como propias las publicaciones cuyo autor es el usuario activo ("" = nadie). */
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
