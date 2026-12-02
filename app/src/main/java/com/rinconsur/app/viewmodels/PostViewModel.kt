package com.rinconsur.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rinconsur.app.repository.PostRepository
import com.rinconsur.app.repository.models.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostUiState(
    val cargando: Boolean = false,
    val posts: List<Post> = emptyList(),
    val error: String? = null,
    val mensaje: String? = null
)

data class PostFormUiState(
    val visible: Boolean = false,
    val id: Int = 0,
    val titulo: String = "",
    val cuerpo: String = "",
    val tituloError: String? = null,
    val cuerpoError: String? = null,
    val enviando: Boolean = false
)

class PostViewModel(
    private val repository: PostRepository = PostRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostUiState())
    val uiState: StateFlow<PostUiState> = _uiState.asStateFlow()

    private val _form = MutableStateFlow(PostFormUiState())
    val form: StateFlow<PostFormUiState> = _form.asStateFlow()

    val posts: StateFlow<List<Post>> = _uiState
        .map { it.posts }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val isLoading: StateFlow<Boolean> = _uiState
        .map { it.cargando }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val error: StateFlow<String?> = _uiState
        .map { it.error }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        fetchPosts()
    }

    fun cargarPosts() = fetchPosts()

    fun fetchPosts() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val lista = repository.getPosts().take(15)
                _uiState.update { it.copy(cargando = false, posts = lista) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(cargando = false, error = "No se pudo conectar con la API: ${e.message}")
                }
            }
        }
    }

    fun abrirNuevo() {
        _form.value = PostFormUiState(visible = true)
    }

    fun abrirEditar(post: Post) {
        _form.value = PostFormUiState(
            visible = true,
            id = post.id,
            titulo = post.title,
            cuerpo = post.body
        )
    }

    fun cerrarFormulario() {
        _form.value = PostFormUiState(visible = false)
    }

    fun onTitulo(valor: String) {
        _form.update { it.copy(titulo = valor, tituloError = validarTituloLocal(valor)) }
    }

    fun onCuerpo(valor: String) {
        _form.update { it.copy(cuerpo = valor, cuerpoError = validarCuerpoLocal(valor)) }
    }

    fun guardar(): Boolean {
        val actual = _form.value
        val errTitulo = validarTituloLocal(actual.titulo)
        val errCuerpo = validarCuerpoLocal(actual.cuerpo)

        if (errTitulo != null || errCuerpo != null) {
            _form.update { it.copy(tituloError = errTitulo, cuerpoError = errCuerpo) }
            return false
        }

        viewModelScope.launch {
            _form.update { it.copy(enviando = true) }
            try {
                if (actual.id == 0) {
                    val nuevo = Post(userId = 1, id = 0, title = actual.titulo.trim(), body = actual.cuerpo.trim())
                    val creado = repository.createPost(nuevo)
                    _uiState.update {
                        it.copy(
                            posts = listOf(creado) + it.posts,
                            mensaje = "Comunicado publicado"
                        )
                    }
                } else {
                    val editado = Post(userId = 1, id = actual.id, title = actual.titulo.trim(), body = actual.cuerpo.trim())
                    repository.updatePost(actual.id, editado)
                    _uiState.update {
                        it.copy(
                            posts = it.posts.map { p -> if (p.id == actual.id) editado else p },
                            mensaje = "Comunicado #${actual.id} actualizado"
                        )
                    }
                }
                cerrarFormulario()
            } catch (e: Exception) {
                _form.update { it.copy(enviando = false) }
                _uiState.update { it.copy(mensaje = "Error al guardar: ${e.message}") }
            }
        }
        return true
    }

    fun crearPost(titulo: String, cuerpo: String) {
        viewModelScope.launch {
            try {
                val nuevo = Post(userId = 1, id = 0, title = titulo, body = cuerpo)
                val creado = repository.createPost(nuevo)
                _uiState.update { it.copy(posts = listOf(creado) + it.posts) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al crear: ${e.message}") }
            }
        }
    }

    fun actualizarPost(id: Int, titulo: String, cuerpo: String) {
        viewModelScope.launch {
            try {
                val actualizado = Post(userId = 1, id = id, title = titulo, body = cuerpo)
                repository.updatePost(id, actualizado)
                _uiState.update {
                    it.copy(posts = it.posts.map { p -> if (p.id == id) actualizado else p })
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al actualizar: ${e.message}") }
            }
        }
    }

    fun eliminar(post: Post) = eliminarPost(post.id)

    fun eliminarPost(id: Int) {
        viewModelScope.launch {
            try {
                repository.deletePost(id)
                _uiState.update {
                    it.copy(
                        posts = it.posts.filterNot { p -> p.id == id },
                        mensaje = "Comunicado #$id eliminado"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "Error al eliminar: ${e.message}",
                        mensaje = "Error al eliminar: ${e.message}"
                    )
                }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }

    private fun validarTituloLocal(titulo: String): String? =
        if (titulo.trim().length < 3) "El título debe tener al menos 3 caracteres" else null

    private fun validarCuerpoLocal(cuerpo: String): String? =
        if (cuerpo.trim().length < 5) "El mensaje debe tener al menos 5 caracteres" else null
}