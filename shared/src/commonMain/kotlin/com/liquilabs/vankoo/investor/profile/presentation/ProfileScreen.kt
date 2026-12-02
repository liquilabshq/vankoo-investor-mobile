package com.liquilabs.vankoo.investor.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.liquilabs.vankoo.investor.core.designsystem.VankooSize
import com.liquilabs.vankoo.investor.core.designsystem.VankooSpacing
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooBadge
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooButton
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooButtonVariant
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooCard
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooMobileHeader
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooNotice
import com.liquilabs.vankoo.investor.profile.domain.model.InvestorProfile
import com.liquilabs.vankoo.investor.profile.domain.model.KycStage
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import vankoo.shared.generated.resources.Res
import vankoo.shared.generated.resources.app_name
import vankoo.shared.generated.resources.home_sign_out
import vankoo.shared.generated.resources.kyc_retry
import vankoo.shared.generated.resources.profile_address
import vankoo.shared.generated.resources.profile_complete_cta
import vankoo.shared.generated.resources.profile_dni
import vankoo.shared.generated.resources.profile_email
import vankoo.shared.generated.resources.profile_name
import vankoo.shared.generated.resources.profile_not_started_body
import vankoo.shared.generated.resources.profile_phone
import vankoo.shared.generated.resources.profile_see_status
import vankoo.shared.generated.resources.profile_status_label
import vankoo.shared.generated.resources.profile_title

/**
 * «Mi perfil», the fourth tab.
 *
 * PENDIENTE DE DISEÑO: the mockups draw the onboarding but not this tab. It is built
 * from the library's pieces — a card per block — and holds the three things the app
 * needs from it: the KYC stage with the way into the onboarding, the data that was
 * verified, and signing out, which moved here from the old stand-in home.
 */
@Composable
fun ProfileScreen(
    onOpenKyc: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }

    val colors = VankooTheme.colors
    val type = VankooTheme.typography

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceBase),
    ) {
        VankooMobileHeader(title = stringResource(Res.string.app_name))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(VankooSpacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(VankooSpacing.s16),
        ) {
            Text(stringResource(Res.string.profile_title), style = type.h1, color = colors.textPrimary)

            val profile = state.profile
            when {
                !state.loaded -> Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = VankooSpacing.s48),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator(color = colors.actionPrimaryBg) }

                profile == null -> {
                    state.error?.let { VankooNotice(text = it.profileMessage()) }
                    VankooButton(
                        text = stringResource(Res.string.kyc_retry),
                        onClick = viewModel::refresh,
                        modifier = Modifier.fillMaxWidth(),
                        variant = VankooButtonVariant.Ghost,
                        loading = state.refreshing,
                    )
                }

                else -> {
                    KycCard(profile, onOpenKyc)
                    DataCard(profile)
                }
            }

            VankooButton(
                text = stringResource(Res.string.home_sign_out),
                onClick = {
                    viewModel.onSignOut()
                    onSignedOut()
                },
                modifier = Modifier.fillMaxWidth(),
                variant = VankooButtonVariant.Ghost,
                height = VankooSize.controlMd,
            )
        }
    }
}

@Composable
private fun KycCard(profile: InvestorProfile, onOpenKyc: () -> Unit) {
    val colors = VankooTheme.colors
    val stage = profile.stage
    VankooCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.profile_status_label),
                style = VankooTheme.typography.bodyStrong,
                color = colors.textPrimary,
            )
            val (fg, bg) = when (stage) {
                KycStage.Verified -> colors.stateSuccessFg to colors.stateSuccessBg
                KycStage.Rejected -> colors.stateErrorFg to colors.stateErrorBg
                KycStage.InReview, KycStage.NotStarted -> colors.stateWarningFg to colors.stateWarningBg
            }
            VankooBadge(text = stage.label(), foreground = fg, background = bg, strong = true)
        }
        if (stage == KycStage.NotStarted) {
            Text(
                text = stringResource(Res.string.profile_not_started_body),
                style = VankooTheme.typography.body,
                color = colors.textSecondary,
            )
        }
        if (stage != KycStage.Verified) {
            VankooButton(
                text = stringResource(
                    if (stage == KycStage.NotStarted) Res.string.profile_complete_cta else Res.string.profile_see_status,
                ),
                onClick = onOpenKyc,
                modifier = Modifier.fillMaxWidth(),
                variant = if (stage == KycStage.NotStarted) VankooButtonVariant.Primary else VankooButtonVariant.Ghost,
                height = VankooSize.controlMd,
            )
        }
    }
}

@Composable
private fun DataCard(profile: InvestorProfile) {
    VankooCard {
        DataRow(Res.string.profile_email, profile.email)
        profile.fullName?.let { DataRow(Res.string.profile_name, it) }
        profile.dni?.let { DataRow(Res.string.profile_dni, it) }
        profile.phone?.let { DataRow(Res.string.profile_phone, it) }
        profile.billingAddress?.let {
            DataRow(Res.string.profile_address, "${it.street}, ${it.city}, ${it.state} ${it.postalCode}, ${it.country}")
        }
    }
}

@Composable
private fun DataRow(label: org.jetbrains.compose.resources.StringResource, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(VankooSpacing.s2)) {
        Text(stringResource(label), style = VankooTheme.typography.caption, color = VankooTheme.colors.textSecondary)
        Text(value, style = VankooTheme.typography.body, color = VankooTheme.colors.textPrimary)
    }
}
