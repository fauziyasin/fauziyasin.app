package com.fauziyasin.onboarding.main

import com.fauziyasin.onboarding.controller.MerchantController
import com.fauziyasin.onboarding.service.MconnectApiClient
import com.fauziyasin.onboarding.service.MerchantOnboardingService

fun main() {
    println("=== mConnect Merchant Onboarding System ===")
    println()

    // Initialize services
    val apiClient = MconnectApiClient(
        bearerToken = "your-bearer-token-here"
    )
    val onboardingService = MerchantOnboardingService(apiClient)
    val controller = MerchantController(onboardingService)

    // Onboard Rytbank partner
    println("Onboarding merchant partner: rytbank@mail.com")
    println("-".repeat(50))

    val onboardingResult = controller.onboardMerchantPartner(
        merchantName = "Rytbank Financial Services",
        email = "rytbank@mail.com",
        businessType = "Financial Services",
        country = "MY"
    )

    println("Onboarding Result:")
    println("  Success: ${onboardingResult.success}")
    println("  Merchant ID: ${onboardingResult.merchantId}")
    println("  API Key: ${onboardingResult.apiKey}")
    println("  Status: ${onboardingResult.status}")
    println("  Message: ${onboardingResult.message}")
    println()

    if (onboardingResult.success && onboardingResult.merchantId != null) {
        val merchantId = onboardingResult.merchantId

        // Check merchant status
        println("Checking merchant status...")
        println("-".repeat(50))
        val statusCheck = controller.checkMerchantStatus(merchantId)
        println(statusCheck)
        println()

        // Approve merchant
        println("Approving merchant partner...")
        println("-".repeat(50))
        val approvalResult = controller.approveMerchantPartner(merchantId)
        println("Approval Result:")
        println("  Success: ${approvalResult.success}")
        println("  Status: ${approvalResult.status}")
        println("  Message: ${approvalResult.message}")
        println()

        // Final status check
        println("Final merchant status:")
        println("-".repeat(50))
        val finalStatus = controller.checkMerchantStatus(merchantId)
        println(finalStatus)
    }
}
