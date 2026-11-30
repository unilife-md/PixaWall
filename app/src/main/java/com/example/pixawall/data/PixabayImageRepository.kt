package com.example.pixawall.data

import com.example.pixawall.domain.model.PixabayImage

class PixabayImageRepository(private val api: PixabayApi) {

    suspend fun search(query: String): List<PixabayImage> =
        api.search(query, imageType = "photo", perPage = 30).hits

    suspend fun getById(id: Long): PixabayImage? =
        api.getById(id).hits.firstOrNull()
}