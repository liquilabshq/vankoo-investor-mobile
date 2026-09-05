package com.liquilabs.vankoo.investor.iam.infrastructure

import com.liquilabs.vankoo.investor.core.result.AppError
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.iam.domain.model.Email
import com.liquilabs.vankoo.investor.iam.domain.model.Session
import com.liquilabs.vankoo.investor.iam.domain.model.SignInFailure
import com.liquilabs.vankoo.investor.iam.domain.model.User
import com.liquilabs.vankoo.investor.iam.domain.repository.AuthRepository
import kotlinx.coroutines.delay

/**
 * Stands in for IAM until the gateway route exists.
 *
 * It answers the three cases the screen has to handle — accepted, rejected,
 * unreachable — so the whole slice can be built and reviewed without a backend.
 * The HTTP implementation replaces this class and nothing else.
 */
class FakeAuthRepository : AuthRepository {

    override suspend fun signIn(email: Email, password: String): AppResult<Session> {
        delay(RESPONSE_DELAY_MS)

        return when {
            email.value.equals(OFFLINE_EMAIL, ignoreCase = true) ->
                AppResult.Failure(AppError.Network)

            password != VALID_PASSWORD ->
                AppResult.Failure(AppError.Business(SignInFailure.InvalidCredentials))

            else -> AppResult.Success(
                Session(
                    user = User(id = "inv-001", email = email.value),
                    token = "fake.jwt.token",
                )
            )
        }
    }

    private companion object {
        const val RESPONSE_DELAY_MS = 800L

        /** Any address signs in; this one always fails, to exercise the error path. */
        const val OFFLINE_EMAIL = "offline@vankoo.pe"
        const val VALID_PASSWORD = "vankoo123"
    }
}
