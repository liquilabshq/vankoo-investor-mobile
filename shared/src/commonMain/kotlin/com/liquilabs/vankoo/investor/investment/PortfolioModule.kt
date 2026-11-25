package com.liquilabs.vankoo.investor.investment

import com.liquilabs.vankoo.investor.investment.application.GetPortfolio
import com.liquilabs.vankoo.investor.investment.domain.repository.PortfolioRepository
import com.liquilabs.vankoo.investor.investment.infrastructure.HttpPortfolioRepository
import com.liquilabs.vankoo.investor.investment.infrastructure.PortfolioApi
import com.liquilabs.vankoo.investor.investment.presentation.portfolio.MyInvestmentsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * The investor's portfolio: «Mis inversiones» and the figures the home shows.
 *
 * A module of its own, next to [investmentModule] rather than inside it, so the two
 * can change apart.
 */
val portfolioModule = module {
    single { PortfolioApi(client = get()) }
    single<PortfolioRepository> { HttpPortfolioRepository(get()) }
    factory { GetPortfolio(get()) }
    viewModelOf(::MyInvestmentsViewModel)
}
