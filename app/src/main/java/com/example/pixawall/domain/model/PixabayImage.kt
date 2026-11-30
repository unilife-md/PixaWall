package com.example.pixawall.domain.model

data class PixabayImage(
    val id: Long,
    val tags: String,
    val webformatURL: String,
    val largeImageURL: String,
    val user: String,
    val likes: Int
)