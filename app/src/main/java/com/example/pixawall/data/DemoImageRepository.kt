package com.example.pixawall.data

import com.example.pixawall.domain.model.ImageRepository
import com.example.pixawall.domain.model.PixabayImage
import javax.inject.Inject

class DemoImageRepository @Inject constructor() : ImageRepository {
    override suspend fun search(query: String): List<PixabayImage> {
        return emptyList()
    }

    override suspend fun getById(id: Long): PixabayImage? {
        return null
    }
}
