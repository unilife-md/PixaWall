package com.example.pixawall.di

import com.example.pixawall.data.PixabayImageRepository
import com.example.pixawall.domain.model.ImageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindImageRepository(impl: PixabayImageRepository): ImageRepository
}