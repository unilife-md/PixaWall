package com.example.pixawall.domain.model

interface ImageRepository {
    suspend fun search(query: String): List<PixabayImage>
    suspend fun getById(id: Long): PixabayImage?
}