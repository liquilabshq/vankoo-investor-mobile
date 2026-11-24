package com.liquilabs.vankoo.investor.notification.infrastructure

import com.liquilabs.vankoo.investor.iam.application.ObserveSession
import com.liquilabs.vankoo.investor.notification.domain.repository.SignedInInvestor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * The only file in this context that reads iam's session.
 *
 * An anti-corruption layer, like `FinanceInvestorBalance` in investment: it hands back
 * a plain id and keeps `Session` and `User` out of `notification`. An expired session
 * counts as nobody — the gateway would answer 401 to it anyway.
 */
class IamSignedInInvestor(private val observeSession: ObserveSession) : SignedInInvestor {

    override fun id(): Flow<String?> =
        observeSession().map { session -> session?.takeIf { !it.isExpired() }?.user?.id }
}
