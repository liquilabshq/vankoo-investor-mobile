package com.liquilabs.vankoo.investor.iam.domain.repository

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.iam.domain.model.Email
import com.liquilabs.vankoo.investor.iam.domain.model.Session

interface AuthRepository {
    suspend fun signIn(email: Email, password: String): AppResult<Session>
}
