package com.example.pixawall.data

import retrofit2.http.GET
import retrofit2.http.Query

interface PixabayApi {
    @GET("api/")
    suspend fun search(
        @Query("q") query: String,
        @Query("image_type") imageType: String,
        @Query("per_page") perPage: Int
    ): SearchResponse

    @GET("api/")
    suspend fun getById(@Query("id") id: Long): SearchResponse
}