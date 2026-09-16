package com.liquilabs.vankoo.investor.investment

import com.liquilabs.vankoo.investor.investment.application.GetAuction
import com.liquilabs.vankoo.investor.investment.application.GetMarketplace
import com.liquilabs.vankoo.investor.investment.domain.repository.AuctionRepository
import com.liquilabs.vankoo.investor.investment.infrastructure.HttpAuctionRepository
import com.liquilabs.vankoo.investor.investment.infrastructure.InvestmentApi
import com.liquilabs.vankoo.investor.investment.presentation.detail.AuctionDetailViewModel
import com.liquilabs.vankoo.investor.investment.presentation.market.MarketViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Everything the investment context needs to run: the marketplace and one auction.
 *
 * [InvestmentApi] takes only the client, not the config: Investment is reached
 * through the gateway like IAM, so there is no service address to pass it.
 *
 * The detail view model takes the auction id first, which is a route argument and not
 * a dependency, so it is declared with an explicit lambda — `viewModelOf` cannot tell
 * the two apart.
 */
val investmentModule = module {
    single { InvestmentApi(client = get()) }
    single<AuctionRepository> { HttpAuctionRepository(get()) }

    factory { GetMarketplace(get()) }
    factory { GetAuction(get()) }

    viewModelOf(::MarketViewModel)
    viewModel { (auctionId: String) -> AuctionDetailViewModel(auctionId, get()) }
}
