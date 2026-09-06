package com.liquilabs.vankoo.investor.iam.domain.repository

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.iam.domain.model.Email
import com.liquilabs.vankoo.investor.iam.domain.model.Session
import com.liquilabs.vankoo.investor.iam.domain.model.User

interface AuthRepository {
    suspend fun signIn(email: Email, password: String): AppResult<Session>

    /**
     * Creates the account and returns it — no session.
     *
     * Sign-up answers 201 with the user and no token, so registering does not sign
     * anyone in. That is the service's shape, not a simplification here.
     */
    suspend fun signUp(email: Email, password: String): AppResult<User>
}
