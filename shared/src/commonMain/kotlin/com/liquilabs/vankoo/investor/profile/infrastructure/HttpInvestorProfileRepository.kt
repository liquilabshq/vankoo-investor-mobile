package com.liquilabs.vankoo.investor.profile.infrastructure

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.core.result.map
import com.liquilabs.vankoo.investor.profile.domain.model.BillingAddress
import com.liquilabs.vankoo.investor.profile.domain.model.InvestorProfile
import com.liquilabs.vankoo.investor.profile.domain.model.KycStatus
import com.liquilabs.vankoo.investor.profile.domain.model.KycSubmission
import com.liquilabs.vankoo.investor.profile.domain.model.PickedImage
import com.liquilabs.vankoo.investor.profile.domain.repository.InvestorProfileRepository
import com.liquilabs.vankoo.investor.profile.infrastructure.dto.BillingAddressDto
import com.liquilabs.vankoo.investor.profile.infrastructure.dto.CompleteInvestorProfileRequestDto
import com.liquilabs.vankoo.investor.profile.infrastructure.dto.InvestorProfileDto

class HttpInvestorProfileRepository(private val api: ProfileApi) : InvestorProfileRepository {

    override suspend fun getMine(): AppResult<InvestorProfile> = api.getMine().map { it.toDomain() }

    override suspend fun uploadDniPhoto(image: PickedImage): AppResult<InvestorProfile> {
        val target = when (val result = api.requestDniUploadUrl(image.contentType)) {
            is AppResult.Success -> result.data
            is AppResult.Failure -> return result
        }
        val put = api.putToStorage(target.uploadUrl, image.bytes, image.contentType)
        if (put is AppResult.Failure) return put
        return api.recordDni(target.fileUrl).map { it.toDomain() }
    }

    override suspend fun submit(submission: KycSubmission): AppResult<InvestorProfile> =
        api.submit(
            CompleteInvestorProfileRequestDto(
                dni = submission.dni,
                firstName = submission.firstName,
                lastName = submission.lastName,
                contactPhone = submission.phone,
                billingAddress = submission.billingAddress.toDto(),
            ),
        ).map { it.toDomain() }
}

internal fun InvestorProfileDto.toDomain(): InvestorProfile = InvestorProfile(
    id = id,
    email = contactEmail,
    dni = dni?.ifBlank { null },
    firstName = firstName?.ifBlank { null },
    lastName = lastName?.ifBlank { null },
    phone = contactPhone?.ifBlank { null },
    billingAddress = billingAddress?.let {
        BillingAddress(it.street, it.city, it.state, it.postalCode, it.country)
    },
    dniPhotoUploaded = !dniDocumentUrl.isNullOrBlank(),
    profileComplete = profileComplete,
    kycStatus = when (kycStatus) {
        "PENDING" -> KycStatus.Pending
        "VERIFIED" -> KycStatus.Verified
        "REJECTED" -> KycStatus.Rejected
        else -> KycStatus.Unknown
    },
    rejectionReason = kycRejectionReason?.ifBlank { null },
)

private fun BillingAddress.toDto() = BillingAddressDto(street, city, state, postalCode, country)
