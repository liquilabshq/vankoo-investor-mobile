package com.liquilabs.vankoo.investor.finance.infrastructure

import com.liquilabs.vankoo.investor.core.config.AppConfig
import com.liquilabs.vankoo.investor.core.network.safeApiCall
import com.liquilabs.vankoo.investor.core.result.AppError
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.finance.domain.model.FinanceFailure
import com.liquilabs.vankoo.investor.finance.infrastructure.dto.CreateDepositRequestDto
import com.liquilabs.vankoo.investor.finance.infrastructure.dto.DepositResponseDto
import com.liquilabs.vankoo.investor.finance.infrastructure.dto.WalletMovementPageDto
import com.liquilabs.vankoo.investor.finance.infrastructure.dto.WalletResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpStatusCode

/**
 * The Finance service, as this app reaches it.
 *
 * Unlike [com.liquilabs.vankoo.investor.iam.infrastructure.IamApi], the paths here
 * are absolute: they are built on [AppConfig.financeBaseUrl], which for now is the
 * service itself and not the gateway. Ktor takes an absolute URL over the default
 * request's base, so the same client serves both.
 */
class FinanceApi(
    private val client: HttpClient,
    private val config: AppConfig,
) {

    /**
     * The balance, or null on 404.
     *
     * Finance opens a wallet with the first deposit and answers 404 until then. That
     * is an answer — "nothing here yet" — and not a failure, so it is folded into the
     * success side before it can reach a screen as a server error.
     */
    suspend fun getWallet(accountId: String, currency: String): AppResult<WalletResponseDto?> {
        val result = safeApiCall<WalletResponseDto>(FinanceFailure::fromCode) {
            client.get("${config.financeBaseUrl}$ACCOUNTS_PATH/$accountId/wallets/$currency")
        }
        return when {
            result is AppResult.Failure && result.error == NO_WALLET_YET -> AppResult.Success(null)
            result is AppResult.Success -> AppResult.Success(result.data)
            else -> result as AppResult.Failure
        }
    }

    suspend fun getMovements(
        accountId: String,
        currency: String,
        page: Int,
        size: Int,
    ): AppResult<WalletMovementPageDto> =
        safeApiCall(FinanceFailure::fromCode) {
            client.get("${config.financeBaseUrl}$ACCOUNTS_PATH/$accountId/wallets/$currency/movements") {
                parameter("page", page)
                parameter("size", size)
            }
        }

    /** Answers 202 with the deposit in PENDING, or replays it if the key was seen. */
    suspend fun createDeposit(
        request: CreateDepositRequestDto,
        idempotencyKey: String,
    ): AppResult<DepositResponseDto> =
        safeApiCall(FinanceFailure::fromCode) {
            client.post("${config.financeBaseUrl}$DEPOSITS_PATH") {
                header(IDEMPOTENCY_KEY_HEADER, idempotencyKey)
                setBody(request)
            }
        }

    suspend fun getDeposit(depositId: String): AppResult<DepositResponseDto> =
        safeApiCall(FinanceFailure::fromCode) {
            client.get("${config.financeBaseUrl}$DEPOSITS_PATH/$depositId")
        }

    private companion object {
        const val ACCOUNTS_PATH = "/api/v1/accounts"
        const val DEPOSITS_PATH = "/api/v1/deposits"
        const val IDEMPOTENCY_KEY_HEADER = "Idempotency-Key"
        val NO_WALLET_YET = AppError.Server(HttpStatusCode.NotFound.value)
    }
}
