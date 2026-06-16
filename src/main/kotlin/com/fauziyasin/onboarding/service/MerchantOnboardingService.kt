package com.fauziyasin.onboarding.service

import com.fauziyasin.onboarding.model.MerchantPartner
import com.fauziyasin.onboarding.model.MerchantStatus
import com.fauziyasin.onboarding.model.OnboardingRequest
import com.fauziyasin.onboarding.model.OnboardingResponse
import kotlinx.coroutines.*
import java.util.*

interface IMerchantOnboardingService {
    suspend fun registerMerchant(request: OnboardingRequest): OnboardingResponse
    suspend fun getMerchantStatus(merchantId: String): MerchantPartner?
    suspend fun approveMerchant(merchantId: String): OnboardingResponse
    suspend fun suspendMerchant(merchantId: String): OnboardingResponse
}

class MerchantOnboardingService(
    private val mconnectApiClient: IMconnectApiClient
) : IMerchantOnboardingService {

    private val merchants = mutableMapOf<String, MerchantPartner>()

    override suspend fun registerMerchant(request: OnboardingRequest): OnboardingResponse = withContext(Dispatchers.IO) {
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
                val merchant = MerchantPartner(
                    merchantName = request.merchantName,
                    email = request.email,
                    businessType = request.businessType,
                    country = request.country
                )

                // Store merchant locally
                merchants[merchant.id] = merchant

                // Generate API key
                val apiKey = generateApiKey()

                OnboardingResponse(
                    success = true,
                    merchantId = merchant.id,
                    apiKey = apiKey,
                    message = "Merchant registration initiated successfully",
                    status = MerchantStatus.PENDING_VERIFICATION
                )
            } else {
                OnboardingResponse(
                    success = false,
                    message = "Failed to register merchant with mConnect: ${apiResponse.error}"
                )
            }
        } catch (e: Exception) {
            OnboardingResponse(
                success = false,
                message = "Error registering merchant: ${e.message}"
            )
        }
    }

    override suspend fun getMerchantStatus(merchantId: String): MerchantPartner? = withContext(Dispatchers.IO) {
        return@withContext merchants[merchantId]
    }

    override suspend fun approveMerchant(merchantId: String): OnboardingResponse = withContext(Dispatchers.IO) {
        return@withContext try {
            val merchant = merchants[merchantId]
                ?: return@withContext OnboardingResponse(
                    success = false,
                    message = "Merchant not found"
                )

            val updatedMerchant = merchant.copy(
                status = MerchantStatus.ACTIVE,
                updatedAt = java.time.LocalDateTime.now()
            )

            merchants[merchantId] = updatedMerchant

            OnboardingResponse(
                success = true,
                merchantId = merchantId,
                message = "Merchant approved and activated",
                status = MerchantStatus.ACTIVE
            )
        } catch (e: Exception) {
            OnboardingResponse(
                success = false,
                message = "Error approving merchant: ${e.message}"
            )
        }
    }

    override suspend fun suspendMerchant(merchantId: String): OnboardingResponse = withContext(Dispatchers.IO) {
        return@withContext try {
            val merchant = merchants[merchantId]
                ?: return@withContext OnboardingResponse(
                    success = false,
                    message = "Merchant not found"
                )

            val updatedMerchant = merchant.copy(
                status = MerchantStatus.SUSPENDED,
                updatedAt = java.time.LocalDateTime.now()
            )

            merchants[merchantId] = updatedMerchant

            OnboardingResponse(
                success = true,
                merchantId = merchantId,
                message = "Merchant suspended",
                status = MerchantStatus.SUSPENDED
            )
        } catch (e: Exception) {
            OnboardingResponse(
                success = false,
                message = "Error suspending merchant: ${e.message}"
            )
        }
    }

    private fun validateMerchantData(request: OnboardingRequest) {
        require(request.merchantName.isNotBlank()) { "Merchant name is required" }
        require(request.email.isNotBlank() && request.email.contains("@")) { "Valid email is required" }
        require(request.businessType.isNotBlank()) { "Business type is required" }
    }

    private fun generateApiKey(): String {
        val prefix = "ryt_"
        val randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 32)
        return prefix + randomPart
    }
}
