package com.example.pixawall.data
import com.example.pixawall.domain.model.DemoAccount
import kotlinx.coroutines.delay
import javax.inject.Inject

class MockPremiumApi @Inject constructor() {

    private val mockResponses = mapOf(
        DemoAccount.FREE to false,
        DemoAccount.PREMIUM to true
    )

    suspend fun checkPremium(
        account: DemoAccount
    ): Boolean {

        // Mô phỏng độ trễ khi gọi API
        delay(500)

        // Mô phỏng phản hồi từ server
        return mockResponses[account] ?: false
    }
}