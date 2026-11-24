package com.liquilabs.vankoo.investor.investment.infrastructure.dto

import kotlinx.serialization.Serializable

/**
 * One row of `GET /api/v1/auctions/investor/{investorId}`: the auction, trimmed to
 * what the portfolio shows, and the caller's own partitions in it (`myInvestments`).
 *
 * Its own class rather than [AuctionDetailsDto] with one more field: the list only
 * needs a handful of the auction's fields, and the detail screen should not learn
 * about a field it never receives.
 */
@Serializable
data class InvestorAuctionDto(
    val auctionId: String,
    val status: String,
    val payerName: String,
    val dueDate: String,
    val currency: String,
    val myInvestments: List<InvestmentResponseDto> = emptyList(),
)
