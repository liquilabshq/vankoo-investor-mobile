package com.liquilabs.vankoo.investor.finance.presentation.topup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.liquilabs.vankoo.investor.core.platform.UrlOpener
import com.liquilabs.vankoo.investor.core.result.AppError
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.iam.application.ObserveSession
import com.liquilabs.vankoo.investor.finance.application.GetDeposit
import com.liquilabs.vankoo.investor.finance.application.GetWallet
import com.liquilabs.vankoo.investor.finance.domain.model.Currency
import com.liquilabs.vankoo.investor.finance.domain.model.Deposit
import com.liquilabs.vankoo.investor.finance.domain.model.DepositStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** What the waiting screen knows. */
data class TopUpPendingUiState(
    val deposit: Deposit? = null,
    val balanceMinor: Long? = null,
    /** The browser could not be opened: nothing on the device handles the URL. */
    val couldNotOpenBrowser: Boolean = false,
    val error: AppError? = null,
) {
    val canGoToBank: Boolean
        get() = deposit?.canProceedToProvider == true
}

/** How the wait ended. */
sealed interface TopUpOutcome {
    data object Completed : TopUpOutcome
    data class Failed(val depositId: String) : TopUpOutcome
}

/**
 * Waits on one deposit: first for Stripe's page to exist, then for the bank's answer.
 *
 * It polls rather than listens because Finance has no push channel to a phone, and
 * the two things it waits for both arrive as changes to the projection: the action
 * URL a beat after the 202, and the terminal status after the webhook. Polling runs
 * only while the screen is started — the screen says when — so the app in the
 * background, or behind Stripe's page in the browser, does not keep asking.
 */
class TopUpPendingViewModel(
    private val depositId: String,
    private val observeSession: ObserveSession,
    private val getDeposit: GetDeposit,
    private val getWallet: GetWallet,
    private val urlOpener: UrlOpener,
) : ViewModel() {

    private val _state = MutableStateFlow(TopUpPendingUiState())
    val state = _state.asStateFlow()

    private val outcomeEvents = Channel<TopUpOutcome>(Channel.BUFFERED)
    val outcome = outcomeEvents.receiveAsFlow()

    private var polling: Job? = null

    init {
        viewModelScope.launch {
            val accountId = observeSession().first()?.user?.id ?: return@launch
            val result = getWallet(accountId, CURRENCY)
            if (result is AppResult.Success) {
                _state.update { it.copy(balanceMinor = result.data?.balance?.amountMinor ?: 0L) }
            }
        }
    }

    fun startPolling() {
        if (polling?.isActive == true) return
        polling = viewModelScope.launch {
            while (isActive) {
                when (val result = getDeposit(depositId)) {
                    is AppResult.Success -> {
                        val deposit = result.data
                        _state.update { it.copy(deposit = deposit, error = null) }
                        when (deposit.status) {
                            DepositStatus.SUCCEEDED -> {
                                outcomeEvents.send(TopUpOutcome.Completed)
                                return@launch
                            }

                            DepositStatus.FAILED, DepositStatus.CANCELLED -> {
                                outcomeEvents.send(TopUpOutcome.Failed(depositId))
                                return@launch
                            }

                            else -> Unit
                        }
                    }

                    is AppResult.Failure -> _state.update { it.copy(error = result.error) }
                }
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    fun stopPolling() {
        polling?.cancel()
        polling = null
    }

    fun onGoToBank() {
        val url = _state.value.deposit?.actionUrl ?: return
        val opened = urlOpener.open(url)
        _state.update { it.copy(couldNotOpenBrowser = !opened) }
    }

    companion object {
        val CURRENCY = Currency.PEN

        /** Fast enough that the URL feels immediate; slow enough not to hammer Finance. */
        const val POLL_INTERVAL_MS = 2_000L
    }
}
