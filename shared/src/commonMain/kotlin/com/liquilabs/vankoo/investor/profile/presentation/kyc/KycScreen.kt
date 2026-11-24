package com.liquilabs.vankoo.investor.profile.presentation.kyc

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.Camera
import com.composables.icons.lucide.CircleCheck
import com.composables.icons.lucide.Lucide
import com.liquilabs.vankoo.investor.core.designsystem.VankooShapes
import com.liquilabs.vankoo.investor.core.designsystem.VankooSize
import com.liquilabs.vankoo.investor.core.designsystem.VankooSpacing
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooButton
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooButtonVariant
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooNotice
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooNoticeTone
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooTextField
import com.liquilabs.vankoo.investor.core.designsystem.rememberVankooWordmark
import com.liquilabs.vankoo.investor.core.platform.rememberImagePicker
import com.liquilabs.vankoo.investor.profile.domain.model.KycStage
import com.liquilabs.vankoo.investor.profile.presentation.profileMessage
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import vankoo.shared.generated.resources.Res
import vankoo.shared.generated.resources.app_name
import vankoo.shared.generated.resources.kyc_city
import vankoo.shared.generated.resources.kyc_country
import vankoo.shared.generated.resources.kyc_dni
import vankoo.shared.generated.resources.kyc_error_dni
import vankoo.shared.generated.resources.kyc_error_photo
import vankoo.shared.generated.resources.kyc_error_required
import vankoo.shared.generated.resources.kyc_first_name
import vankoo.shared.generated.resources.kyc_go_home
import vankoo.shared.generated.resources.kyc_last_name
import vankoo.shared.generated.resources.kyc_phone
import vankoo.shared.generated.resources.kyc_postal_code
import vankoo.shared.generated.resources.kyc_refresh
import vankoo.shared.generated.resources.kyc_rejected_body
import vankoo.shared.generated.resources.kyc_rejected_notice_title
import vankoo.shared.generated.resources.kyc_rejected_support
import vankoo.shared.generated.resources.kyc_rejected_title
import vankoo.shared.generated.resources.kyc_retry
import vankoo.shared.generated.resources.kyc_review_body
import vankoo.shared.generated.resources.kyc_review_notice_body
import vankoo.shared.generated.resources.kyc_review_notice_title
import vankoo.shared.generated.resources.kyc_review_title
import vankoo.shared.generated.resources.kyc_section_address
import vankoo.shared.generated.resources.kyc_section_document
import vankoo.shared.generated.resources.kyc_section_personal
import vankoo.shared.generated.resources.kyc_sign_out
import vankoo.shared.generated.resources.kyc_state
import vankoo.shared.generated.resources.kyc_street
import vankoo.shared.generated.resources.kyc_submit
import vankoo.shared.generated.resources.kyc_subtitle
import vankoo.shared.generated.resources.kyc_title
import vankoo.shared.generated.resources.kyc_upload_body
import vankoo.shared.generated.resources.kyc_upload_done
import vankoo.shared.generated.resources.kyc_upload_gallery
import vankoo.shared.generated.resources.kyc_upload_replace
import vankoo.shared.generated.resources.kyc_upload_take
import vankoo.shared.generated.resources.kyc_upload_title
import vankoo.shared.generated.resources.kyc_upload_uploading
import vankoo.shared.generated.resources.kyc_verified_body
import vankoo.shared.generated.resources.kyc_verified_title

/**
 * «Completa tu perfil» and the screens that follow it, as `APP · Mockups › Perfil`.
 *
 * Which one shows is Profile's answer, not navigation: the form while nothing was
 * sent, then «en revisión», «verificado» or «rechazado». The header carries the logo
 * and «Salir» instead of the tab bar, because this is the antechamber of the app.
 *
 * Deviations from the mockup, both because Profile cannot do them yet:
 * - «Rechazado» has no «Corregir y reenviar» and no date to retry: `Investor` makes a
 *   rejected KYC final (`assertKycIsPending`). It says so and points to support.
 * - The rejection reason is Profile's own sentence, not a coded catalogue entry.
 */
@Composable
fun KycScreen(
    onGoHome: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: KycViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VankooTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceBase),
    ) {
        OnboardingHeader(
            onSignOut = {
                viewModel.onSignOut()
                onSignedOut()
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = VankooSpacing.pageMargin)
                .padding(top = VankooSpacing.s24, bottom = VankooSpacing.s32)
                .windowInsetsPadding(WindowInsets.navigationBars),
            verticalArrangement = Arrangement.spacedBy(VankooSpacing.s24),
        ) {
            when {
                !state.loaded -> Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = VankooSpacing.s48),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator(color = colors.actionPrimaryBg) }

                state.profile == null -> {
                    state.error?.let { VankooNotice(text = it.profileMessage()) }
                    VankooButton(
                        text = stringResource(Res.string.kyc_retry),
                        onClick = viewModel::load,
                        modifier = Modifier.fillMaxWidth(),
                        variant = VankooButtonVariant.Ghost,
                        loading = state.refreshing,
                    )
                }

                state.stage == KycStage.NotStarted -> KycForm(state, viewModel)
                state.stage == KycStage.InReview -> InReview(state, onGoHome, viewModel::load)
                state.stage == KycStage.Verified -> Verified(onGoHome)
                else -> Rejected(state.profile?.rejectionReason)
            }
        }
    }
}

@Composable
private fun OnboardingHeader(onSignOut: () -> Unit) {
    val colors = VankooTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surfaceBase)
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(HEADER_HEIGHT)
            .padding(horizontal = VankooSpacing.pageMargin),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            imageVector = rememberVankooWordmark(letters = colors.textPrimary),
            contentDescription = stringResource(Res.string.app_name),
            modifier = Modifier.width(WORDMARK_WIDTH),
        )
        Spacer(Modifier.weight(1f))
        VankooButton(
            text = stringResource(Res.string.kyc_sign_out),
            onClick = onSignOut,
            variant = VankooButtonVariant.Ghost,
            height = VankooSize.controlSm,
        )
    }
}

@Composable
private fun ColumnScope.KycForm(state: KycUiState, viewModel: KycViewModel) {
    val colors = VankooTheme.colors
    val type = VankooTheme.typography
    val form = state.form

    Column(verticalArrangement = Arrangement.spacedBy(VankooSpacing.s8)) {
        Text(stringResource(Res.string.kyc_title), style = type.h1, color = colors.textPrimary)
        Text(stringResource(Res.string.kyc_subtitle), style = type.body, color = colors.textSecondary)
    }

    Section(Res.string.kyc_section_personal) {
        Field(state, KycField.Dni, form.dni, Res.string.kyc_dni, viewModel, KeyboardType.NumberPassword)
        Field(state, KycField.FirstName, form.firstName, Res.string.kyc_first_name, viewModel, capitalize = true)
        Field(state, KycField.LastName, form.lastName, Res.string.kyc_last_name, viewModel, capitalize = true)
        Field(state, KycField.Phone, form.phone, Res.string.kyc_phone, viewModel, KeyboardType.Phone)
    }

    Section(Res.string.kyc_section_address) {
        Field(state, KycField.Street, form.street, Res.string.kyc_street, viewModel, capitalize = true)
        Field(state, KycField.City, form.city, Res.string.kyc_city, viewModel, capitalize = true)
        Field(state, KycField.State, form.state, Res.string.kyc_state, viewModel, capitalize = true)
        Field(state, KycField.PostalCode, form.postalCode, Res.string.kyc_postal_code, viewModel, KeyboardType.Number)
        Field(state, KycField.Country, form.country, Res.string.kyc_country, viewModel, capitalize = true)
    }

    Section(Res.string.kyc_section_document) {
        DniUpload(state, viewModel)
    }

    state.error?.let { VankooNotice(text = it.profileMessage()) }

    VankooButton(
        text = stringResource(Res.string.kyc_submit),
        onClick = viewModel::submit,
        modifier = Modifier.fillMaxWidth(),
        loading = state.submitting,
        enabled = !state.uploadingPhoto,
    )
}

@Composable
private fun Section(title: StringResource, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(VankooSpacing.s12)) {
        Text(
            text = stringResource(title),
            style = VankooTheme.typography.h3,
            color = VankooTheme.colors.textPrimary,
        )
        content()
    }
}

@Composable
private fun Field(
    state: KycUiState,
    field: KycField,
    value: String,
    label: StringResource,
    viewModel: KycViewModel,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalize: Boolean = false,
) {
    val error = state.fieldErrors[field]
    VankooTextField(
        value = value,
        onValueChange = { viewModel.onFieldChange(field, it) },
        label = stringResource(label),
        modifier = Modifier.fillMaxWidth(),
        isError = error != null,
        supportingText = error?.let { stringResource(it.message()) },
        enabled = !state.submitting,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = if (capitalize) KeyboardCapitalization.Words else KeyboardCapitalization.None,
            imeAction = ImeAction.Next,
        ),
    )
}

/**
 * The `FileUpload` component in its `Entrada = Cámara` variant: on a touch screen
 * there is nothing to drag, so it offers the two explicit buttons instead. The photo
 * uploads as soon as it is chosen.
 */
@Composable
private fun DniUpload(state: KycUiState, viewModel: KycViewModel) {
    val colors = VankooTheme.colors
    val type = VankooTheme.typography
    val picker = rememberImagePicker(onPicked = viewModel::onPhotoPicked)
    val error = state.fieldErrors[KycField.Photo]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surfaceField, VankooShapes.lg)
            .border(
                width = VankooSize.borderHairline,
                color = if (error != null) colors.stateErrorFg else colors.borderStrong,
                shape = VankooShapes.lg,
            )
            .padding(VankooSpacing.s16),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VankooSpacing.s12),
    ) {
        val done = state.photoUploaded && !state.uploadingPhoto
        Icon(
            imageVector = if (done) Lucide.CircleCheck else Lucide.Camera,
            contentDescription = null,
            tint = if (done) colors.stateSuccessFg else colors.textSecondary,
            modifier = Modifier.size(VankooSize.iconLg),
        )
        Text(
            text = stringResource(
                when {
                    state.uploadingPhoto -> Res.string.kyc_upload_uploading
                    done -> Res.string.kyc_upload_done
                    else -> Res.string.kyc_upload_title
                },
            ),
            style = type.bodyStrong,
            color = colors.textPrimary,
        )
        if (!done) {
            Text(
                text = stringResource(Res.string.kyc_upload_body),
                style = type.caption,
                color = colors.textSecondary,
            )
        }
        if (state.uploadingPhoto) {
            CircularProgressIndicator(color = colors.actionPrimaryBg, modifier = Modifier.size(24.dp))
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(VankooSpacing.s8)) {
                if (picker.canTakePhoto) {
                    VankooButton(
                        text = stringResource(Res.string.kyc_upload_take),
                        onClick = picker::takePhoto,
                        variant = VankooButtonVariant.Ghost,
                        height = VankooSize.controlSm,
                        enabled = !state.submitting,
                    )
                }
                VankooButton(
                    text = stringResource(if (done) Res.string.kyc_upload_replace else Res.string.kyc_upload_gallery),
                    onClick = picker::pickFromGallery,
                    variant = VankooButtonVariant.Ghost,
                    height = VankooSize.controlSm,
                    enabled = !state.submitting,
                )
            }
        }
        error?.let {
            Text(text = stringResource(it.message()), style = type.caption, color = colors.stateErrorFg)
        }
    }
}

@Composable
private fun ColumnScope.InReview(state: KycUiState, onGoHome: () -> Unit, onRefresh: () -> Unit) {
    Outcome(Res.string.kyc_review_title, Res.string.kyc_review_body)
    VankooNotice(
        title = stringResource(Res.string.kyc_review_notice_title),
        text = stringResource(Res.string.kyc_review_notice_body),
        tone = VankooNoticeTone.Warning,
    )
    VankooButton(
        text = stringResource(Res.string.kyc_go_home),
        onClick = onGoHome,
        modifier = Modifier.fillMaxWidth(),
    )
    VankooButton(
        text = stringResource(Res.string.kyc_refresh),
        onClick = onRefresh,
        modifier = Modifier.fillMaxWidth(),
        variant = VankooButtonVariant.Ghost,
        loading = state.refreshing,
    )
}

@Composable
private fun ColumnScope.Verified(onGoHome: () -> Unit) {
    Outcome(Res.string.kyc_verified_title, Res.string.kyc_verified_body)
    VankooButton(
        text = stringResource(Res.string.kyc_go_home),
        onClick = onGoHome,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ColumnScope.Rejected(reason: String?) {
    Outcome(Res.string.kyc_rejected_title, Res.string.kyc_rejected_body)
    VankooNotice(
        title = stringResource(Res.string.kyc_rejected_notice_title),
        text = reason ?: stringResource(Res.string.kyc_rejected_support),
        tone = VankooNoticeTone.Error,
    )
    Text(
        text = stringResource(Res.string.kyc_rejected_support),
        style = VankooTheme.typography.caption,
        color = VankooTheme.colors.textSecondary,
    )
}

/** Title and body of the three outcomes, pushed down the way the mockups place them. */
@Composable
private fun Outcome(title: StringResource, body: StringResource) {
    Column(
        modifier = Modifier.padding(top = VankooSpacing.s80),
        verticalArrangement = Arrangement.spacedBy(VankooSpacing.s8),
    ) {
        Text(stringResource(title), style = VankooTheme.typography.h1, color = VankooTheme.colors.textPrimary)
        Text(stringResource(body), style = VankooTheme.typography.body, color = VankooTheme.colors.textSecondary)
    }
}

private fun KycFieldError.message(): StringResource = when (this) {
    KycFieldError.Required -> Res.string.kyc_error_required
    KycFieldError.DniFormat -> Res.string.kyc_error_dni
    KycFieldError.PhotoMissing -> Res.string.kyc_error_photo
}

private val HEADER_HEIGHT = 64.dp
private val WORDMARK_WIDTH = 96.dp
