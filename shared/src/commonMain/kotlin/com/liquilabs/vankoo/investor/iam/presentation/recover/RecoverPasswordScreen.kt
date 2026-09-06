package com.liquilabs.vankoo.investor.iam.presentation.recover

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.Lucide
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooButton
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooTextField
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooTextLink
import com.liquilabs.vankoo.investor.iam.domain.model.Email
import com.liquilabs.vankoo.investor.iam.presentation.components.AuthScaffold
import org.jetbrains.compose.resources.stringResource
import vankoo.shared.generated.resources.Res
import vankoo.shared.generated.resources.iam_error_email_shape
import vankoo.shared.generated.resources.iam_field_email
import vankoo.shared.generated.resources.recover_back
import vankoo.shared.generated.resources.recover_submit
import vankoo.shared.generated.resources.recover_subtitle
import vankoo.shared.generated.resources.recover_title

/**
 * Asks for an address and goes to the screen that says a link is coming.
 *
 * **It sends nothing.** IAM has no recovery endpoint, no reset token and no outgoing
 * mail — checked again on 6 September 2026, when it exposed sign-up, sign-in and
 * `users/{email}` and nothing else. The screen exists because the flow is designed
 * and the link on sign-in has to lead somewhere; it stays inert on purpose, the same
 * as on the web, and the Figma frame is labelled SIN BACKEND for the same reason.
 *
 * No ViewModel, because there is nothing to coordinate: a field and a route.
 */
@Composable
fun RecoverPasswordScreen(
    onSent: (email: String) -> Unit,
    onBack: () -> Unit,
) {
    val colors = VankooTheme.colors
    val type = VankooTheme.typography

    var email by remember { mutableStateOf("") }
    var malformed by remember { mutableStateOf(false) }

    val submit = {
        if (Email.isValid(email)) onSent(email.trim()) else malformed = true
    }

    AuthScaffold {
        VankooTextLink(
            text = stringResource(Res.string.recover_back),
            onClick = onBack,
            leadingIcon = Lucide.ChevronLeft,
        )

        Text(text = stringResource(Res.string.recover_title), style = type.h1, color = colors.textPrimary)
        Text(
            text = stringResource(Res.string.recover_subtitle),
            style = type.body,
            color = colors.textSecondary,
        )

        VankooTextField(
            value = email,
            onValueChange = {
                email = it
                malformed = false
            },
            label = stringResource(Res.string.iam_field_email),
            modifier = Modifier.fillMaxWidth(),
            isError = malformed,
            supportingText = stringResource(Res.string.iam_error_email_shape).takeIf { malformed },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
        )

        VankooButton(
            text = stringResource(Res.string.recover_submit),
            onClick = submit,
            modifier = Modifier.fillMaxWidth(),
            enabled = email.isNotBlank(),
        )
    }
}
