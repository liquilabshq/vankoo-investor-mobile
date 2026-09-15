package com.liquilabs.vankoo.investor.investment.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.TrendingUp
import com.liquilabs.vankoo.investor.core.designsystem.VankooSpacing
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooCard
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooEmptyState
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooMobileHeader
import org.jetbrains.compose.resources.stringResource
import vankoo.shared.generated.resources.Res
import vankoo.shared.generated.resources.app_name
import vankoo.shared.generated.resources.market_title
import vankoo.shared.generated.resources.placeholder_body
import vankoo.shared.generated.resources.placeholder_title

/**
 * Stand-in for the marketplace.
 *
 * The tab exists so the bar matches the mockups; the screen behind it is the next
 * slice, against `GET /api/v1/auctions/marketplace`. Until then it says so.
 */
@Composable
fun MarketScreen() {
    val colors = VankooTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceBase),
    ) {
        VankooMobileHeader(title = stringResource(Res.string.app_name))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(VankooSpacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(VankooSpacing.s16),
        ) {
            Text(
                text = stringResource(Res.string.market_title),
                style = VankooTheme.typography.h1,
                color = colors.textPrimary,
            )
            VankooCard {
                VankooEmptyState(
                    icon = Lucide.TrendingUp,
                    title = stringResource(Res.string.placeholder_title),
                    description = stringResource(Res.string.placeholder_body),
                )
            }
        }
    }
}
