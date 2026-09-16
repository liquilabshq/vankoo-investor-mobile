package com.liquilabs.vankoo.investor.finance.infrastructure

import com.liquilabs.vankoo.investor.finance.domain.model.DepositFailureReason
import com.liquilabs.vankoo.investor.finance.domain.model.DepositStatus
import com.liquilabs.vankoo.investor.finance.infrastructure.dto.DepositResponseDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * The deposit projection as Finance really sends it, read into the domain.
 *
 * The shapes here are copied from the wire during the end-to-end run of the top-up
 * flow: a declined charge is FAILED with a `failureReason`; an expired Checkout
 * session is CANCELLED with the reason in `cancellationReason` and `failureReason`
 * null. The failure screen must say the right thing for both.
 */
class FinanceMappersTest {

    @Test
    fun aFailedDepositKeepsItsFailureReason() {
        val deposit = dto(status = "FAILED", failureReason = "DECLINED").toDomain()

        assertEquals(DepositStatus.FAILED, deposit.status)
        assertEquals(DepositFailureReason.DECLINED, deposit.failureReason)
        assertNull(deposit.cancellationReason)
        assertEquals(DepositFailureReason.DECLINED, deposit.outcomeReason)
    }

    @Test
    fun anExpiredSessionIsCancelledAndTheOutcomeReasonSaysExpired() {
        val deposit = dto(status = "CANCELLED", cancellationReason = "EXPIRED").toDomain()

        assertEquals(DepositStatus.CANCELLED, deposit.status)
        assertNull(deposit.failureReason)
        assertEquals(DepositFailureReason.EXPIRED, deposit.cancellationReason)
        assertEquals(DepositFailureReason.EXPIRED, deposit.outcomeReason)
    }

    @Test
    fun aFailureReasonWinsOverACancellationReasonWhenBothArrive() {
        val deposit = dto(
            status = "FAILED",
            failureReason = "PROVIDER_ERROR",
            cancellationReason = "EXPIRED",
        ).toDomain()

        assertEquals(DepositFailureReason.PROVIDER_ERROR, deposit.outcomeReason)
    }

    @Test
    fun unknownReasonsBecomeUnknownNotACrash() {
        val deposit = dto(status = "CANCELLED", cancellationReason = "RISK_BLOCKED").toDomain()

        assertEquals(DepositFailureReason.UNKNOWN, deposit.cancellationReason)
        assertEquals(DepositFailureReason.UNKNOWN, deposit.outcomeReason)
    }

    @Test
    fun aPendingDepositHasNoOutcomeReason() {
        val deposit = dto(status = "PENDING").toDomain()

        assertNull(deposit.outcomeReason)
    }

    @Test
    fun anUnknownStatusIsTreatedAsStillInFlight() {
        val deposit = dto(status = "SETTLING").toDomain()

        assertEquals(DepositStatus.UNKNOWN, deposit.status)
    }

    private fun dto(
        status: String,
        failureReason: String? = null,
        cancellationReason: String? = null,
    ) = DepositResponseDto(
        depositId = "01a0a7bb-5540-70a4-8fdc-fe62e9336306",
        accountId = "01a0a7b7-107c-7a5b-8ad2-b68d066a294f",
        amountMinor = 100_000,
        currency = "PEN",
        provider = "STRIPE",
        status = status,
        actionUrl = "https://checkout.stripe.com/c/pay/cs_test_a1",
        failureReason = failureReason,
        cancellationReason = cancellationReason,
        createdAt = "2026-09-16T01:00:24.984Z",
        updatedAt = "2026-09-16T01:04:02.101Z",
    )
}
