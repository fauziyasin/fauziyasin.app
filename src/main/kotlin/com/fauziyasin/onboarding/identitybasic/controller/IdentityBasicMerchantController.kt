package com.fauziyasin.onboarding.identitybasic.controller

import com.fauziyasin.onboarding.identitybasic.model.*
import com.fauziyasin.onboarding.identitybasic.service.IIdentityBasicOnboardingService
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.LocalDateTime

class IdentityBasicMerchantController(
    private val onboardingService: IIdentityBasicOnboardingService
) {

    fun onboardIdentityBasicPartner(
        merchantName: String,
        email: String,
        businessType: String,
        country: String = "MY"
    ): IdentityBasicOnboardingResponse = runBlocking {
        onboardingService.registerMerchant(
            IdentityBasicOnboardingRequest(
                merchantName = merchantName,
                email = email,
                businessType = businessType,
                country = country
            )
        )
    }

    fun verifyIdentityBasicKYC(
        merchantId: String,
        documentType: String,
        documentNumber: String,
        expirationDate: LocalDateTime
    ): KYCVerificationResponse = runBlocking {
        onboardingService.verifyKYC(
            KYCVerificationRequest(
                merchantId = merchantId,
                identityDocument = "",
                documentType = documentType,
                documentNumber = documentNumber,
                expirationDate = expirationDate
            )
        )
    }

    fun checkMerchantStatus(merchantId: String): String = runBlocking {
        val merchant = onboardingService.getMerchantStatus(merchantId)
        if (merchant != null) {
            """Merchant: ${merchant.merchantName}
            |Email: ${merchant.email}
            |Status: ${merchant.status}
            |KYC Status: ${merchant.kycStatus}
            |Business Type: ${merchant.businessType}
            |Created: ${merchant.createdAt}
            """.trimMargin()
        } else {
            "Merchant not found"
        }
    }

    fun approveMerchantPartner(merchantId: String): IdentityBasicOnboardingResponse = runBlocking {
        onboardingService.approveMerchant(merchantId)
    }

    fun suspendMerchantPartner(merchantId: String): IdentityBasicOnboardingResponse = runBlocking {
        onboardingService.suspendMerchant(merchantId)
    }

    fun rejectMerchantPartner(merchantId: String, reason: String): IdentityBasicOnboardingResponse = runBlocking {
        onboardingService.rejectMerchant(merchantId, reason)
    }
}
