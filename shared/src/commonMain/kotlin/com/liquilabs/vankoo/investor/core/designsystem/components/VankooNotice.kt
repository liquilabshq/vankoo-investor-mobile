package com.liquilabs.vankoo.investor.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.CircleAlert
import com.composables.icons.lucide.Lucide
import com.liquilabs.vankoo.investor.core.designsystem.VankooShapes
import com.liquilabs.vankoo.investor.core.designsystem.VankooSize
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme

/**
 * The banner a screen shows when the server rejected the whole request.
 *
 * Reserved for failures that belong to no single field. Anything a field owns — a
 * malformed address, a password that is too short — goes under that field as
 * supporting text, where the person is already looking.
 */
@Composable
fun VankooNotice(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = VankooTheme.colors

    Row(
        modifier = modifier
            .clip(VankooShapes.md)
            .background(colors.stateErrorBg)
            .border(
                width = VankooSize.borderHairline,
                color = colors.stateErrorBorder,
                shape = VankooShapes.md,
            )
            .padding(horizontal = HORIZONTAL_PADDING, vertical = VERTICAL_PADDING),
        horizontalArrangement = Arrangement.spacedBy(GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Lucide.CircleAlert,
            // The message right beside it says the same thing.
            contentDescription = null,
            tint = colors.stateErrorFg,
            modifier = Modifier.size(ICON_SIZE),
        )
        Text(
            text = text,
            style = VankooTheme.typography.caption,
            color = colors.stateErrorFg,
        )
    }
}

// Off the spacing scale on purpose: these are the frame's own values in Figma, and
// rounding 14 to 16 would move the icon off the text's optical line.
private val HORIZONTAL_PADDING = 14.dp
private val VERTICAL_PADDING = 12.dp
private val GAP = 10.dp
private val ICON_SIZE = 18.dp
