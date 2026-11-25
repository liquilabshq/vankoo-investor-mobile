package com.liquilabs.vankoo.investor.investment.presentation.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.liquilabs.vankoo.investor.core.result.AppError
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.iam.application.ObserveSession
import com.liquilabs.vankoo.investor.investment.application.GetPortfolio
import com.liquilabs.vankoo.investor.investment.domain.model.Portfolio
import com.liquilabs.vankoo.investor.investment.domain.model.PortfolioPosition
import com.liquilabs.vankoo.investor.investment.domain.model.PositionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyInvestmentsUiState(
    val loaded: Boolean = false,
    val refreshing: Boolean = false,
    val portfolio: Portfolio = Portfolio(emptyList()),
    /** Null is «Todas». */
    val filter: PositionState? = null,
    val error: AppError? = null,
) {
    val visible: List<PortfolioPosition>
        get() = filter?.let { state -> portfolio.positions.filter { it.state == state } } ?: portfolio.positions

    /** Only the states the investor actually has get a chip. */
    val filters: List<PositionState>
        get() = portfolio.byState.map { it.state }
}

/**
 * «Mis inversiones» (US12, gestión gráfica del portafolio).
 *
 * The investor is the signed-in user: Investment keys partitions by the `sub` of the
 * token and refuses the list for anybody else, so there is nothing to look up first.
 * The filter is applied here, over what was loaded: the endpoint returns the whole
 * portfolio at once and has no paging to skip rows of.
 */
class MyInvestmentsViewModel(
    private val observeSession: ObserveSession,
    private val getPortfolio: GetPortfolio,
) : ViewModel() {

    private val _state = MutableStateFlow(MyInvestmentsUiState())
    val state = _state.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            val investorId = observeSession().first()?.user?.id ?: return@launch
            _state.update { it.copy(refreshing = true, error = null) }
            when (val result = getPortfolio(investorId)) {
                is AppResult.Success -> _state.update {
                    it.copy(loaded = true, refreshing = false, portfolio = result.data)
                }
                is AppResult.Failure -> _state.update {
                    it.copy(loaded = true, refreshing = false, error = result.error)
                }
            }
        }
    }

    fun onFilter(state: PositionState?) {
        _state.update { it.copy(filter = state) }
    }
}
