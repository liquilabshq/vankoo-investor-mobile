package com.liquilabs.vankoo.investor.profile.presentation.kyc

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.liquilabs.vankoo.investor.core.platform.PickedPhoto
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.iam.application.SignOut
import com.liquilabs.vankoo.investor.profile.application.GetMyInvestorProfile
import com.liquilabs.vankoo.investor.profile.application.SubmitKyc
import com.liquilabs.vankoo.investor.profile.application.UploadDniPhoto
import com.liquilabs.vankoo.investor.profile.domain.model.BillingAddress
import com.liquilabs.vankoo.investor.profile.domain.model.InvestorProfile
import com.liquilabs.vankoo.investor.profile.domain.model.KycStage
import com.liquilabs.vankoo.investor.profile.domain.model.KycSubmission
import com.liquilabs.vankoo.investor.profile.domain.model.PickedImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The KYC form and the three states after it.
 *
 * One screen, not a wizard, for the same reason as the MYPE's: `PATCH /profile` takes
 * every field at once and keeps no draft, so steps would promise progress that is not
 * saved. The photo is the exception — it uploads the moment it is chosen — because
 * Profile refuses the data until a photo is on record.
 *
 * Profile answers the submit before the DNI function does, so the first answer is
 * almost always "in review". A couple of quiet re-reads afterwards catch the verdict
 * when the function is quick, without the person having to tap anything.
 */
class KycViewModel(
    private val getProfile: GetMyInvestorProfile,
    private val uploadDniPhoto: UploadDniPhoto,
    private val submitKyc: SubmitKyc,
    private val signOut: SignOut,
    private val verdictPollDelaysMs: List<Long> = listOf(2_000, 4_000),
) : ViewModel() {

    private val _state = MutableStateFlow(KycUiState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(refreshing = true, error = null) }
            when (val result = getProfile()) {
                is AppResult.Success -> _state.update {
                    it.copy(
                        loaded = true,
                        refreshing = false,
                        profile = result.data,
                        // Prefill once, from what Profile already has; never overwrite typing.
                        form = if (it.loaded) it.form else result.data.toForm(),
                    )
                }
                is AppResult.Failure -> _state.update {
                    it.copy(loaded = true, refreshing = false, error = result.error)
                }
            }
        }
    }

    fun onFieldChange(field: KycField, value: String) {
        _state.update { state ->
            val form = state.form
            val updated = when (field) {
                // The DNI is eight digits; anything else never reaches the field.
                KycField.Dni -> form.copy(dni = value.filter(Char::isDigit).take(DNI_LENGTH))
                KycField.FirstName -> form.copy(firstName = value)
                KycField.LastName -> form.copy(lastName = value)
                KycField.Phone -> form.copy(phone = value)
                KycField.Street -> form.copy(street = value)
                KycField.City -> form.copy(city = value)
                KycField.State -> form.copy(state = value)
                KycField.PostalCode -> form.copy(postalCode = value)
                KycField.Country -> form.copy(country = value)
                KycField.Photo -> form
            }
            state.copy(form = updated, fieldErrors = state.fieldErrors - field)
        }
    }

    fun onPhotoPicked(photo: PickedPhoto) {
        if (_state.value.uploadingPhoto) return
        viewModelScope.launch {
            _state.update { it.copy(uploadingPhoto = true, error = null) }
            when (val result = uploadDniPhoto(PickedImage(photo.bytes, photo.contentType))) {
                is AppResult.Success -> _state.update {
                    it.copy(
                        uploadingPhoto = false,
                        profile = result.data,
                        fieldErrors = it.fieldErrors - KycField.Photo,
                    )
                }
                is AppResult.Failure -> _state.update { it.copy(uploadingPhoto = false, error = result.error) }
            }
        }
    }

    fun submit() {
        val current = _state.value
        if (current.submitting || current.uploadingPhoto) return
        val errors = validate(current.form, current.photoUploaded)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(submitting = true, error = null) }
            when (val result = submitKyc(current.form.toSubmission())) {
                is AppResult.Success -> {
                    _state.update { it.copy(submitting = false, profile = result.data) }
                    awaitVerdict()
                }
                is AppResult.Failure -> _state.update { it.copy(submitting = false, error = result.error) }
            }
        }
    }

    fun onSignOut() {
        viewModelScope.launch { signOut() }
    }

    private suspend fun awaitVerdict() {
        for (pause in verdictPollDelaysMs) {
            if (_state.value.stage != KycStage.InReview) return
            delay(pause)
            val result = getProfile()
            if (result is AppResult.Success) _state.update { it.copy(profile = result.data) }
        }
    }

    companion object {
        const val DNI_LENGTH = 8

        /** The same rules Profile applies, checked first so a 400 is rare. */
        fun validate(form: KycForm, photoUploaded: Boolean): Map<KycField, KycFieldError> = buildMap {
            if (form.dni.length != DNI_LENGTH) put(KycField.Dni, KycFieldError.DniFormat)
            listOf(
                KycField.FirstName to form.firstName,
                KycField.LastName to form.lastName,
                KycField.Phone to form.phone,
                KycField.Street to form.street,
                KycField.City to form.city,
                KycField.State to form.state,
                KycField.PostalCode to form.postalCode,
                KycField.Country to form.country,
            ).forEach { (field, value) -> if (value.isBlank()) put(field, KycFieldError.Required) }
            if (!photoUploaded) put(KycField.Photo, KycFieldError.PhotoMissing)
        }
    }
}

private fun InvestorProfile.toForm() = KycForm(
    dni = dni.orEmpty(),
    firstName = firstName.orEmpty(),
    lastName = lastName.orEmpty(),
    phone = phone.orEmpty(),
    street = billingAddress?.street.orEmpty(),
    city = billingAddress?.city.orEmpty(),
    state = billingAddress?.state.orEmpty(),
    postalCode = billingAddress?.postalCode.orEmpty(),
    // Vankoo is Peruvian; the field stays editable for the rare billing address abroad.
    country = billingAddress?.country ?: "Perú",
)

private fun KycForm.toSubmission() = KycSubmission(
    dni = dni,
    firstName = firstName.trim(),
    lastName = lastName.trim(),
    phone = phone.trim(),
    billingAddress = BillingAddress(
        street = street.trim(),
        city = city.trim(),
        state = state.trim(),
        postalCode = postalCode.trim(),
        country = country.trim(),
    ),
)
