package com.liquilabs.vankoo.investor.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.liquilabs.vankoo.investor.core.result.AppError
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.finance.application.GetWallet
import com.liquilabs.vankoo.investor.finance.domain.model.Currency
import com.liquilabs.vankoo.investor.iam.application.ObserveSession
import com.liquilabs.vankoo.investor.investment.application.GetMarketplace
import com.liquilabs.vankoo.investor.investment.application.GetPortfolio
import com.liquilabs.vankoo.investor.investment.domain.model.MarketplaceAuction
import com.liquilabs.vankoo.investor.investment.domain.model.MarketplaceFilter
import com.liquilabs.vankoo.investor.investment.domain.model.Portfolio
import com.liquilabs.vankoo.investor.profile.application.GetMyInvestorProfile
import com.liquilabs.vankoo.investor.profile.domain.model.KycStage
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val loaded: Boolean = false,
    val refreshing: Boolean = false,
    val portfolio: Portfolio = Portfolio(emptyList()),
    /** Minor units in soles; 0 while Finance has not opened a wallet. */
    val availableMinor: Long = 0,
    val opportunities: List<MarketplaceAuction> = emptyList(),
    /** Null when Profile could not be read: the home still works, it just says nothing about KYC. */
    val kycStage: KycStage? = null,
    /** The portfolio is the one read the home cannot do without. */
    val error: AppError? = null,
)

/**
 * The home: a summary of the other three tabs, read in parallel.
 *
 * It is the one place that reaches into several contexts — investment for the
 * portfolio and the market, finance for the balance, profile for the KYC stage — and
 * it does so through their use cases, never their repositories. Only the portfolio is
 * load-bearing: a failing wallet shows S/ 0.00 and a failing market hides its section,
 * so one service down does not blank the whole screen.
 */
class HomeViewModel(
    private val observeSession: ObserveSession,
    private val getPortfolio: GetPortfolio,
    private val getWallet: GetWallet,
    private val getMarketplace: GetMarketplace,
    private val getProfile: GetMyInvestorProfile,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state = _state.asStateFlow()

    /**
     * Set once the onboarding has been offered, so coming back from it with the
     * profile still empty lands on the home instead of bouncing straight back.
     */
    private var kycOffered = false

    fun refresh() {
        viewModelScope.launch {
            val userId = observeSession().first()?.user?.id ?: return@launch
            _state.update { it.copy(refreshing = true, error = null) }

            coroutineScope {
                val portfolio = async { getPortfolio(userId) }
                val wallet = async { getWallet(userId, Currency.PEN) }
                val market = async { getMarketplace(MarketplaceFilter.ClosingSoon, page = 0, size = OPPORTUNITIES) }
                val profile = async { getProfile() }

                val portfolioResult = portfolio.await()
                _state.update { current ->
                    current.copy(
                        loaded = true,
                        refreshing = false,
                        portfolio = (portfolioResult as? AppResult.Success)?.data ?: current.portfolio,
                        error = (portfolioResult as? AppResult.Failure)?.error,
                        availableMinor = (wallet.await() as? AppResult.Success)?.data?.balance?.amountMinor ?: 0,
                        opportunities = (market.await() as? AppResult.Success)?.data?.items.orEmpty(),
                        kycStage = (profile.await() as? AppResult.Success)?.data?.stage,
                    )
                }
            }
        }
    }

    /** True the first time the home learns the investor never started the KYC. */
    fun shouldOfferKyc(): Boolean {
        if (kycOffered || _state.value.kycStage != KycStage.NotStarted) return false
        kycOffered = true
        return true
    }

    companion object {
        const val RECENT_POSITIONS = 3
        const val OPPORTUNITIES = 2
    }
}
