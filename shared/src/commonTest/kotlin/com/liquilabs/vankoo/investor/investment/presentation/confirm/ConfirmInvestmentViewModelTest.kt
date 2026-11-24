package com.liquilabs.vankoo.investor.investment.presentation.confirm

import com.liquilabs.vankoo.investor.core.result.AppError
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.iam.application.ObserveSession
import com.liquilabs.vankoo.investor.iam.domain.model.Session
import com.liquilabs.vankoo.investor.iam.domain.model.User
import com.liquilabs.vankoo.investor.iam.domain.repository.SessionStore
import com.liquilabs.vankoo.investor.investment.application.GetAuction
import com.liquilabs.vankoo.investor.investment.domain.model.AuctionDetail
import com.liquilabs.vankoo.investor.investment.domain.model.AuctionStatus
import com.liquilabs.vankoo.investor.investment.domain.model.Currency
import com.liquilabs.vankoo.investor.investment.domain.model.Investment
import com.liquilabs.vankoo.investor.investment.domain.model.InvestmentFailure
import com.liquilabs.vankoo.investor.investment.domain.model.MarketplaceFilter
import com.liquilabs.vankoo.investor.investment.domain.model.MarketplacePage
import com.liquilabs.vankoo.investor.investment.domain.model.Money
import com.liquilabs.vankoo.investor.investment.domain.model.PartitionStatus
import com.liquilabs.vankoo.investor.investment.domain.model.RiskGrade
import com.liquilabs.vankoo.investor.investment.domain.repository.AuctionRepository
import com.liquilabs.vankoo.investor.investment.domain.repository.InvestorBalance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What confirming sends, one bargain per test.
 *
 * Investment charges the wallet itself now, so the app makes one call. What the tests
 * pin down is that it never debits on its own, that a refusal for money arrives as
 * the coded failure, and that a retry reuses the transactionId — the server's
 * idempotency key for both the debit and the share.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ConfirmInvestmentViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val log = mutableListOf<String>()
    private val auctions = RecordingAuctions(log)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun confirmingOnlyBuysTheShareAndNeverDebitsFromTheApp() = runTest(dispatcher) {
        val viewModel = loadedViewModel(amount = "1000")

        viewModel.onSubmit()
        advanceUntilIdle()

        assertEquals(listOf("invest"), log)
        assertEquals(100_000L, auctions.investments.single().amountMinor)
        assertEquals(ACCOUNT_ID, auctions.investments.single().investorId)
        assertNotNull(viewModel.state.value.done)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun aRefusalForMoneyIsShownAsInsufficientBalance() = runTest(dispatcher) {
        auctions.investAnswer = AppResult.Failure(AppError.Business(InvestmentFailure.InsufficientBalance))
        val viewModel = loadedViewModel(amount = "1000")

        viewModel.onSubmit()
        advanceUntilIdle()

        assertEquals(AppError.Business(InvestmentFailure.InsufficientBalance), viewModel.state.value.error)
        assertNull(viewModel.state.value.done)
        assertFalse(viewModel.state.value.submitting)
    }

    @Test
    fun aRetryAfterATimeoutSendsTheSameTransactionIdAndBuysOnce() = runTest(dispatcher) {
        auctions.investAnswer = AppResult.Failure(AppError.Network)
        val viewModel = loadedViewModel(amount = "1000")

        viewModel.onSubmit()
        advanceUntilIdle()
        assertEquals(AppError.Network, viewModel.state.value.error)

        auctions.investAnswer = null // back to answering
        viewModel.onSubmit()
        advanceUntilIdle()

        assertEquals(2, auctions.investments.size)
        assertEquals(
            auctions.investments[0].transactionId,
            auctions.investments[1].transactionId,
            "the retry must replay the same purchase, which the server pays for once",
        )
        assertNotNull(viewModel.state.value.done)
    }

    @Test
    fun theAmountStaysEditableAfterAFailure() = runTest(dispatcher) {
        auctions.investAnswer = AppResult.Failure(AppError.Server(503))
        val viewModel = loadedViewModel(amount = "1000")

        viewModel.onSubmit()
        advanceUntilIdle()
        viewModel.onAmountChange("2000")

        assertEquals("2000", viewModel.state.value.amountText)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun changingTheAmountIsANewAttemptWithANewKey() = runTest(dispatcher) {
        auctions.investAnswer = AppResult.Failure(AppError.Network)
        val viewModel = loadedViewModel(amount = "1000")

        viewModel.onSubmit()
        advanceUntilIdle()

        auctions.investAnswer = null
        viewModel.onAmountChange("1500")
        viewModel.onSubmit()
        advanceUntilIdle()

        assertEquals(2, auctions.investments.size)
        assertTrue(
            auctions.investments[0].transactionId != auctions.investments[1].transactionId,
            "a different amount must not reuse the key",
        )
        assertEquals(150_000L, auctions.investments[1].amountMinor)
    }

    // --- Scenery ---

    private fun loadedViewModel(amount: String): ConfirmInvestmentViewModel {
        val viewModel = ConfirmInvestmentViewModel(
            auctionId = AUCTION_ID,
            observeSession = ObserveSession(FakeSessionStore()),
            getAuction = GetAuction(auctions),
            investorBalance = InvestorBalance { _, _ -> AppResult.Success(500_000L) },
            auctions = auctions,
        )
        viewModel.load()
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.onAmountChange(amount)
        return viewModel
    }

    private class RecordingAuctions(private val log: MutableList<String>) : AuctionRepository {
        data class Bought(val auctionId: String, val investorId: String, val amountMinor: Long, val transactionId: String)

        val investments = mutableListOf<Bought>()
        var investAnswer: AppResult<Investment>? = null

        override suspend fun getMarketplace(filter: MarketplaceFilter, page: Int, size: Int): AppResult<MarketplacePage> =
            error("not under test")

        override suspend fun getAuction(auctionId: String): AppResult<AuctionDetail> =
            AppResult.Success(auction())

        override suspend fun invest(
            auctionId: String,
            investorId: String,
            amount: Money,
            transactionId: String,
        ): AppResult<Investment> {
            log += "invest"
            investments += Bought(auctionId, investorId, amount.amountMinor, transactionId)
            return investAnswer ?: AppResult.Success(
                Investment(
                    partitionId = "partition-1",
                    auctionId = auctionId,
                    amount = amount,
                    participationPct = 10.0,
                    expectedReturn = amount,
                    expectedProfit = Money(0L, amount.currency),
                    returnRatePct = 12.0,
                    status = PartitionStatus.Active,
                    purchasedAt = null,
                ),
            )
        }
    }

    private class FakeSessionStore : SessionStore {
        override val current: Flow<Session?> =
            flowOf(Session(user = User(id = ACCOUNT_ID, email = "e2e@vankoo.dev"), token = "jwt"))

        override suspend fun save(session: Session) = Unit
        override suspend fun clear() = Unit
    }

    private companion object {
        const val ACCOUNT_ID = "01a0a7b7-107c-7a5b-8ad2-b68d066a294f"
        const val AUCTION_ID = "auction-1"

        fun auction() = AuctionDetail(
            auctionId = AUCTION_ID,
            payerName = "Backus",
            payerRuc = "20100113610",
            status = AuctionStatus.Funding,
            riskGrade = RiskGrade.A,
            invoiceAmount = Money(1_000_000L, Currency.PEN),
            target = Money(900_000L, Currency.PEN),
            currentFunding = Money(0L, Currency.PEN),
            dueDate = LocalDate(2026, 12, 1),
            greenCertified = false,
            greenCertification = null,
            expiresAt = null,
            acceptedQuote = null,
        )
    }
}
