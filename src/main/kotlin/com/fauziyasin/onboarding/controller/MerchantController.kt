package com.fauziyasin.onboarding.controller

import com.fauziyasin.onboarding.model.OnboardingRequest
import com.fauziyasin.onboarding.model.OnboardingResponse
import com.fauziyasin.onboarding.service.IMerchantOnboardingService
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MerchantController(
    private val onboardingService: IMerchantOnboardingService
) {

    fun onboardMerchantPartner(
        merchantName: String,
        email: String,
        businessType: String,
        country: String = "MY"
    ): OnboardingResponse = runBlocking {
        onboardingService.registerMerchant(
            OnboardingRequest(
                merchantName = merchantName,
                email = email,
                businessType = businessType,
                country = country
            )
        )
    }

    fun checkMerchantStatus(merchantId: String): String = runBlocking {
        val merchant = onboardingService.getMerchantStatus(merchantId)
        if (merchant != null) {
            "Merchant: ${merchant.merchantName} (${merchant.email}) - Status: ${merchant.status}"
        } else {
            "Merchant not found"
        }
    }

    fun approveMerchantPartner(merchantId: String): OnboardingResponse = runBlocking {
        onboardingService.approveMerchant(merchantId)
    }

    fun suspendMerchantPartner(merchantId: String): OnboardingResponse = runBlocking {
        onboardingService.suspendMerchant(merchantId)
    }
}
