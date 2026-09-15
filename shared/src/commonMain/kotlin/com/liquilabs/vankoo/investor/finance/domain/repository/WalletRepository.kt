package com.liquilabs.vankoo.investor.finance.domain.repository

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.finance.domain.model.Currency
import com.liquilabs.vankoo.investor.finance.domain.model.MovementPage
import com.liquilabs.vankoo.investor.finance.domain.model.Wallet

interface WalletRepository {
    /**
     * The balance, or null when no wallet exists yet in that currency.
     *
     * Null is a success: Finance answers 404 until the first deposit lands, and the
     * screen has its own thing to say about that.
     */
    suspend fun getWallet(accountId: String, currency: Currency): AppResult<Wallet?>

    /** A page of history, newest first. An empty page is 200, never 404. */
    suspend fun getMovements(
        accountId: String,
        currency: Currency,
        page: Int,
        size: Int,
    ): AppResult<MovementPage>
}
