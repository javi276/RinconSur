package com.rinconsur.app

import com.rinconsur.app.repository.PostRepository
import com.rinconsur.app.repository.models.Post
import com.rinconsur.app.repository.remote.ApiService
import com.rinconsur.app.viewmodels.PostViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ComunicadosApiTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeApiService : ApiService {
        val fakePosts = mutableListOf(
            Post(userId = 1, id = 1, title = "Aviso inicial", body = "Bienvenidos a Rincón Sur")
        )

        override suspend fun getPosts(): List<Post> = fakePosts.toList()
        override suspend fun createPost(post: Post): Post {
            val created = post.copy(id = fakePosts.size + 1)
            fakePosts.add(0, created)
            return created
        }
        override suspend fun updatePost(id: Int, post: Post): Post = post
        override suspend fun deletePost(id: Int) {
            fakePosts.removeAll { it.id == id }
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargarYCrearComunicado_actualizaEstadoEnViewModel() = runTest {
        val repository = PostRepository(FakeApiService())
        val viewModel = PostViewModel(repository)
        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertEquals(1, viewModel.posts.value.size)

        viewModel.crearPost("Turno tarde", "Apertura de caja a las 14:00")
        advanceUntilIdle()
        assertEquals(2, viewModel.posts.value.size)
    }
}
