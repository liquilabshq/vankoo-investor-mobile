package com.liquilabs.vankoo.investor.investment.presentation.portfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.ChartPie
import com.composables.icons.lucide.Lucide
import com.liquilabs.vankoo.investor.core.designsystem.VankooSize
import com.liquilabs.vankoo.investor.core.designsystem.VankooSpacing
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooButton
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooButtonVariant
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooCard
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooChip
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooEmptyState
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooMobileHeader
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooMoneyPanel
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooNotice
import com.liquilabs.vankoo.investor.core.format.MoneyFormat
import com.liquilabs.vankoo.investor.investment.presentation.investmentMessage
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import vankoo.shared.generated.resources.Res
import vankoo.shared.generated.resources.home_expected_caption
import vankoo.shared.generated.resources.home_invested_label
import vankoo.shared.generated.resources.home_retry
import vankoo.shared.generated.resources.my_investments_empty_body
import vankoo.shared.generated.resources.my_investments_empty_filter
import vankoo.shared.generated.resources.my_investments_empty_title
import vankoo.shared.generated.resources.my_investments_filter_all
import vankoo.shared.generated.resources.my_investments_title
import vankoo.shared.generated.resources.tab_home

/**
 * «Mis inversiones» (US12): every share, the totals, the split by state and a filter.
 *
 * PENDIENTE DE DISEÑO: there is no mockup for this screen. It reuses the pieces of
 * the home — the money panel, the summary bar, the list — so it reads as the home's
 * «Ver todas» opened up, with the state chips of the market on top of the list.
 */
@Composable
fun MyInvestmentsScreen(
    onBack: () -> Unit,
    onOpenAuction: (String) -> Unit,
    viewModel: MyInvestmentsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }

    val colors = VankooTheme.colors
    val type = VankooTheme.typography
    val portfolio = state.portfolio
    val symbol = portfolio.invested.currency.symbol

    Column(modifier = Modifier.fillMaxSize().background(colors.surfaceBase)) {
        VankooMobileHeader(
            title = stringResource(Res.string.tab_home),
            onBack = onBack,
            backContentDescription = stringResource(Res.string.tab_home),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(VankooSpacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(VankooSpacing.s16),
        ) {
            Text(stringResource(Res.string.my_investments_title), style = type.h1, color = colors.textPrimary)

            if (!state.loaded) {
                Box(Modifier.fillMaxWidth().padding(vertical = VankooSpacing.s48), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.actionPrimaryBg)
                }
                return@Column
            }

            state.error?.let { error ->
                VankooNotice(text = error.investmentMessage())
                VankooButton(
                    text = stringResource(Res.string.home_retry),
                    onClick = viewModel::refresh,
                    modifier = Modifier.fillMaxWidth(),
                    variant = VankooButtonVariant.Ghost,
                    height = VankooSize.controlMd,
                    loading = state.refreshing,
                )
            }

            if (portfolio.isEmpty) {
                if (state.error == null) {
                    VankooCard {
                        VankooEmptyState(
                            icon = Lucide.ChartPie,
                            title = stringResource(Res.string.my_investments_empty_title),
                            description = stringResource(Res.string.my_investments_empty_body),
                        )
                    }
                }
                return@Column
            }

            VankooMoneyPanel(
                primaryLabel = stringResource(Res.string.home_invested_label),
                primaryValue = MoneyFormat.format(portfolio.invested.amountMinor, symbol),
                primaryCaption = stringResource(
                    Res.string.home_expected_caption,
                    MoneyFormat.format(portfolio.expectedReturn.amountMinor, symbol),
                ),
            )

            PortfolioSummaryCard(portfolio)

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(VankooSpacing.s8),
            ) {
                VankooChip(
                    text = stringResource(Res.string.my_investments_filter_all),
                    onClick = { viewModel.onFilter(null) },
                    selected = state.filter == null,
                )
                state.filters.forEach { filter ->
                    VankooChip(
                        text = filter.label(),
                        onClick = { viewModel.onFilter(filter) },
                        selected = state.filter == filter,
                    )
                }
            }

            if (state.visible.isEmpty()) {
                Text(
                    text = stringResource(Res.string.my_investments_empty_filter),
                    style = type.body,
                    color = colors.textSecondary,
                )
            } else {
                PositionList(positions = state.visible, onPositionClick = { onOpenAuction(it.auctionId) })
            }
        }
    }
}
