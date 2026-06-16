# IdentityBasic Merchant Onboarding Integration

## Overview

This module implements an enhanced merchant onboarding system with integrated Know Your Customer (KYC) verification for the fauziyasin.app platform, specifically designed to onboard **IdentityBasic** (identitybasic@gmail.com) as a merchant partner through integration with the mConnect API Gateway v3.

## Key Features

### 1. Comprehensive Merchant Onboarding
- Merchant registration with detailed information
- Multi-stage approval workflow
- Merchant lifecycle management (PENDING → KYC → ACTIVE/REJECTED/SUSPENDED)

### 2. Integrated KYC Verification
- Document type validation (PASSPORT, NRIC, DRIVER_LICENSE)
- Document number verification
- Expiration date validation
- Automated KYC status tracking

### 3. Enhanced Merchant Status
- `PENDING_VERIFICATION`: Initial registration
- `KYC_PENDING`: Awaiting KYC verification
- `ACTIVE`: Fully approved and verified
- `SUSPENDED`: Account suspended
- `REJECTED`: Application rejected

### 4. KYC Status Tracking
- `NOT_STARTED`: KYC process not initiated
- `IN_PROGRESS`: KYC verification in progress
- `VERIFIED`: KYC verification successful
- `REJECTED`: KYC verification failed
- `EXPIRED`: Verification expired

## Architecture

### Components

1. **Model Layer** (`model/IdentityBasicMerchant.kt`)
   - `IdentityBasicMerchant`: Enhanced merchant domain model with KYC fields
   - `IdentityBasicMerchantStatus`: Enum for merchant lifecycle
   - `KYCStatus`: Enum for KYC verification stages
   - `KYCVerificationRequest/Response`: DTOs for KYC operations

2. **Service Layer** (`service/`)
   - `IdentityBasicOnboardingService`: Enhanced onboarding business logic
   - `KYCVerificationService`: KYC verification engine
   - `IdentityBasicApiClient`: mConnect API integration

3. **Controller Layer** (`controller/IdentityBasicMerchantController.kt`)
   - `IdentityBasicMerchantController`: Entry point for all operations

### Integration with mConnect API v3

The enhanced onboarding system integrates with:

- **POST /merchants** - Register merchant
- **GET /merchants/{id}** - Retrieve merchant details
- **PUT /merchants/{id}** - Update merchant information
- **POST /auth/token** - OAuth 2.0 authentication

## Onboarding Flow

```
┌─────────────────────────────────────────────────────────────────────┐
│ 1. Initiate Merchant Registration                                   │
│    Input: merchantName, email, businessType, country                │
└─────────────────────────────────────┬───────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────────────┐
│ 2. Validate Merchant Data                                           │
│    - Validate email format                                          │
│    - Validate required fields                                       │
│    - Check for duplicates                                           │
└─────────────────────────────────────┬───────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────────────┐
│ 3. Register with mConnect API                                       │
│    POST /merchants                                                  │
│    Status: KYC_PENDING                                              │
└─────────────────────────────────────┬───────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────────────┐
│ 4. Generate API Key                                                 │
│    Format: <email_prefix>_<random_uuid>                             │
└─────────────────────────────────────┬───────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────────────┐
│ 5. Return Initial Onboarding Confirmation                           │
│    - Merchant ID                                                    │
│    - API Key (Limited scope until KYC verified)                     │
│    - KYC Status: NOT_STARTED                                        │
└─────────────────────────────────────┬───────────────────────────────┘
                                      │
                                      ▼
                        ┌─────────────────────────────┐
                        │  KYC VERIFICATION STAGE     │
                        └─────────────────────────────┘
                                      │
                ┌─────────────────────┴─────────────────────┐
                │                                            │
                ▼                                            ▼
   ┌──────────────────────────┐              ┌──────────────────────────┐
   │ 6. Submit KYC Documents  │              │ 7. Verify Identity       │
   │ - Document Type          │              │ - Validate Document      │
   │ - Document Number        │              │ - Check Expiration       │
   │ - Expiration Date        │              │ - Verify Format          │
   └──────────────────────────┘              └──────────────────────────┘
                │                                            │
                └─────────────────────┬─────────────────────┘
                                      │
                        ┌─────────────▼─────────────┐
                        │  KYC Verification Result  │
                        └─────────────┬─────────────┘
                                      │
                ┌─────────────────────┴─────────────────────┐
                │                                            │
        ✓ SUCCESS                                  ✗ FAILURE
                │                                            │
                ▼                                            ▼
   ┌──────────────────────────┐              ┌──────────────────────────┐
   │ 8a. KYC VERIFIED         │              │ 8b. REJECT MERCHANT      │
   │ - Status: VERIFIED       │              │ - Status: REJECTED       │
   │ - Ready for Approval     │              │ - Send Notification      │
   └──────────────────────────┘              │ - Allow Resubmission     │
                │                            └──────────────────────────┘
                │
                ▼
   ┌──────────────────────────┐
   │ 9. Approve Merchant      │
   │ - Validate KYC Status    │
   │ - Update Status: ACTIVE  │
   │ - Enable Full API Access │
   │ - Send Activation Email  │
   └──────────────────────────┘
                │
                ▼
   ┌──────────────────────────┐
   │ 10. Merchant ACTIVE      │
   │ - Full API Access        │
   │ - Begin Operations       │
   └──────────────────────────┘
```

## Usage

### Quick Start

```kotlin
val apiClient = IdentityBasicApiClient(bearerToken = "your-token")
val kycService = KYCVerificationService()
val onboardingService = IdentityBasicOnboardingService(apiClient, kycService)
val controller = IdentityBasicMerchantController(onboardingService)

// Step 1: Onboard merchant
val onboardingResult = controller.onboardIdentityBasicPartner(
    merchantName = "IdentityBasic Services",
    email = "identitybasic@gmail.com",
    businessType = "Identity Verification & KYC Services",
    country = "MY"
)

if (onboardingResult.success) {
    val merchantId = onboardingResult.merchantId!!
    val apiKey = onboardingResult.apiKey!!
    
    // Step 2: Verify KYC
    val kycResult = controller.verifyIdentityBasicKYC(
        merchantId = merchantId,
        documentType = "NRIC",
        documentNumber = "123456789012",
        expirationDate = LocalDateTime.now().plusYears(5)
    )
    
    if (kycResult.success) {
        // Step 3: Approve merchant
        val approvalResult = controller.approveMerchantPartner(merchantId)
        println("Merchant status: ${approvalResult.status}")
    }
}
```

## Merchant Lifecycle Management

### Approval Workflow

```
PENDING_VERIFICATION → KYC_PENDING → ACTIVE
                                   ↓
                            REJECTED
                                   ↓
                            SUSPENDED
```

### KYC Verification Requirements

1. **Document Types**
   - PASSPORT: International passport
   - NRIC: National ID card
   - DRIVER_LICENSE: Valid driver's license

2. **Document Validation**
   - Minimum document number length: 6 characters
   - Expiration date must be in the future
   - Document must match merchant profile

3. **Verification Process**
   - Document format validation
   - Expiration date verification
   - Anti-fraud checks
   - Cross-reference validation

## Running the Application

### Build

```bash
./gradlew build
```

### Run IdentityBasic Onboarding

```bash
./gradlew run -Dorg.gradle.jvm.entry=com.fauziyasin.onboarding.identitybasic.main.IdentityBasicOnboardingAppKt
```

## Configuration

### mConnect API Credentials

```properties
MCONNECT_BASE_URL=https://api.mconnect.maybank.com/v3
MCONNECT_BEARER_TOKEN=your-oauth-bearer-token
MCONNECT_CLIENT_ID=your-client-id
MCONNECT_CLIENT_SECRET=your-client-secret
```

### KYC Verification Service Configuration

```properties
KYC_PROVIDER=identitybasic
KYC_API_URL=https://kyc-api.identitybasic.com/v1
KYC_API_KEY=your-kyc-api-key
```

## API Key Generation

API keys follow the format: `<email_prefix>_<random_24_char_uuid>`

**Example**: For `identitybasic@gmail.com`:
```
identitybasic_a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6
```

## Error Handling

The system handles multiple error scenarios:

- **Invalid merchant data**: Validation errors with descriptive messages
- **Duplicate registrations**: Prevention of duplicate email registrations
- **Expired documents**: Validation of document expiration dates
- **Invalid document format**: Strict validation of document types and numbers
- **KYC verification failures**: Detailed failure reasons
- **API communication failures**: Graceful handling with retry mechanisms
- **Authorization failures**: Proper authentication and authorization checks

## Security Considerations

1. **Document Security**
   - Sensitive document data encrypted at rest
   - Secure transmission over HTTPS
   - Document data purged after verification period

2. **API Key Protection**
   - Keys stored securely (hashed)
   - Rate limiting on API key usage
   - Key rotation capability
   - API key scoping by operation type

3. **OAuth 2.0 Security**
   - Bearer tokens secured in configuration
   - Token refresh mechanisms
   - Scope limitations

4. **Data Protection**
   - Merchant data encrypted in storage
   - PII protection and compliance (PDPA)
   - Audit logging of all operations
   - Data retention policies

## Testing

### Unit Tests

```kotlin
class IdentityBasicOnboardingServiceTest {
    @Test
    fun testSuccessfulRegistration() { }
    
    @Test
    fun testKYCVerification() { }
    
    @Test
    fun testMerchantApproval() { }
    
    @Test
    fun testValidationErrors() { }
}
```

### Integration Tests

- Test full onboarding flow with KYC verification
- Verify API integration with mConnect
- Test merchant status transitions
- Test error scenarios and recovery

## Next Steps

1. **Database Integration**: Persist merchant and KYC data
2. **Email Notifications**: Send status updates to merchants
3. **Webhook Integration**: Setup webhooks for merchant events
4. **Dashboard**: Create merchant dashboard
5. **Advanced KYC**: Implement biometric verification
6. **Compliance**: Add PDPA and regulatory compliance checks
7. **Audit Logging**: Implement comprehensive audit trails
8. **Analytics**: Add merchant analytics and reporting

## References

- [mConnect API v3 OpenAPI Spec](https://github.com/fauziyasin/mconnect/blob/main/docs/openapi-v3.yaml)
- [OAuth 2.0 RFC 6749](https://tools.ietf.org/html/rfc6749)
- [KYC Best Practices](https://www.identitybasic.com/kyc-guidelines)
- [Maybank API Documentation](https://api.maybank.com/docs)

## Support

For issues and questions:
- **Email**: support@identitybasic.com
- **API Support**: https://api.identitybasic.com/support
- **Maybank Support**: support@maybank.com
