package com.example.pixawall.data

import com.example.pixawall.domain.model.ImageRepository
import com.example.pixawall.domain.model.PixabayImage
import javax.inject.Inject

class FakeImageRepository @Inject constructor() : ImageRepository {

    var images: List<PixabayImage> = emptyList()
    var error: Throwable? = null

    override suspend fun search(query: String): List<PixabayImage> {
        error?.let { throw it }
        return images
    }

    override suspend fun getById(id: Long): PixabayImage? {
        error?.let { throw it }
        return images.firstOrNull { it.id == id }
    }
}