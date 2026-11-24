package com.liquilabs.vankoo.investor.investment.domain.model

import kotlinx.datetime.LocalDate
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * One share the investor bought, with the auction it belongs to.
 *
 * A position per partition, not per auction: investing twice in the same invoice is
 * two purchases at two moments, and Investment keeps them apart too.
 */
@OptIn(ExperimentalTime::class)
data class PortfolioPosition(
    val partitionId: String,
    val auctionId: String,
    val payerName: String,
    val dueDate: LocalDate,
    val invested: Money,
    /** What the share collects at maturity, profit included. */
    val expectedReturn: Money,
    /** The return over the term, in percentage points. */
    val returnRatePct: Double,
    val state: PositionState,
    val purchasedAt: Instant?,
)

/**
 * Where a share is, as the investor reads it, from the partition and its auction.
 *
 * Investment's partition only says ACTIVE, PAID, DEFAULTED or CANCELLED. ACTIVE is
 * split by the auction because "still raising money" and "funded, waiting for the
 * payer" are different waits, and the second is the one that ends in a payment.
 */
enum class PositionState {
    /** The auction is still taking money. */
    Funding,

    /** Funded: the money went to the MYPE and the share waits for the payer. */
    AwaitingPayment,

    /** The payer paid and the share collected. */
    Collected,

    /** The payer did not pay. */
    Defaulted,

    /** The auction was cancelled or expired and the share came back. */
    Cancelled,
}

/**
 * Everything the investor owns, and the totals the home and «Mis inversiones» show.
 *
 * [invested] and [expectedReturn] are about the money that is out right now — shares
 * still in auction or waiting for the payer — so the second is always the first plus
 * its profit, as the mockup's panel reads. What already came back, or never left, is
 * in [byState] and the list, not in those two figures.
 */
data class Portfolio(val positions: List<PortfolioPosition>) {

    private val outstanding: List<PortfolioPosition> =
        positions.filter { it.state == PositionState.Funding || it.state == PositionState.AwaitingPayment }

    /** Shares that count as investments: all but the ones whose money came back. */
    val count: Int get() = positions.count { it.state != PositionState.Cancelled }

    /** The money invested right now. */
    val invested: Money get() = outstanding.total { it.invested }

    /** What that money collects at maturity, profit included. */
    val expectedReturn: Money get() = outstanding.total { it.expectedReturn }

    /** Invested amount and count by state, in the order the chart draws them. */
    val byState: List<StateSlice>
        get() = PositionState.entries.mapNotNull { state ->
            val inState = positions.filter { it.state == state }
            if (inState.isEmpty()) null
            else StateSlice(state, inState.size, inState.total { it.invested })
        }

    val isEmpty: Boolean get() = positions.isEmpty()

    private fun List<PortfolioPosition>.total(amount: (PortfolioPosition) -> Money): Money =
        Money(sumOf { amount(it).amountMinor }, firstOrNull()?.let(amount)?.currency ?: Currency.PEN)
}

data class StateSlice(val state: PositionState, val count: Int, val invested: Money)
