package com.liquilabs.vankoo.investor.notification.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Who is signed in, as far as this context needs to know.
 *
 * The session lives in iam. Naming the seam here keeps the rest of `notification`
 * free of iam's types — the same reason investment reads the balance through
 * `InvestorBalance` instead of Finance's wallet.
 */
fun interface SignedInInvestor {
    /** The investor's id while a usable session exists, null otherwise. */
    fun id(): Flow<String?>
}
