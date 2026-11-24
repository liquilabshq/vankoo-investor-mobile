package com.liquilabs.vankoo.investor.investment.domain

import com.liquilabs.vankoo.investor.investment.domain.model.Currency
import com.liquilabs.vankoo.investor.investment.domain.model.Money
import com.liquilabs.vankoo.investor.investment.domain.model.Portfolio
import com.liquilabs.vankoo.investor.investment.domain.model.PortfolioPosition
import com.liquilabs.vankoo.investor.investment.domain.model.PositionState
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class PortfolioTest {

    private fun position(state: PositionState, invested: Long, expected: Long) = PortfolioPosition(
        partitionId = "p-$state-$invested",
        auctionId = "a",
        payerName = "Pagador",
        dueDate = LocalDate(2026, 12, 30),
        invested = Money(invested, Currency.PEN),
        expectedReturn = Money(expected, Currency.PEN),
        returnRatePct = 10.0,
        state = state,
        purchasedAt = null,
    )

    private val portfolio = Portfolio(
        listOf(
            position(PositionState.Funding, 100_00, 110_00),
            position(PositionState.AwaitingPayment, 200_00, 220_00),
            position(PositionState.Collected, 300_00, 330_00),
            position(PositionState.Cancelled, 400_00, 440_00),
        ),
    )

    @Test
    fun cancelledSharesAreListedButNeverCounted() {
        assertEquals(3, portfolio.count)
        assertEquals(4, portfolio.positions.size)
    }

    @Test
    fun investedAndExpectedAreTheMoneyOutRightNow() {
        // Funding + awaiting payment only: collected and returned money is not "invested".
        assertEquals(300_00, portfolio.invested.amountMinor)
        assertEquals(330_00, portfolio.expectedReturn.amountMinor)
    }

    @Test
    fun theSlicesFollowTheStateOrderAndSkipEmptyStates() {
        val slices = portfolio.byState
        assertEquals(
            listOf(PositionState.Funding, PositionState.AwaitingPayment, PositionState.Collected, PositionState.Cancelled),
            slices.map { it.state },
        )
        assertEquals(1, slices.first().count)
        assertEquals(100_00, slices.first().invested.amountMinor)
    }

    @Test
    fun anEmptyPortfolioIsZeroInSoles() {
        val empty = Portfolio(emptyList())
        assertTrue(empty.isEmpty)
        assertEquals(Money(0, Currency.PEN), empty.invested)
        assertTrue(empty.byState.isEmpty())
    }
}
