package com.liquilabs.vankoo.investor.investment.infrastructure

import com.liquilabs.vankoo.investor.core.network.safeApiCall
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.investment.domain.model.InvestmentFailure
import com.liquilabs.vankoo.investor.investment.infrastructure.dto.InvestorAuctionDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get

/**
 * The investor's side of Investment: the auctions they took part in.
 *
 * Apart from [InvestmentApi] so the portfolio can grow without touching the
 * marketplace and the purchase, which other work is changing in parallel.
 */
class PortfolioApi(private val client: HttpClient) {
    suspend fun getInvestorAuctions(investorId: String): AppResult<List<InvestorAuctionDto>> =
        safeApiCall(InvestmentFailure::fromCode) {
            client.get("/investment/api/v1/auctions/investor/$investorId")
        }
}
