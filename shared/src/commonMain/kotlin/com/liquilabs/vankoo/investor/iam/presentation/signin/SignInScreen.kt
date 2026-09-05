package com.liquilabs.vankoo.investor.iam.presentation.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.Eye
import com.composables.icons.lucide.EyeOff
import com.composables.icons.lucide.Lucide
import com.liquilabs.vankoo.investor.core.designsystem.VankooSpacing
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooButton
import com.liquilabs.vankoo.investor.core.result.AppError
import com.liquilabs.vankoo.investor.iam.domain.model.SignInFailure
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import vankoo.shared.generated.resources.Res
import vankoo.shared.generated.resources.error_network
import vankoo.shared.generated.resources.error_server
import vankoo.shared.generated.resources.error_unexpected
import vankoo.shared.generated.resources.sign_in_email_label
import vankoo.shared.generated.resources.sign_in_error_email_shape
import vankoo.shared.generated.resources.sign_in_error_invalid_credentials
import vankoo.shared.generated.resources.sign_in_error_user_not_found
import vankoo.shared.generated.resources.sign_in_password_hide
import vankoo.shared.generated.resources.sign_in_password_label
import vankoo.shared.generated.resources.sign_in_password_show
import vankoo.shared.generated.resources.sign_in_submit
import vankoo.shared.generated.resources.sign_in_subtitle
import vankoo.shared.generated.resources.sign_in_title

@Composable
fun SignInScreen(
    onSignedIn: () -> Unit,
    viewModel: SignInViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.signedIn.collect { onSignedIn() }
    }

    SignInContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onPasswordVisibilityToggle = viewModel::onPasswordVisibilityToggle,
        onSubmit = viewModel::onSubmit,
    )
}

/**
 * The screen without its ViewModel, so it can be previewed and later tested by
 * handing it a state instead of a container.
 */
@Composable
private fun SignInContent(
    state: SignInUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordVisibilityToggle: () -> Unit,
    onSubmit: () -> Unit,
) {
    val colors = VankooTheme.colors
    val type = VankooTheme.typography

    Column(
        modifier = Modifier
            .safeContentPadding()
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(VankooSpacing.pageMargin),
        verticalArrangement = Arrangement.spacedBy(VankooSpacing.s16, Alignment.CenterVertically),
    ) {
        Text(text = stringResource(Res.string.sign_in_title), style = type.h1, color = colors.textPrimary)
        Text(
            text = stringResource(Res.string.sign_in_subtitle),
            style = type.body,
            color = colors.textSecondary,
            modifier = Modifier.padding(bottom = VankooSpacing.s8),
        )

        OutlinedTextField(
            value = state.email,
            onValueChange = onEmailChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(Res.string.sign_in_email_label)) },
            singleLine = true,
            isError = state.emailMalformed,
            supportingText = if (state.emailMalformed) {
                { Text(stringResource(Res.string.sign_in_error_email_shape)) }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
        )

        OutlinedTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(Res.string.sign_in_password_label)) },
            singleLine = true,
            visualTransformation = if (state.passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(onClick = onPasswordVisibilityToggle) {
                    Icon(
                        imageVector = if (state.passwordVisible) Lucide.EyeOff else Lucide.Eye,
                        contentDescription = stringResource(
                            if (state.passwordVisible) {
                                Res.string.sign_in_password_hide
                            } else {
                                Res.string.sign_in_password_show
                            }
                        ),
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        )

        state.error?.let { error ->
            Text(text = error.message(), style = type.caption, color = colors.stateErrorFg)
        }

        VankooButton(
            text = stringResource(Res.string.sign_in_submit),
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.canSubmit,
            loading = state.submitting,
        )
    }
}

/**
 * Wording lives here and nowhere else. What failed is a domain fact; how to say
 * it is a screen's decision, and the same failure reads differently elsewhere.
 */
@Composable
private fun AppError.message(): String = when (this) {
    AppError.Network -> stringResource(Res.string.error_network)
    is AppError.Server -> stringResource(Res.string.error_server)
    is AppError.Unexpected -> stringResource(Res.string.error_unexpected)
    is AppError.Business -> when (reason) {
        SignInFailure.InvalidCredentials -> stringResource(Res.string.sign_in_error_invalid_credentials)
        SignInFailure.UserNotFound -> stringResource(Res.string.sign_in_error_user_not_found)
        else -> stringResource(Res.string.error_unexpected)
    }
}
