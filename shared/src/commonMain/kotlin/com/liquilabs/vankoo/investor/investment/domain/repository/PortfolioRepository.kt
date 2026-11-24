package com.liquilabs.vankoo.investor.investment.domain.repository

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.investment.domain.model.Portfolio

interface PortfolioRepository {
    /**
     * Every share [investorId] bought. Investment refuses the call unless the id is
     * the one in the caller's token, so this is always "my portfolio".
     */
    suspend fun getPortfolio(investorId: String): AppResult<Portfolio>
}
