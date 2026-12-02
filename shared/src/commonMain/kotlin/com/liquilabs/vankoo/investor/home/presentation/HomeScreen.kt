package com.liquilabs.vankoo.investor.home.presentation

import androidx.compose.foundation.background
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
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.TrendingUp
import com.liquilabs.vankoo.investor.core.designsystem.VankooSize
import com.liquilabs.vankoo.investor.core.designsystem.VankooSpacing
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooButton
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooButtonVariant
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooCard
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooEmptyState
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooMobileHeader
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooMoneyPanel
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooNotice
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooNoticeTone
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooTextLink
import com.liquilabs.vankoo.investor.core.format.MoneyFormat
import com.liquilabs.vankoo.investor.investment.presentation.components.AuctionCard
import com.liquilabs.vankoo.investor.investment.presentation.investmentMessage
import com.liquilabs.vankoo.investor.investment.presentation.portfolio.PortfolioSummaryCard
import com.liquilabs.vankoo.investor.investment.presentation.portfolio.PositionList
import com.liquilabs.vankoo.investor.profile.domain.model.KycStage
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import vankoo.shared.generated.resources.Res
import vankoo.shared.generated.resources.app_name
import vankoo.shared.generated.resources.home_available_label
import vankoo.shared.generated.resources.home_empty_body
import vankoo.shared.generated.resources.home_empty_cta
import vankoo.shared.generated.resources.home_empty_title
import vankoo.shared.generated.resources.home_expected_caption
import vankoo.shared.generated.resources.home_invested_caption_empty
import vankoo.shared.generated.resources.home_invested_label
import vankoo.shared.generated.resources.home_investments_all
import vankoo.shared.generated.resources.home_investments_title
import vankoo.shared.generated.resources.home_kyc_notice_body
import vankoo.shared.generated.resources.home_kyc_notice_title
import vankoo.shared.generated.resources.home_kyc_rejected_body
import vankoo.shared.generated.resources.home_kyc_review_body
import vankoo.shared.generated.resources.home_opportunities_all
import vankoo.shared.generated.resources.home_opportunities_title
import vankoo.shared.generated.resources.home_retry
import vankoo.shared.generated.resources.home_top_up
import vankoo.shared.generated.resources.profile_complete_cta
import vankoo.shared.generated.resources.profile_see_status

/**
 * «Inicio», as `APP · Mockups › Inicio · Con datos` and `· Vacío`.
 *
 * The money panel, the last three shares and two auctions closing soon. Two additions
 * to the mockup, both marked PENDIENTE DE DISEÑO: the portfolio summary with its chart
 * (count, amount and states, which the task for this screen asks for), and the KYC
 * notice while the investor is not verified. The first time the home finds an empty
 * profile it opens the onboarding by itself, once.
 */
@Composable
fun HomeScreen(
    onOpenKyc: () -> Unit,
    onTopUp: () -> Unit,
    onOpenMarket: () -> Unit,
    onOpenMyInvestments: () -> Unit,
    onOpenAuction: (String) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    LaunchedEffect(state.kycStage) { if (viewModel.shouldOfferKyc()) onOpenKyc() }

    val colors = VankooTheme.colors
    val type = VankooTheme.typography
    val portfolio = state.portfolio
    val symbol = portfolio.invested.currency.symbol

    Column(modifier = Modifier.fillMaxSize().background(colors.surfaceBase)) {
        VankooMobileHeader(title = stringResource(Res.string.app_name))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(VankooSpacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(VankooSpacing.s16),
        ) {
            if (!state.loaded) {
                Box(Modifier.fillMaxWidth().padding(vertical = VankooSpacing.s48), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.actionPrimaryBg)
                }
                return@Column
            }

            VankooMoneyPanel(
                primaryLabel = stringResource(Res.string.home_invested_label),
                primaryValue = MoneyFormat.format(portfolio.invested.amountMinor, symbol),
                primaryCaption = if (portfolio.count == 0) {
                    stringResource(Res.string.home_invested_caption_empty)
                } else {
                    stringResource(
                        Res.string.home_expected_caption,
                        MoneyFormat.format(portfolio.expectedReturn.amountMinor, symbol),
                    )
                },
                secondaryLabel = stringResource(Res.string.home_available_label),
                secondaryValue = MoneyFormat.format(state.availableMinor, symbol),
                action = {
                    VankooButton(
                        text = stringResource(Res.string.home_top_up),
                        onClick = onTopUp,
                        modifier = Modifier.fillMaxWidth(),
                        height = VankooSize.controlMd,
                    )
                },
            )

            when (state.kycStage) {
                KycStage.NotStarted, KycStage.Rejected -> {
                    val rejected = state.kycStage == KycStage.Rejected
                    VankooNotice(
                        title = stringResource(Res.string.home_kyc_notice_title),
                        text = stringResource(
                            if (rejected) Res.string.home_kyc_rejected_body else Res.string.home_kyc_notice_body,
                        ),
                        tone = if (rejected) VankooNoticeTone.Error else VankooNoticeTone.Warning,
                    )
                    VankooButton(
                        text = stringResource(
                            if (rejected) Res.string.profile_see_status else Res.string.profile_complete_cta,
                        ),
                        onClick = onOpenKyc,
                        modifier = Modifier.fillMaxWidth(),
                        variant = VankooButtonVariant.Ghost,
                        height = VankooSize.controlMd,
                    )
                }
                KycStage.InReview -> VankooNotice(
                    text = stringResource(Res.string.home_kyc_review_body),
                    tone = VankooNoticeTone.Info,
                )
                KycStage.Verified, null -> Unit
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
                    VankooCard(contentPadding = VankooSpacing.s16, verticalGap = VankooSpacing.s16) {
                        VankooEmptyState(
                            icon = Lucide.TrendingUp,
                            title = stringResource(Res.string.home_empty_title),
                            description = stringResource(Res.string.home_empty_body),
                            modifier = Modifier.padding(vertical = VankooSpacing.s8),
                        )
                        VankooButton(
                            text = stringResource(Res.string.home_empty_cta),
                            onClick = onOpenMarket,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                PortfolioSummaryCard(portfolio)
                SectionHeader(Res.string.home_investments_title, Res.string.home_investments_all, onOpenMyInvestments)
                PositionList(
                    positions = portfolio.positions.take(HomeViewModel.RECENT_POSITIONS),
                    onPositionClick = { onOpenAuction(it.auctionId) },
                )
            }

            if (state.opportunities.isNotEmpty()) {
                SectionHeader(Res.string.home_opportunities_title, Res.string.home_opportunities_all, onOpenMarket)
                state.opportunities.forEach { auction ->
                    AuctionCard(auction = auction, onClick = { onOpenAuction(auction.auctionId) })
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: StringResource, action: StringResource, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = VankooSpacing.s8),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(title), style = VankooTheme.typography.h3, color = VankooTheme.colors.textPrimary)
        VankooTextLink(text = stringResource(action), onClick = onAction)
    }
}
