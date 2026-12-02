package com.liquilabs.vankoo.investor.investment.application

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.investment.domain.model.Portfolio
import com.liquilabs.vankoo.investor.investment.domain.repository.PortfolioRepository

/** The signed-in investor's shares, newest first. */
class GetPortfolio(private val portfolios: PortfolioRepository) {
    suspend operator fun invoke(investorId: String): AppResult<Portfolio> =
        portfolios.getPortfolio(investorId)
}
