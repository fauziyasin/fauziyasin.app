# Merchant Onboarding Partner Integration

## Overview

This module implements a merchant onboarding system for the fauziyasin.app platform, specifically designed to onboard **Rytbank** (rytbank@mail.com) as a merchant partner through integration with the mConnect API Gateway v3.

## Architecture

### Components

1. **Model Layer** (`model/MerchantPartner.kt`)
   - `MerchantPartner`: Domain model representing a merchant
   - `MerchantStatus`: Enum for merchant lifecycle states
   - `OnboardingRequest`: DTO for onboarding requests
   - `OnboardingResponse`: DTO for onboarding responses

2. **Service Layer** (`service/`)
   - `MerchantOnboardingService`: Core business logic for merchant onboarding
   - `MconnectApiClient`: Integration with mConnect API Gateway v3

3. **Controller Layer** (`controller/MerchantController.kt`)
   - `MerchantController`: Entry point for onboarding operations

### Integration with mConnect API v3

The onboarding system integrates with the following mConnect API endpoints:

- **POST /merchants** - Register a new merchant
- **GET /merchants/{id}** - Retrieve merchant details
- **PUT /merchants/{id}** - Update merchant information
- **POST /auth/token** - OAuth 2.0 authentication (Client Credentials)

## Onboarding Flow

```
┌─────────────────────────────────────────────────────────────┐
│ 1. Initiate Merchant Registration                           │
│    Input: merchantName, email, businessType, country        │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 2. Validate Merchant Data                                   │
│    - Validate email format                                  │
│    - Validate required fields                               │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 3. Register with mConnect API                               │
│    POST /merchants                                          │
│    Status: PENDING_VERIFICATION                             │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 4. Generate API Key                                         │
│    Format: ryt_<random_uuid>                                │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 5. Return Onboarding Confirmation                           │
│    - Merchant ID                                            │
│    - API Key                                                │
│    - Status                                                 │
└─────────────────────────────────────────────────────────────┘
```

## Usage

### Quick Start

```kotlin
val apiClient = MconnectApiClient(bearerToken = "your-token")
val onboardingService = MerchantOnboardingService(apiClient)
val controller = MerchantController(onboardingService)

// Onboard Rytbank
val result = controller.onboardMerchantPartner(
    merchantName = "Rytbank Financial Services",
    email = "rytbank@mail.com",
    businessType = "Financial Services",
    country = "MY"
)

if (result.success) {
    println("Merchant ID: ${result.merchantId}")
    println("API Key: ${result.apiKey}")
}
```

### Merchant Lifecycle

1. **PENDING_VERIFICATION** (Initial State)
   - Merchant registered but awaiting verification
   - Cannot access API endpoints

2. **ACTIVE** (Approved State)
   - Merchant verified and approved
   - Can access all API endpoints
   - API key is valid

3. **SUSPENDED** (Inactive State)
   - Merchant account suspended
   - Cannot access API endpoints
   - Requires manual intervention to reactivate

## Running the Application

### Build

```bash
./gradlew build
```

### Run

```bash
./gradlew run
```

## Configuration

### mConnect API Credentials

Set the following environment variables or configuration:

```properties
MCONNECT_BASE_URL=https://api.mconnect.maybank.com/v3
MCONNECT_BEARER_TOKEN=your-oauth-bearer-token
MCONNECT_CLIENT_ID=your-client-id
MCONNECT_CLIENT_SECRET=your-client-secret
```

### OAuth 2.0 Setup

For production use, obtain OAuth 2.0 credentials from Maybank:

1. Register your application with Maybank API Portal
2. Use Client Credentials flow to obtain bearer token
3. Include token in Authorization header for API requests

```kotlin
val tokenRequest = """
{
  "grant_type": "client_credentials",
  "client_id": "your-client-id",
  "client_secret": "your-client-secret"
}
"""
// POST to /auth/token endpoint
```

## Error Handling

The system handles various error scenarios:

- **Invalid merchant data**: Validation errors with descriptive messages
- **API communication failures**: Graceful handling with error responses
- **Duplicate registrations**: Prevention of duplicate merchant registrations
- **Authorization failures**: Proper authentication and authorization checks

## Security Considerations

1. **API Key Protection**: Generated API keys should be securely stored and transmitted
2. **Bearer Token**: OAuth bearer tokens should be stored securely (not in code)
3. **HTTPS Only**: All API communications should use HTTPS
4. **Rate Limiting**: Implement rate limiting for onboarding endpoints
5. **Input Validation**: Strict validation of all merchant data

## Testing

### Unit Tests

```kotlin
class MerchantOnboardingServiceTest {
    @Test
    fun testSuccessfulRegistration() { }
    
    @Test
    fun testValidationErrors() { }
    
    @Test
    fun testApiIntegration() { }
}
```

### Integration Tests

- Test full onboarding flow with mConnect API sandbox
- Verify merchant status transitions
- Test error scenarios and recovery

## Next Steps

1. **Database Integration**: Persist merchant data to database
2. **Email Notifications**: Send confirmation emails to merchant
3. **KYC Verification**: Implement Know Your Customer verification
4. **Webhook Integration**: Setup webhooks for merchant events
5. **Dashboard**: Create merchant dashboard for onboarding tracking

## References

- [mConnect API v3 OpenAPI Spec](https://github.com/fauziyasin/mconnect/blob/main/docs/openapi-v3.yaml)
- [OAuth 2.0 RFC 6749](https://tools.ietf.org/html/rfc6749)
- [Maybank API Documentation](https://api.maybank.com/docs)

## Support

For issues and questions, contact:
- **Email**: support@maybank.com
- **API Support**: https://api.maybank.com/support
