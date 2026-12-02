package com.rinconsur.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rinconsur.app.repository.PostRepository
import com.rinconsur.app.repository.models.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PostViewModel(
    private val repository: PostRepository = PostRepository()
) : ViewModel() {

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        cargarPosts()
    }

    fun cargarPosts() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _posts.value = repository.getPosts().take(15)
            } catch (e: Exception) {
                _error.value = "Error al cargar: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun crearPost(titulo: String, cuerpo: String) {
        viewModelScope.launch {
            try {
                val nuevo = Post(userId = 1, id = 0, title = titulo, body = cuerpo)
                val creado = repository.createPost(nuevo)
                _posts.value = listOf(creado) + _posts.value
            } catch (e: Exception) {
                _error.value = "Error al crear: ${e.message}"
            }
        }
    }

    fun actualizarPost(id: Int, titulo: String, cuerpo: String) {
        viewModelScope.launch {
            try {
                val actualizado = Post(userId = 1, id = id, title = titulo, body = cuerpo)
                repository.updatePost(id, actualizado)
                _posts.value = _posts.value.map { if (it.id == id) actualizado else it }
            } catch (e: Exception) {
                _error.value = "Error al actualizar: ${e.message}"
            }
        }
    }

    fun eliminarPost(id: Int) {
        viewModelScope.launch {
            try {
                repository.deletePost(id)
                _posts.value = _posts.value.filterNot { it.id == id }
            } catch (e: Exception) {
                _error.value = "Error al eliminar: ${e.message}"
            }
        }
    }
}
