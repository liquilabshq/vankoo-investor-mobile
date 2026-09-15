package com.liquilabs.vankoo.investor.finance.presentation.topup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.liquilabs.vankoo.investor.core.designsystem.VankooSpacing
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooButton
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooButtonVariant
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooCard
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooMobileHeader
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooMoneyPanel
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooNotice
import com.liquilabs.vankoo.investor.core.format.MoneyFormat
import com.liquilabs.vankoo.investor.finance.presentation.financeMessage
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import vankoo.shared.generated.resources.Res
import vankoo.shared.generated.resources.common_back
import vankoo.shared.generated.resources.top_up_pending_balance_label
import vankoo.shared.generated.resources.top_up_pending_body
import vankoo.shared.generated.resources.top_up_pending_cancel
import vankoo.shared.generated.resources.top_up_pending_go_to_bank
import vankoo.shared.generated.resources.top_up_pending_label
import vankoo.shared.generated.resources.top_up_pending_no_browser
import vankoo.shared.generated.resources.top_up_pending_preparing
import vankoo.shared.generated.resources.top_up_pending_title
import vankoo.shared.generated.resources.top_up_title_short

/**
 * «Confirma con tu banco» — `MK · Recargar · Autenticación del banco`.
 *
 * The button is the wait: it spins until Finance has Stripe's URL, then sends the
 * person out to it. When they come back the polling resumes and decides where this
 * ends — the wallet on SUCCEEDED, the failure screen on FAILED or CANCELLED.
 *
 * «Cancelar la recarga» only leaves: Finance has no route to cancel a deposit. The
 * one left behind stays PENDING until Stripe's session expires and the webhook
 * closes it, which is a fact about the backend and not a bug here.
 */
@Composable
fun TopUpPendingScreen(
    depositId: String,
    onCompleted: () -> Unit,
    onFailed: (depositId: String) -> Unit,
    onCancelled: () -> Unit,
    viewModel: TopUpPendingViewModel = koinViewModel { parametersOf(depositId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleStartEffect(viewModel) {
        viewModel.startPolling()
        onStopOrDispose { viewModel.stopPolling() }
    }

    LaunchedEffect(viewModel) {
        viewModel.outcome.collect { outcome ->
            when (outcome) {
                TopUpOutcome.Completed -> onCompleted()
                is TopUpOutcome.Failed -> onFailed(outcome.depositId)
            }
        }
    }

    val colors = VankooTheme.colors
    val type = VankooTheme.typography
    val symbol = TopUpPendingViewModel.CURRENCY.symbol
    val deposit = state.deposit

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceBase),
    ) {
        VankooMobileHeader(
            title = stringResource(Res.string.top_up_title_short),
            onBack = onCancelled,
            backContentDescription = stringResource(Res.string.common_back),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(VankooSpacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(VankooSpacing.s16),
        ) {
            Text(
                text = stringResource(Res.string.top_up_pending_title),
                style = type.h1,
                color = colors.textPrimary,
            )

            VankooMoneyPanel(
                primaryLabel = stringResource(Res.string.top_up_pending_label),
                primaryValue = deposit?.let { MoneyFormat.format(it.amount.amountMinor, symbol) } ?: "—",
                secondaryLabel = stringResource(Res.string.top_up_pending_balance_label),
                secondaryValue = state.balanceMinor?.let { MoneyFormat.format(it, symbol) } ?: "—",
            )

            VankooCard(verticalGap = VankooSpacing.s16) {
                Text(
                    text = stringResource(Res.string.top_up_pending_body),
                    style = type.body,
                    color = colors.textMuted,
                )

                state.error?.let { error -> VankooNotice(text = error.financeMessage()) }
                if (state.couldNotOpenBrowser) {
                    VankooNotice(text = stringResource(Res.string.top_up_pending_no_browser))
                }

                VankooButton(
                    text = stringResource(
                        if (state.canGoToBank) Res.string.top_up_pending_go_to_bank
                        else Res.string.top_up_pending_preparing
                    ),
                    onClick = viewModel::onGoToBank,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.canGoToBank,
                    loading = !state.canGoToBank && state.error == null,
                )
                VankooButton(
                    text = stringResource(Res.string.top_up_pending_cancel),
                    onClick = onCancelled,
                    modifier = Modifier.fillMaxWidth(),
                    variant = VankooButtonVariant.Ghost,
                )
            }
        }
    }
}
