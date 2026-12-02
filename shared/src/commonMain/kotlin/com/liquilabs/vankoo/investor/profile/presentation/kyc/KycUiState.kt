package com.liquilabs.vankoo.investor.profile.presentation.kyc

import com.liquilabs.vankoo.investor.core.result.AppError
import com.liquilabs.vankoo.investor.profile.domain.model.InvestorProfile
import com.liquilabs.vankoo.investor.profile.domain.model.KycStage

/** The nine fields of the form, as typed. */
data class KycForm(
    val dni: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val street: String = "",
    val city: String = "",
    val state: String = "",
    val postalCode: String = "",
    val country: String = "",
)

enum class KycField { Dni, FirstName, LastName, Phone, Street, City, State, PostalCode, Country, Photo }

/** Why a field is refused, so the screen picks the sentence. */
enum class KycFieldError { Required, DniFormat, PhotoMissing }

data class KycUiState(
    val loaded: Boolean = false,
    val profile: InvestorProfile? = null,
    val form: KycForm = KycForm(),
    /** Shown only after the first attempt to send, so a blank form is not all red. */
    val fieldErrors: Map<KycField, KycFieldError> = emptyMap(),
    val uploadingPhoto: Boolean = false,
    val submitting: Boolean = false,
    val refreshing: Boolean = false,
    val error: AppError? = null,
) {
    val stage: KycStage? get() = profile?.stage
    val photoUploaded: Boolean get() = profile?.dniPhotoUploaded == true
}
