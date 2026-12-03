package com.example.pixawall.di

import com.example.pixawall.data.RemotePremiumChecker
import com.example.pixawall.data.SamplePremiumChecker
import com.example.pixawall.domain.model.PremiumChecker
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class PremiumModule {
    @Binds
    abstract fun bindPremiumChecker(implementation: RemotePremiumChecker): PremiumChecker
}
