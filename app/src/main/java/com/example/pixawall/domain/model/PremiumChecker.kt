package com.example.pixawall.domain.model

enum class DemoAccount {
    FREE,
    PREMIUM
}

interface PremiumChecker {
    suspend fun isPremium(account: DemoAccount): Boolean
}
