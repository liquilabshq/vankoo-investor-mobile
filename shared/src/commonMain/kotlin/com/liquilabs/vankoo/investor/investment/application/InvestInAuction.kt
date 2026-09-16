package com.liquilabs.vankoo.investor.investment.application

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.investment.domain.model.Investment
import com.liquilabs.vankoo.investor.investment.domain.model.Money
import com.liquilabs.vankoo.investor.investment.domain.repository.AuctionRepository

/**
 * Buys a share of an auction.
 *
 * It does not debit anything, and today nothing else does either: Investment never
 * calls Finance. The wallet keeps whatever it had and the same money can be invested
 * again. The confirm screen says so out loud; this is the line to change when a debit
 * exists, because it is the only place that knows an investment is being made.
 */
class InvestInAuction(private val auctions: AuctionRepository) {
    suspend operator fun invoke(
        auctionId: String,
        investorId: String,
        amount: Money,
        transactionId: String,
    ): AppResult<Investment> = auctions.invest(auctionId, investorId, amount, transactionId)
}
