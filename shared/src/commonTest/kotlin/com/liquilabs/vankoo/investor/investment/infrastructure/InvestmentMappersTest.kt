package com.liquilabs.vankoo.investor.investment.infrastructure

import com.liquilabs.vankoo.investor.investment.infrastructure.dto.AuctionDetailsDto
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The green certificate as Investment's detail really sends it, read into the domain.
 *
 * The JSON is copied from the end-to-end run of the green flow (phase 5 of the risk
 * service), trimmed to the fields that matter here.
 */
class InvestmentMappersTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private fun detail(greenCertification: String) = """
        {
          "auctionId": "e0a23cfe-56bc-4d43-aca2-893ad27825b6",
          "invoiceId": "green-e2e-1",
          "mypeId": "01a1497c-f67f-7ef6-a53d-d84eda4459e2",
          "status": "PUBLISHED",
          "riskGrade": "C",
          "invoiceAmount": 8000.00,
          "currentFunding": 0.00,
          "currency": "PEN",
          "payerRuc": "20100002621",
          "payerName": "Molino El Triunfo S.A.",
          "dueDate": "2027-02-15",
          "greenCertified": true,
          "greenCertification": $greenCertification
        }
    """.trimIndent()

    @Test
    fun aGreenAuctionKeepsItsCertificateAndCriteria() {
        val auction = json.decodeFromString<AuctionDetailsDto>(
            detail(
                """
                {"certificationId": "green-e842301f", "standard": "ISO_14001",
                 "issuer": "Bureau Veritas del Peru S.A.C.", "validUntil": "2028-05-11",
                 "criteria": [
                   {"code": "IN_FORCE", "detail": "Vigente hasta el 2028-05-11"},
                   {"code": "HOLDER_MATCHES_SUNAT", "detail": "El titular coincide con la razón social en SUNAT «GARCOM WORLD S.A.C.»"}
                 ]}
                """.trimIndent()
            )
        ).toDomain()

        assertTrue(auction.greenCertified)
        val certification = auction.greenCertification!!
        assertEquals("ISO_14001", certification.standard)
        assertEquals("Bureau Veritas del Peru S.A.C.", certification.issuer)
        assertEquals(LocalDate(2028, 5, 11), certification.validUntil)
        assertEquals(listOf("IN_FORCE", "HOLDER_MATCHES_SUNAT"), certification.criteria.map { it.code })
    }

    @Test
    fun anAuctionThatIsNotGreenHasNoCertificate() {
        val auction = json.decodeFromString<AuctionDetailsDto>(detail("null")).toDomain()

        assertNull(auction.greenCertification)
    }

    @Test
    fun aCertificateWithAnUnreadableDateIsDroppedButTheAuctionStays() {
        val auction = json.decodeFromString<AuctionDetailsDto>(
            detail("""{"certificationId": "g", "standard": "ISO_14001", "issuer": "SGS", "validUntil": "11/05/2028"}""")
        ).toDomain()

        assertTrue(auction.greenCertified)
        assertNull(auction.greenCertification)
    }
}
