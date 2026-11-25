package com.liquilabs.vankoo.investor.investment.infrastructure

import com.liquilabs.vankoo.investor.investment.domain.model.PartitionStatus
import com.liquilabs.vankoo.investor.investment.domain.model.Portfolio
import com.liquilabs.vankoo.investor.investment.domain.model.PortfolioPosition
import com.liquilabs.vankoo.investor.investment.domain.model.PositionState
import com.liquilabs.vankoo.investor.investment.infrastructure.dto.InvestorAuctionDto
import kotlinx.datetime.LocalDate
import kotlin.time.ExperimentalTime

/** Flattens auctions × partitions into positions, newest purchase first. */
@OptIn(ExperimentalTime::class)
internal fun List<InvestorAuctionDto>.toPortfolio(): Portfolio = Portfolio(
    flatMap { auction ->
        val dueDate = LocalDate.parse(auction.dueDate)
        auction.myInvestments.map { partition ->
            val investment = partition.toDomain()
            PortfolioPosition(
                partitionId = investment.partitionId,
                auctionId = auction.auctionId,
                payerName = auction.payerName,
                dueDate = dueDate,
                invested = investment.amount,
                expectedReturn = investment.expectedReturn,
                returnRatePct = investment.returnRatePct,
                state = positionState(investment.status, auction.status),
                purchasedAt = investment.purchasedAt,
            )
        }
    }.sortedByDescending { it.purchasedAt },
)

/**
 * The partition decides first; only an ACTIVE one looks at the auction. An auction
 * that is still raising money is [PositionState.Funding]; once funded or closed it is
 * waiting for the payer. A status this build does not know counts as waiting: the
 * money is committed either way.
 */
internal fun positionState(partition: PartitionStatus, auctionStatus: String): PositionState =
    when (partition) {
        PartitionStatus.Paid -> PositionState.Collected
        PartitionStatus.Defaulted -> PositionState.Defaulted
        PartitionStatus.Cancelled -> PositionState.Cancelled
        PartitionStatus.Active, PartitionStatus.Unknown -> when (auctionStatus) {
            "PUBLISHED", "FUNDING" -> PositionState.Funding
            "CANCELLED", "EXPIRED" -> PositionState.Cancelled
            else -> PositionState.AwaitingPayment
        }
    }
