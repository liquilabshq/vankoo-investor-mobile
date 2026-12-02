package com.liquilabs.vankoo.investor.investment.infrastructure

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.core.result.map
import com.liquilabs.vankoo.investor.investment.domain.model.Portfolio
import com.liquilabs.vankoo.investor.investment.domain.repository.PortfolioRepository

class HttpPortfolioRepository(private val api: PortfolioApi) : PortfolioRepository {
    override suspend fun getPortfolio(investorId: String): AppResult<Portfolio> =
        api.getInvestorAuctions(investorId).map { it.toPortfolio() }
}
