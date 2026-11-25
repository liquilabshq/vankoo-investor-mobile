package com.liquilabs.vankoo.investor.profile.presentation

import com.liquilabs.vankoo.investor.profile.presentation.kyc.KycField
import com.liquilabs.vankoo.investor.profile.presentation.kyc.KycFieldError
import com.liquilabs.vankoo.investor.profile.presentation.kyc.KycForm
import com.liquilabs.vankoo.investor.profile.presentation.kyc.KycViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KycValidationTest {

    private val complete = KycForm(
        dni = "44556677",
        firstName = "Andrés",
        lastName = "Mendoza",
        phone = "+51 988776655",
        street = "Calle Los Pinos 456",
        city = "Lima",
        state = "Lima",
        postalCode = "15074",
        country = "Perú",
    )

    @Test
    fun aCompleteFormWithPhotoPasses() {
        assertTrue(KycViewModel.validate(complete, photoUploaded = true).isEmpty())
    }

    @Test
    fun theDniNeedsEightDigits() {
        val errors = KycViewModel.validate(complete.copy(dni = "4455667"), photoUploaded = true)
        assertEquals(mapOf(KycField.Dni to KycFieldError.DniFormat), errors)
    }

    @Test
    fun blankFieldsAndAMissingPhotoAreEachNamed() {
        val errors = KycViewModel.validate(complete.copy(city = "  ", phone = ""), photoUploaded = false)
        assertEquals(KycFieldError.Required, errors[KycField.City])
        assertEquals(KycFieldError.Required, errors[KycField.Phone])
        assertEquals(KycFieldError.PhotoMissing, errors[KycField.Photo])
        assertEquals(3, errors.size)
    }
}
