package com.liquilabs.vankoo.investor.profile.presentation

import androidx.compose.runtime.Composable
import com.liquilabs.vankoo.investor.core.result.AppError
import com.liquilabs.vankoo.investor.profile.domain.model.KycStage
import com.liquilabs.vankoo.investor.profile.domain.model.ProfileFailure
import org.jetbrains.compose.resources.stringResource
import vankoo.shared.generated.resources.Res
import vankoo.shared.generated.resources.error_network
import vankoo.shared.generated.resources.error_server
import vankoo.shared.generated.resources.error_unexpected
import vankoo.shared.generated.resources.iam_error_unauthenticated
import vankoo.shared.generated.resources.profile_status_in_review
import vankoo.shared.generated.resources.profile_status_not_started
import vankoo.shared.generated.resources.profile_status_rejected
import vankoo.shared.generated.resources.profile_status_verified

/** Same shape as `financeMessage`: the error travels untranslated, the wording is here. */
@Composable
fun AppError.profileMessage(): String = when (this) {
    AppError.Network -> stringResource(Res.string.error_network)
    is AppError.Server -> stringResource(Res.string.error_server)
    is AppError.Unexpected -> stringResource(Res.string.error_unexpected)
    is AppError.Business -> when (reason) {
        ProfileFailure.Unauthenticated -> stringResource(Res.string.iam_error_unauthenticated)
        else -> stringResource(Res.string.error_unexpected)
    }
}

@Composable
fun KycStage.label(): String = stringResource(
    when (this) {
        KycStage.NotStarted -> Res.string.profile_status_not_started
        KycStage.InReview -> Res.string.profile_status_in_review
        KycStage.Verified -> Res.string.profile_status_verified
        KycStage.Rejected -> Res.string.profile_status_rejected
    },
)
