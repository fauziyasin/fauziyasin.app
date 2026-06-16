package com.fauziyasin.onboarding.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class MconnectApiResponse<T>(
    val isSuccessful: Boolean,
    val data: T? = null,
    val error: String? = null
)

interface IMconnectApiClient {
    suspend fun registerMerchant(
        merchantName: String,
        email: String,
        businessType: String,
        country: String
    ): MconnectApiResponse<String>

    suspend fun getMerchantDetails(merchantId: String): MconnectApiResponse<String>
}

class MconnectApiClient(
    private val baseUrl: String = "https://api.mconnect.maybank.com/v3",
    private val bearerToken: String
) : IMconnectApiClient {

    override suspend fun registerMerchant(
        merchantName: String,
        email: String,
        businessType: String,
        country: String
    ): MconnectApiResponse<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            // Create merchant registration payload according to mConnect API spec
            val payload = """
                {
                  "merchantName": "$merchantName",
                  "email": "$email",
                  "businessType": "$businessType",
                  "country": "$country"
                }
            """.trimIndent()

            // In production, use actual HTTP client (e.g., OkHttp, Retrofit)
            // val response = httpClient.post("$baseUrl/merchants")
            //     .header("Authorization", "Bearer $bearerToken")
            //     .header("Content-Type", "application/json")
            //     .body(payload)
            //     .execute()

            // Mock response for demonstration
            MconnectApiResponse(
                isSuccessful = true,
                data = "merchant_${System.currentTimeMillis()}",
                error = null
            )
        } catch (e: Exception) {
            MconnectApiResponse(
                isSuccessful = false,
                data = null,
                error = "API call failed: ${e.message}"
            )
        }
    }

    override suspend fun getMerchantDetails(merchantId: String): MconnectApiResponse<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            // In production, use actual HTTP client
            // val response = httpClient.get("$baseUrl/merchants/$merchantId")
            //     .header("Authorization", "Bearer $bearerToken")
            //     .execute()

            MconnectApiResponse(
                isSuccessful = true,
                data = merchantId,
                error = null
            )
        } catch (e: Exception) {
            MconnectApiResponse(
                isSuccessful = false,
                data = null,
                error = "API call failed: ${e.message}"
            )
        }
    }
}
