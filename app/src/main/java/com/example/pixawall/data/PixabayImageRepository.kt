package com.example.pixawall.data

import com.example.pixawall.domain.model.ImageRepository
import javax.inject.Inject

class PixabayImageRepository @Inject constructor(private val api: PixabayApi) : ImageRepository {
    override suspend fun search(query: String) =
        api.search(query, imageType = "photo", perPage = 30).hits
    override suspend fun getById(id: Long) =
        api.getById(id).hits.firstOrNull()
}