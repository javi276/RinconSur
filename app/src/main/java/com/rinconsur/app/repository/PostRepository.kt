package com.rinconsur.app.repository

import com.rinconsur.app.repository.models.Post
import com.rinconsur.app.repository.remote.ApiService
import com.rinconsur.app.repository.remote.RetrofitInstance

class PostRepository(private val api: ApiService = RetrofitInstance.api) {

    suspend fun getPosts(): List<Post> = api.getPosts()
    suspend fun createPost(post: Post): Post = api.createPost(post)
    suspend fun updatePost(id: Int, post: Post): Post = api.updatePost(id, post)
    suspend fun deletePost(id: Int) = api.deletePost(id)
}
