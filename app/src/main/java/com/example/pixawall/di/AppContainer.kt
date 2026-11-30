package com.example.pixawall.di

import com.example.pixawall.data.PixabayApi
import com.example.pixawall.data.PixabayImageRepository
import com.example.pixawall.domain.model.ImageRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class AppContainer {
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val url = chain.request().url.newBuilder()
                .addQueryParameter("key", API_KEY).build()
            chain.proceed(chain.request().newBuilder().url(url).build())
        }.build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://pixabay.com/")
        .client(okHttpClient)
        .addConverterFactory(
            MoshiConverterFactory.create(
            Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()))
        .build()

    private val api: PixabayApi = retrofit.create(PixabayApi::class.java)
    val imageRepository: ImageRepository = PixabayImageRepository(api)
    private companion object { const val API_KEY = "58910208-c402783fb741f112c0c7f16f9" }
}