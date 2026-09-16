package com.liquilabs.vankoo.investor.investment.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.liquilabs.vankoo.investor.core.navigation.MarketSection
import com.liquilabs.vankoo.investor.investment.presentation.detail.AuctionDetailScreen
import com.liquilabs.vankoo.investor.investment.presentation.market.MarketScreen

/**
 * The screens this context owns, nested under [MarketSection] so the shell can tell
 * they are all the market's.
 *
 * Nested for the same reason finance is: the bottom bar decides which tab is lit by
 * walking the destination's hierarchy, so a detail inside this graph keeps Mercado
 * highlighted instead of leaving the bar with nothing to point at.
 */
fun NavGraphBuilder.investmentGraph(navController: NavHostController) {
    navigation<MarketSection>(startDestination = MarketplaceRoute) {
        composable<MarketplaceRoute> {
            MarketScreen(
                onOpenAuction = { auctionId -> navController.navigate(AuctionDetailRoute(auctionId)) },
            )
        }

        composable<AuctionDetailRoute> { entry ->
            AuctionDetailScreen(
                auctionId = entry.toRoute<AuctionDetailRoute>().auctionId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
