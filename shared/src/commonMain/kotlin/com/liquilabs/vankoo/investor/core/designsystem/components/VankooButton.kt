package com.liquilabs.vankoo.investor.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.liquilabs.vankoo.investor.core.designsystem.VankooShapes
import com.liquilabs.vankoo.investor.core.designsystem.VankooSize
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme

/**
 * The primary action.
 *
 * Height comes from the control tokens rather than from padding, so a button is
 * one of the three defined sizes instead of whatever its text happens to add up
 * to. The shape is passed explicitly because ButtonDefaults.shape resolves to a
 * Material token that is not one of the five Shapes slots, so filling
 * MaterialTheme.shapes does not reach it.
 */
@Composable
fun VankooButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    height: Dp = VankooSize.controlLg,
) {
    val colors = VankooTheme.colors

    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = height),
        enabled = enabled && !loading,
        shape = VankooShapes.md,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.actionPrimaryBg,
            contentColor = colors.actionPrimaryFg,
            disabledContainerColor = colors.actionDisabledBg,
            disabledContentColor = colors.actionDisabledFg,
        ),
        contentPadding = PaddingValues(horizontal = VankooSize.controlPaddingX),
    ) {
        Box(contentAlignment = Alignment.Center) {
            // The label keeps its place in the layout while loading, so the
            // button does not resize and the form below it does not jump.
            Text(
                text = text,
                style = VankooTheme.typography.bodyStrong,
                modifier = Modifier.alpha(if (loading) 0f else 1f),
            )
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(VankooSize.iconMd),
                    color = colors.actionPrimaryFg,
                    strokeWidth = 2.dp,
                )
            }
        }
    }
}
