package com.fauziyasin.onboarding.model

import java.time.LocalDateTime
import java.util.*

data class MerchantPartner(
    val id: String = UUID.randomUUID().toString(),
    val merchantName: String,
    val email: String,
    val businessType: String,
    val country: String = "MY",
    val status: MerchantStatus = MerchantStatus.PENDING_VERIFICATION,
    val apiKey: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class MerchantStatus {
    PENDING_VERIFICATION,
    ACTIVE,
    SUSPENDED
}

data class OnboardingRequest(
    val merchantName: String,
    val email: String,
    val businessType: String,
    val country: String = "MY",
    val contactPerson: String? = null,
    val phoneNumber: String? = null,
    val businessRegistration: String? = null
)

data class OnboardingResponse(
    val success: Boolean,
    val merchantId: String? = null,
    val apiKey: String? = null,
    val message: String,
    val status: MerchantStatus? = null,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
