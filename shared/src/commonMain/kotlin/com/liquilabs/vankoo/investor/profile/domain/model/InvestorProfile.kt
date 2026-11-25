package com.liquilabs.vankoo.investor.profile.domain.model

/**
 * The signed-in investor as Profile knows them: `GET /investors/me`.
 *
 * Profile creates the record empty when IAM registers the user, so everything the
 * investor types later is nullable here. [stage] is what the screens branch on; the
 * raw [kycStatus] is kept because Profile's `PENDING` means two different things and
 * only [profileComplete] tells them apart.
 */
data class InvestorProfile(
    val id: String,
    val email: String,
    val dni: String?,
    val firstName: String?,
    val lastName: String?,
    val phone: String?,
    val billingAddress: BillingAddress?,
    val dniPhotoUploaded: Boolean,
    val profileComplete: Boolean,
    val kycStatus: KycStatus,
    /** Profile's own sentence, in Spanish. It sends no code to translate. */
    val rejectionReason: String?,
) {
    val stage: KycStage
        get() = when (kycStatus) {
            KycStatus.Verified -> KycStage.Verified
            KycStatus.Rejected -> KycStage.Rejected
            KycStatus.Pending, KycStatus.Unknown ->
                if (profileComplete) KycStage.InReview else KycStage.NotStarted
        }

    val fullName: String?
        get() = listOfNotNull(firstName, lastName).joinToString(" ").ifBlank { null }
}

data class BillingAddress(
    val street: String,
    val city: String,
    val state: String,
    val postalCode: String,
    val country: String,
)

/** Profile's `KycStatus`, read leniently. */
enum class KycStatus { Pending, Verified, Rejected, Unknown }

/**
 * Where the investor is in the onboarding, which is what decides the screen.
 *
 * [InReview] is not a status Profile has: it is `PENDING` after the data was sent,
 * while the DNI function has not answered or is switched off and a person has to look.
 */
enum class KycStage { NotStarted, InReview, Verified, Rejected }

/** What the form sends: `CompleteInvestorProfileResource`. */
data class KycSubmission(
    val dni: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val billingAddress: BillingAddress,
)

/** A photo picked on the device, ready to upload as it is. */
class PickedImage(
    val bytes: ByteArray,
    /** `image/jpeg` or `image/png`: the only two Profile signs an upload URL for. */
    val contentType: String,
)
