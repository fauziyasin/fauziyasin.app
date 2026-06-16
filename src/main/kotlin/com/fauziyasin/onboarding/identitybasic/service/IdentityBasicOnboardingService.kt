package com.fauziyasin.onboarding.identitybasic.service

import com.fauziyasin.onboarding.identitybasic.model.*
import kotlinx.coroutines.*
import java.util.*

interface IIdentityBasicOnboardingService {
    suspend fun registerMerchant(request: IdentityBasicOnboardingRequest): IdentityBasicOnboardingResponse
    suspend fun getMerchantStatus(merchantId: String): IdentityBasicMerchant?
    suspend fun verifyKYC(request: KYCVerificationRequest): KYCVerificationResponse
    suspend fun approveMerchant(merchantId: String): IdentityBasicOnboardingResponse
    suspend fun suspendMerchant(merchantId: String): IdentityBasicOnboardingResponse
    suspend fun rejectMerchant(merchantId: String, reason: String): IdentityBasicOnboardingResponse
}

class IdentityBasicOnboardingService(
    private val mconnectApiClient: IIdentityBasicApiClient,
    private val kycVerificationService: IKYCVerificationService
) : IIdentityBasicOnboardingService {

    private val merchants = mutableMapOf<String, IdentityBasicMerchant>()
    private val kycVerifications = mutableMapOf<String, KYCVerificationResponse>()

    override suspend fun registerMerchant(request: IdentityBasicOnboardingRequest): IdentityBasicOnboardingResponse = withContext(Dispatchers.IO) {
        return@withContext try {
            // Validate merchant data
            validateMerchantData(request)

            // Register with mConnect API
            val apiResponse = mconnectApiClient.registerMerchant(
                merchantName = request.merchantName,
                email = request.email,
                businessType = request.businessType,
                country = request.country
            )

            if (apiResponse.isSuccessful) {
                val merchant = IdentityBasicMerchant(
                    merchantName = request.merchantName,
                    email = request.email,
                    businessType = request.businessType,
                    country = request.country,
                    status = IdentityBasicMerchantStatus.KYC_PENDING,
                    kycStatus = KYCStatus.NOT_STARTED
                )

                // Store merchant locally
                merchants[merchant.id] = merchant

                // Generate API key
                val apiKey = generateApiKey(merchant.email)

                IdentityBasicOnboardingResponse(
                    success = true,
                    merchantId = merchant.id,
                    apiKey = apiKey,
                    message = "Merchant registration initiated. KYC verification required.",
                    status = IdentityBasicMerchantStatus.KYC_PENDING,
                    kycStatus = KYCStatus.NOT_STARTED
                )
            } else {
                IdentityBasicOnboardingResponse(
                    success = false,
                    message = "Failed to register merchant with mConnect: ${apiResponse.error}"
                )
            }
        } catch (e: Exception) {
            IdentityBasicOnboardingResponse(
                success = false,
                message = "Error registering merchant: ${e.message}"
            )
        }
    }

    override suspend fun getMerchantStatus(merchantId: String): IdentityBasicMerchant? = withContext(Dispatchers.IO) {
        return@withContext merchants[merchantId]
    }

    override suspend fun verifyKYC(request: KYCVerificationRequest): KYCVerificationResponse = withContext(Dispatchers.IO) {
        return@withContext try {
            val merchant = merchants[request.merchantId]
                ?: return@withContext KYCVerificationResponse(
                    success = false,
                    merchantId = request.merchantId,
                    kycStatus = KYCStatus.REJECTED,
                    message = "Merchant not found"
                )

            // Perform KYC verification
            val verificationResult = kycVerificationService.verifyIdentity(
                merchantId = request.merchantId,
                documentType = request.documentType,
                documentNumber = request.documentNumber,
                expirationDate = request.expirationDate
            )

            if (verificationResult.isSuccessful) {
                val verificationId = UUID.randomUUID().toString()
                val updatedMerchant = merchant.copy(
                    kycStatus = KYCStatus.VERIFIED,
                    identityVerificationId = verificationId,
                    updatedAt = java.time.LocalDateTime.now()
                )

                merchants[request.merchantId] = updatedMerchant

                val response = KYCVerificationResponse(
                    success = true,
                    merchantId = request.merchantId,
                    kycStatus = KYCStatus.VERIFIED,
                    verificationId = verificationId,
                    message = "KYC verification successful"
                )

                kycVerifications[request.merchantId] = response
                response
            } else {
                val updatedMerchant = merchant.copy(
                    kycStatus = KYCStatus.REJECTED,
                    updatedAt = java.time.LocalDateTime.now()
                )

                merchants[request.merchantId] = updatedMerchant

                KYCVerificationResponse(
                    success = false,
                    merchantId = request.merchantId,
                    kycStatus = KYCStatus.REJECTED,
                    message = "KYC verification failed: ${verificationResult.error}"
                )
            }
        } catch (e: Exception) {
            KYCVerificationResponse(
                success = false,
                merchantId = request.merchantId,
                kycStatus = KYCStatus.REJECTED,
                message = "Error during KYC verification: ${e.message}"
            )
        }
    }

    override suspend fun approveMerchant(merchantId: String): IdentityBasicOnboardingResponse = withContext(Dispatchers.IO) {
        return@withContext try {
            val merchant = merchants[merchantId]
                ?: return@withContext IdentityBasicOnboardingResponse(
                    success = false,
                    message = "Merchant not found"
                )

            // Check if KYC is verified
            if (merchant.kycStatus != KYCStatus.VERIFIED) {
                return@withContext IdentityBasicOnboardingResponse(
                    success = false,
                    message = "Merchant KYC verification must be completed before approval"
                )
            }

            val updatedMerchant = merchant.copy(
                status = IdentityBasicMerchantStatus.ACTIVE,
                updatedAt = java.time.LocalDateTime.now()
            )

            merchants[merchantId] = updatedMerchant

            IdentityBasicOnboardingResponse(
                success = true,
                merchantId = merchantId,
                message = "Merchant approved and activated",
                status = IdentityBasicMerchantStatus.ACTIVE,
                kycStatus = KYCStatus.VERIFIED
            )
        } catch (e: Exception) {
            IdentityBasicOnboardingResponse(
                success = false,
                message = "Error approving merchant: ${e.message}"
            )
        }
    }

    override suspend fun suspendMerchant(merchantId: String): IdentityBasicOnboardingResponse = withContext(Dispatchers.IO) {
        return@withContext try {
            val merchant = merchants[merchantId]
                ?: return@withContext IdentityBasicOnboardingResponse(
                    success = false,
                    message = "Merchant not found"
                )

            val updatedMerchant = merchant.copy(
                status = IdentityBasicMerchantStatus.SUSPENDED,
                updatedAt = java.time.LocalDateTime.now()
            )

            merchants[merchantId] = updatedMerchant

            IdentityBasicOnboardingResponse(
                success = true,
                merchantId = merchantId,
                message = "Merchant suspended",
                status = IdentityBasicMerchantStatus.SUSPENDED
            )
        } catch (e: Exception) {
            IdentityBasicOnboardingResponse(
                success = false,
                message = "Error suspending merchant: ${e.message}"
            )
        }
    }

    override suspend fun rejectMerchant(merchantId: String, reason: String): IdentityBasicOnboardingResponse = withContext(Dispatchers.IO) {
        return@withContext try {
            val merchant = merchants[merchantId]
                ?: return@withContext IdentityBasicOnboardingResponse(
                    success = false,
                    message = "Merchant not found"
                )

            val updatedMerchant = merchant.copy(
                status = IdentityBasicMerchantStatus.REJECTED,
                updatedAt = java.time.LocalDateTime.now()
            )

            merchants[merchantId] = updatedMerchant

            IdentityBasicOnboardingResponse(
                success = true,
                merchantId = merchantId,
                message = "Merchant rejected. Reason: $reason",
                status = IdentityBasicMerchantStatus.REJECTED
            )
        } catch (e: Exception) {
            IdentityBasicOnboardingResponse(
                success = false,
                message = "Error rejecting merchant: ${e.message}"
            )
        }
    }

    private fun validateMerchantData(request: IdentityBasicOnboardingRequest) {
        require(request.merchantName.isNotBlank()) { "Merchant name is required" }
        require(request.email.isNotBlank() && request.email.contains("@")) { "Valid email is required" }
        require(request.businessType.isNotBlank()) { "Business type is required" }
    }

    private fun generateApiKey(email: String): String {
        val prefix = email.substringBefore("@").toLowerCase()
        val randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 24)
        return "${prefix}_${randomPart}"
    }
}
