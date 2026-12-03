package com.example.pixawall.data
import com.example.pixawall.domain.model.DemoAccount
import com.example.pixawall.domain.model.PremiumChecker
import javax.inject.Inject

class RemotePremiumChecker @Inject constructor(
    private val api: MockPremiumApi
) : PremiumChecker {

    override suspend fun isPremium(
        account: DemoAccount
    ): Boolean {

        return api.checkPremium(account)
    }
}