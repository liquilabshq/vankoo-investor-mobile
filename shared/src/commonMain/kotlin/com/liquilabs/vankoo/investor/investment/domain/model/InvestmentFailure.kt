package com.liquilabs.vankoo.investor.investment.domain.model

import com.liquilabs.vankoo.investor.core.result.BusinessReason

/**
 * Every reason Investment gives by name for turning a request down — which, today, is
 * none of its own.
 *
 * Investment has not adopted the problem+json contract: its `GlobalExceptionHandler`
 * answers `{"message": "..."}` in English, with no `code` to branch on. So a 400, a
 * 409 or a 403 from it arrives as `AppError.Server(status)` and the screen says
 * something generic. The one coded answer these screens can meet is the gateway's own
 * 401, on the routes that carry a token.
 *
 * The enum exists so that the day Investment grows codes there is exactly one file to
 * teach them to, the same bet [com.liquilabs.vankoo.investor.finance.domain.model.FinanceFailure]
 * makes.
 */
enum class InvestmentFailure(val code: String) : BusinessReason {
    Unauthenticated("unauthenticated"),
    ;

    companion object {
        private val BY_CODE = entries.associateBy(InvestmentFailure::code)

        fun fromCode(code: String): InvestmentFailure? = BY_CODE[code]
    }
}
