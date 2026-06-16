package com.fauziyasin.onboarding.identitybasic.model

import java.time.LocalDateTime
import java.util.*

data class IdentityBasicMerchant(
    val id: String = UUID.randomUUID().toString(),
    val merchantName: String,
    val email: String,
    val businessType: String,
    val country: String = "MY",
    val status: IdentityBasicMerchantStatus = IdentityBasicMerchantStatus.PENDING_VERIFICATION,
    val apiKey: String? = null,
    val identityVerificationId: String? = null,
    val kycStatus: KYCStatus = KYCStatus.NOT_STARTED,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class IdentityBasicMerchantStatus {
    PENDING_VERIFICATION,
    KYC_PENDING,
    ACTIVE,
    SUSPENDED,
    REJECTED
}

enum class KYCStatus {
    NOT_STARTED,
    IN_PROGRESS,
    VERIFIED,
    REJECTED,
    EXPIRED
}

data class IdentityBasicOnboardingRequest(
    val merchantName: String,
    val email: String,
    val businessType: String,
    val country: String = "MY",
    val contactPerson: String? = null,
    val phoneNumber: String? = null,
    val businessRegistration: String? = null,
    val businessAddress: String? = null,
    val taxId: String? = null
)

data class IdentityBasicOnboardingResponse(
    val success: Boolean,
    val merchantId: String? = null,
    val apiKey: String? = null,
    val message: String,
    val status: IdentityBasicMerchantStatus? = null,
    val kycStatus: KYCStatus? = null,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

data class KYCVerificationRequest(
    val merchantId: String,
    val identityDocument: String,
    val documentType: String, // PASSPORT, NRIC, DRIVER_LICENSE
    val documentNumber: String,
    val expirationDate: LocalDateTime
)

data class KYCVerificationResponse(
    val success: Boolean,
    val merchantId: String,
    val kycStatus: KYCStatus,
    val verificationId: String? = null,
    val message: String,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
