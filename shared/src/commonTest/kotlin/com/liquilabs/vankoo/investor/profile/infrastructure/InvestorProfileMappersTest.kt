package com.liquilabs.vankoo.investor.profile.infrastructure

import com.liquilabs.vankoo.investor.profile.domain.model.KycStage
import com.liquilabs.vankoo.investor.profile.infrastructure.dto.InvestorProfileDto
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InvestorProfileMappersTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun anEmptyShellHasNotStarted() {
        val profile = json.decodeFromString<InvestorProfileDto>(
            """{"id":"i-1","contactEmail":"a@b.pe","profileComplete":false,"kycStatus":"PENDING"}""",
        ).toDomain()

        assertEquals(KycStage.NotStarted, profile.stage)
        assertFalse(profile.dniPhotoUploaded)
        assertNull(profile.fullName)
    }

    @Test
    fun pendingAfterSendingIsInReview() {
        val profile = json.decodeFromString<InvestorProfileDto>(
            """
            {"id":"i-1","contactEmail":"a@b.pe","dni":"44556677","firstName":"Andrés","lastName":"Mendoza",
             "contactPhone":"+51 988776655",
             "billingAddress":{"street":"Calle 1","city":"Lima","state":"Lima","postalCode":"15074","country":"Perú"},
             "dniDocumentUrl":"http://storage/dni.jpg","profileComplete":true,"kycStatus":"PENDING"}
            """.trimIndent(),
        ).toDomain()

        assertEquals(KycStage.InReview, profile.stage)
        assertTrue(profile.dniPhotoUploaded)
        assertEquals("Andrés Mendoza", profile.fullName)
        assertEquals("Lima", profile.billingAddress?.city)
    }

    @Test
    fun verifiedAndRejectedComeFromTheStatus() {
        fun stage(status: String) = json.decodeFromString<InvestorProfileDto>(
            """{"id":"i","contactEmail":"a@b.pe","profileComplete":true,"kycStatus":"$status","kycRejectionReason":"No coincide"}""",
        ).toDomain()

        assertEquals(KycStage.Verified, stage("VERIFIED").stage)
        assertEquals(KycStage.Rejected, stage("REJECTED").stage)
        assertEquals("No coincide", stage("REJECTED").rejectionReason)
        // A status this build does not know is treated like PENDING, never as verified.
        assertEquals(KycStage.InReview, stage("SOMETHING_NEW").stage)
    }
}
