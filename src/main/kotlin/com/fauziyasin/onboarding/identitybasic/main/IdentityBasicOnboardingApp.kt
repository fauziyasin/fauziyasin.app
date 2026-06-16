package com.fauziyasin.onboarding.identitybasic.main

import com.fauziyasin.onboarding.identitybasic.controller.IdentityBasicMerchantController
import com.fauziyasin.onboarding.identitybasic.service.IdentityBasicApiClient
import com.fauziyasin.onboarding.identitybasic.service.IdentityBasicOnboardingService
import com.fauziyasin.onboarding.identitybasic.service.KYCVerificationService
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

fun main() {
    println("=== IdentityBasic Merchant Onboarding System ===")
    println()

    // Initialize services
    val apiClient = IdentityBasicApiClient(
        bearerToken = "your-bearer-token-here"
    )
    val kycService = KYCVerificationService()
    val onboardingService = IdentityBasicOnboardingService(apiClient, kycService)
    val controller = IdentityBasicMerchantController(onboardingService)

    // Onboard IdentityBasic partner
    println("Onboarding merchant partner: identitybasic@gmail.com")
    println("-".repeat(70))

    val onboardingResult = controller.onboardIdentityBasicPartner(
        merchantName = "IdentityBasic Services",
        email = "identitybasic@gmail.com",
        businessType = "Identity Verification & KYC Services",
        country = "MY"
    )

    println("\nOnboarding Result:")
    println("  Success: ${onboardingResult.success}")
    println("  Merchant ID: ${onboardingResult.merchantId}")
    println("  API Key: ${onboardingResult.apiKey}")
    println("  Status: ${onboardingResult.status}")
    println("  KYC Status: ${onboardingResult.kycStatus}")
    println("  Message: ${onboardingResult.message}")
    println()

    if (onboardingResult.success && onboardingResult.merchantId != null) {
        val merchantId = onboardingResult.merchantId

        // Check merchant status
        println("Checking merchant status...")
        println("-".repeat(70))
        val statusCheck = controller.checkMerchantStatus(merchantId)
        println(statusCheck)
        println()

        // Perform KYC verification
        println("Performing KYC verification...")
        println("-".repeat(70))
        val expirationDate = LocalDateTime.now().plusYears(5)
        val kycResult = controller.verifyIdentityBasicKYC(
            merchantId = merchantId,
            documentType = "NRIC",
            documentNumber = "123456789012",
            expirationDate = expirationDate
        )

        println("KYC Verification Result:")
        println("  Success: ${kycResult.success}")
        println("  Merchant ID: ${kycResult.merchantId}")
        println("  KYC Status: ${kycResult.kycStatus}")
        println("  Verification ID: ${kycResult.verificationId}")
        println("  Message: ${kycResult.message}")
        println()

        if (kycResult.success) {
            // Approve merchant after KYC verification
            println("Approving merchant partner...")
            println("-".repeat(70))
            val approvalResult = controller.approveMerchantPartner(merchantId)
            println("Approval Result:")
            println("  Success: ${approvalResult.success}")
            println("  Status: ${approvalResult.status}")
            println("  Message: ${approvalResult.message}")
            println()

            // Final status check
            println("Final merchant status:")
            println("-".repeat(70))
            val finalStatus = controller.checkMerchantStatus(merchantId)
            println(finalStatus)
        } else {
            // Reject merchant if KYC fails
            println("Rejecting merchant due to KYC failure...")
            println("-".repeat(70))
            val rejectionResult = controller.rejectMerchantPartner(
                merchantId,
                "KYC verification failed: ${kycResult.message}"
            )
            println("Rejection Result:")
            println("  Success: ${rejectionResult.success}")
            println("  Status: ${rejectionResult.status}")
            println("  Message: ${rejectionResult.message}")
        }
    }
}
