package com.liquilabs.vankoo.investor.investment.domain.repository

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.investment.domain.model.AuctionDetail
import com.liquilabs.vankoo.investor.investment.domain.model.MarketplaceFilter
import com.liquilabs.vankoo.investor.investment.domain.model.MarketplacePage

interface AuctionRepository {
    /**
     * A page of auctions open for investment.
     *
     * An empty market is a 200 with no rows, never a 404: the endpoint answers for
     * the whole marketplace and not for a resource that may be missing.
     */
    suspend fun getMarketplace(
        filter: MarketplaceFilter,
        page: Int,
        size: Int,
    ): AppResult<MarketplacePage>

    /** One auction in full. Fails with `AppError.Server(404)` once the id stops resolving. */
    suspend fun getAuction(auctionId: String): AppResult<AuctionDetail>
}
