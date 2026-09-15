package com.liquilabs.vankoo.investor.finance.domain.model

import com.liquilabs.vankoo.investor.core.result.BusinessReason

/**
 * Every reason Finance gives for turning a request down — which, today, is almost
 * none by name.
 *
 * Finance has not adopted the problem+json contract yet: a bad amount or a reused
 * Idempotency-Key come back as a bare 400 or 409 with no `code`, and those reach the
 * screen as [com.liquilabs.vankoo.investor.core.result.AppError.Server]. The only
 * coded answer a wallet screen can meet is the gateway's own 401. The enum exists so
 * the day Finance grows codes there is exactly one file to teach them to.
 */
enum class FinanceFailure(val code: String) : BusinessReason {
    Unauthenticated("unauthenticated"),
    ;

    companion object {
        private val BY_CODE = entries.associateBy(FinanceFailure::code)

        fun fromCode(code: String): FinanceFailure? = BY_CODE[code]
    }
}
