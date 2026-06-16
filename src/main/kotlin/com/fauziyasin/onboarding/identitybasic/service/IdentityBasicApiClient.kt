package com.fauziyasin.onboarding.identitybasic.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

data class KYCApiResponse<T>(
    val isSuccessful: Boolean,
    val data: T? = null,
    val error: String? = null
)

interface IKYCVerificationService {
    suspend fun verifyIdentity(
        merchantId: String,
        documentType: String,
        documentNumber: String,
        expirationDate: LocalDateTime
    ): KYCApiResponse<String>
}

class KYCVerificationService : IKYCVerificationService {

    override suspend fun verifyIdentity(
        merchantId: String,
        documentType: String,
        documentNumber: String,
        expirationDate: LocalDateTime
    ): KYCApiResponse<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            // Validate document
            validateDocument(documentType, documentNumber, expirationDate)

            // Simulate KYC verification API call
            // In production, integrate with actual KYC service provider
            val isValid = verifyDocumentValidity(documentNumber, expirationDate)

            if (isValid) {
                KYCApiResponse(
                    isSuccessful = true,
                    data = "kyc_${System.currentTimeMillis()}"
                )
            } else {
                KYCApiResponse(
                    isSuccessful = false,
                    error = "Document validation failed or expired"
                )
            }
        } catch (e: Exception) {
            KYCApiResponse(
                isSuccessful = false,
                error = "KYC verification error: ${e.message}"
            )
        }
    }

    private fun validateDocument(documentType: String, documentNumber: String, expirationDate: LocalDateTime) {
        val validDocTypes = listOf("PASSPORT", "NRIC", "DRIVER_LICENSE")
        require(validDocTypes.contains(documentType)) { "Invalid document type: $documentType" }
        require(documentNumber.isNotBlank()) { "Document number is required" }
        require(expirationDate.isAfter(java.time.LocalDateTime.now())) { "Document is expired" }
    }

    private fun verifyDocumentValidity(documentNumber: String, expirationDate: LocalDateTime): Boolean {
        return documentNumber.length >= 6 && expirationDate.isAfter(java.time.LocalDateTime.now())
    }
}

interface IIdentityBasicApiClient {
    suspend fun registerMerchant(
        merchantName: String,
        email: String,
        businessType: String,
        country: String
    ): KYCApiResponse<String>

    suspend fun getMerchantDetails(merchantId: String): KYCApiResponse<String>
}

class IdentityBasicApiClient(
    private val baseUrl: String = "https://api.mconnect.maybank.com/v3",
    private val bearerToken: String
) : IIdentityBasicApiClient {

    override suspend fun registerMerchant(
        merchantName: String,
        email: String,
        businessType: String,
        country: String
    ): KYCApiResponse<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            val payload = """
                {
                  "merchantName": "$merchantName",
                  "email": "$email",
                  "businessType": "$businessType",
                  "country": "$country"
                }
            """.trimIndent()

            // In production, use actual HTTP client (OkHttp, Retrofit, etc.)
            // val response = httpClient.post("$baseUrl/merchants")
            //     .header("Authorization", "Bearer $bearerToken")
            //     .header("Content-Type", "application/json")
            //     .body(payload)
            //     .execute()

            KYCApiResponse(
                isSuccessful = true,
                data = "merchant_${System.currentTimeMillis()}"
            )
        } catch (e: Exception) {
            KYCApiResponse(
                isSuccessful = false,
                error = "API call failed: ${e.message}"
            )
        }
    }

    override suspend fun getMerchantDetails(merchantId: String): KYCApiResponse<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            KYCApiResponse(
                isSuccessful = true,
                data = merchantId
            )
        } catch (e: Exception) {
            KYCApiResponse(
                isSuccessful = false,
                error = "API call failed: ${e.message}"
            )
        }
    }
}
