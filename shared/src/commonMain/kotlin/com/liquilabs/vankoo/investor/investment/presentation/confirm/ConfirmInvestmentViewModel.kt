package com.liquilabs.vankoo.investor.investment.presentation.confirm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.liquilabs.vankoo.investor.core.format.MoneyFormat
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.iam.application.ObserveSession
import com.liquilabs.vankoo.investor.investment.application.GetAuction
import com.liquilabs.vankoo.investor.investment.application.InvestInAuction
import com.liquilabs.vankoo.investor.investment.domain.model.Currency
import com.liquilabs.vankoo.investor.investment.domain.model.Money
import com.liquilabs.vankoo.investor.investment.domain.repository.InvestorBalance
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * «¿Cuánto quieres invertir?».
 *
 * It reads the auction again rather than trusting what the detail screen held: the
 * number that matters here is what is left to fund, and that is exactly what other
 * people are changing while this screen is open. The wallet is read beside it, in
 * parallel, because neither answer depends on the other.
 *
 * The transaction id is minted once per attempt and only spent on success — the same
 * bargain the top-up makes with its Idempotency-Key. `Auction.addInvestment` treats it
 * as one: a second send under the same id replays the partition already bought instead
 * of buying another, and is refused outright if the amount changed. So a tap that
 * times out can be tapped again without buying twice.
 */
@OptIn(ExperimentalUuidApi::class)
class ConfirmInvestmentViewModel(
    private val auctionId: String,
    private val observeSession: ObserveSession,
    private val getAuction: GetAuction,
    private val investorBalance: InvestorBalance,
    private val investInAuction: InvestInAuction,
) : ViewModel() {

    private val _state = MutableStateFlow(ConfirmInvestmentUiState())
    val state = _state.asStateFlow()

    private var transactionId: String = Uuid.random().toString()

    fun load() {
        viewModelScope.launch {
            val accountId = observeSession().first()?.user?.id ?: return@launch

            val (auction, balance) = coroutineScope {
                val auctionResult = async { getAuction(auctionId) }
                val balanceResult = async { investorBalance.of(accountId, CURRENCY) }
                auctionResult.await() to balanceResult.await()
            }

            _state.update { current ->
                current.copy(
                    loaded = true,
                    auction = (auction as? AppResult.Success)?.data ?: current.auction,
                    // A wallet that has never been opened is 404 and arrives as a null
                    // balance, which is zero to spend — not an unknown.
                    balanceMinor = (balance as? AppResult.Success)?.data ?: 0L,
                    error = (auction as? AppResult.Failure)?.error ?: current.error,
                )
            }
        }
    }

    fun onAmountChange(value: String) {
        // Only what could still become an amount gets in; a letter is dropped rather
        // than shown and then flagged.
        if (value.isNotEmpty() && MoneyFormat.parseMinor(value) == null) return
        _state.update { it.copy(amountText = value, error = null) }
    }

    /** «Invertir S/ 3,200 en su lugar»: drops the amount to what can actually be paid. */
    fun useAffordableAmount() {
        val affordable = _state.value.affordableMinor ?: return
        _state.update {
            it.copy(amountText = MoneyFormat.format(affordable, symbol = "").trim(), error = null)
        }
    }

    fun onSubmit() {
        val current = _state.value
        val amountMinor = current.amountMinor ?: return
        if (!current.canSubmit) return

        viewModelScope.launch {
            val investorId = observeSession().first()?.user?.id ?: return@launch
            _state.update { it.copy(submitting = true, error = null) }

            val result = investInAuction(
                auctionId = auctionId,
                investorId = investorId,
                amount = Money(amountMinor, CURRENCY),
                transactionId = transactionId,
            )

            when (result) {
                is AppResult.Success -> {
                    transactionId = Uuid.random().toString()
                    _state.update { it.copy(submitting = false, done = result.data) }
                }

                is AppResult.Failure -> _state.update {
                    it.copy(submitting = false, error = result.error)
                }
            }
        }
    }

    companion object {
        /** Soles only, like the wallet. Nothing in the app holds a second currency yet. */
        val CURRENCY = Currency.PEN
    }
}
