package com.rinconsur.app.repository.models

data class Post(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)
