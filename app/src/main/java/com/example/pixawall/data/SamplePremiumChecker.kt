package com.example.pixawall.data

import com.example.pixawall.domain.model.DemoAccount
import com.example.pixawall.domain.model.PremiumChecker
import javax.inject.Inject

class SamplePremiumChecker @Inject constructor() : PremiumChecker {
    override suspend fun isPremium(account: DemoAccount): Boolean {
        return account == DemoAccount.PREMIUM
    }
}
