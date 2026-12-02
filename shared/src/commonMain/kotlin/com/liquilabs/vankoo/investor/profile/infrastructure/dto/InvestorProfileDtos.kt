package com.liquilabs.vankoo.investor.profile.infrastructure.dto

import kotlinx.serialization.Serializable

/** `GET /investors/me`, mirroring Profile's `InvestorProfileResource`. */
@Serializable
data class InvestorProfileDto(
    val id: String,
    val contactEmail: String,
    val dni: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val contactPhone: String? = null,
    val billingAddress: BillingAddressDto? = null,
    val dniDocumentUrl: String? = null,
    val photoUrl: String? = null,
    val profileComplete: Boolean = false,
    val kycStatus: String,
    val kycRejectionReason: String? = null,
)

@Serializable
data class BillingAddressDto(
    val street: String,
    val city: String,
    val state: String,
    val postalCode: String,
    val country: String,
)

/** `PATCH /investors/me/profile`, mirroring `CompleteInvestorProfileResource`. */
@Serializable
data class CompleteInvestorProfileRequestDto(
    val dni: String,
    val firstName: String,
    val lastName: String,
    val contactPhone: String,
    val billingAddress: BillingAddressDto,
)

@Serializable
data class UploadUrlRequestDto(val contentType: String)

/** `UploadUrlResource`: where to PUT the file, and the URL to record afterwards. */
@Serializable
data class UploadUrlDto(
    val uploadUrl: String,
    val fileUrl: String,
    val expiresInSeconds: Int = 0,
)

@Serializable
data class UploadDniRequestDto(val dniDocumentUrl: String)
