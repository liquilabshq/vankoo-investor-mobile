package com.liquilabs.vankoo.investor.iam.domain.model

import com.liquilabs.vankoo.investor.core.result.BusinessReason

/** What IAM can reject a sign-in for. */
enum class SignInFailure : BusinessReason {
    InvalidCredentials,
    UserNotFound,
}
