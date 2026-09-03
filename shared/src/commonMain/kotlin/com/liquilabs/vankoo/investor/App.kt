package com.liquilabs.vankoo.investor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.liquilabs.vankoo.investor.core.designsystem.VankooShapes
import com.liquilabs.vankoo.investor.core.designsystem.VankooSize
import com.liquilabs.vankoo.investor.core.designsystem.VankooSpacing
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme

/**
 * Throwaway harness that proves the token pipeline reaches the screen.
 * Delete it once the first real feature lands.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun App() {
    var dark by remember { mutableStateOf(false) }

    VankooTheme(darkTheme = dark) {
        val colors = VankooTheme.colors
        val type = VankooTheme.typography

        Column(
            modifier = Modifier
                .background(colors.surfaceBase)
                .safeContentPadding()
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(VankooSpacing.pageMargin),
            verticalArrangement = Arrangement.spacedBy(VankooSpacing.s24),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("VANKOO · TOKENS", style = type.overline, color = colors.textMuted)
                    Text("vankoo", style = type.display, color = colors.textPrimary)
                }
                // Harness only. The real app calls VankooTheme { } with no
                // argument and follows the device setting.
                //
                // The shape is passed explicitly because Material 3 buttons
                // default to a fully rounded token that is not one of the five
                // Shapes slots, so filling MaterialTheme.shapes does not reach
                // them. Vankoo's own button will not have this problem.
                Button(onClick = { dark = !dark }, shape = MaterialTheme.shapes.medium) {
                    Text(if (dark) "Claro" else "Oscuro", style = type.captionStrong)
                }
            }

            Text(
                "Todo lo de abajo sale de la librería de Figma. Ningún color está escrito a mano.",
                style = type.body,
                color = colors.textSecondary,
            )

            // Botones: la regla dura es etiqueta navy sobre el verde de marca.
            Section("Acciones", type, colors.textPrimary) {
                Column(verticalArrangement = Arrangement.spacedBy(VankooSpacing.s8)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(VankooSpacing.s8),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ActionButton("Adelantar factura", colors.actionPrimaryBg, colors.actionPrimaryFg, type)
                        ActionButton("Transferir", colors.actionSecondaryBg, colors.actionSecondaryFg, type)
                    }
                    // Los tres tamanos, en densidad Mobile: 40 / 44 / 56.
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(VankooSpacing.s8),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ActionButton("SM", colors.actionPrimaryBg, colors.actionPrimaryFg, type, VankooSize.controlSm)
                        ActionButton("MD", colors.actionPrimaryBg, colors.actionPrimaryFg, type, VankooSize.controlMd)
                        ActionButton("LG", colors.actionPrimaryBg, colors.actionPrimaryFg, type, VankooSize.controlLg)
                    }
                }
            }

            Section("Estado de factura", type, colors.textPrimary) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(VankooSpacing.s4),
                    verticalArrangement = Arrangement.spacedBy(VankooSpacing.s4),
                ) {
                    Pill("Leyendo datos", colors.statusOcrProcessingBg, colors.statusOcrProcessingFg, type)
                    Pill("Datos extraídos", colors.statusDataExtractedBg, colors.statusDataExtractedFg, type)
                    Pill("Aprobada", colors.statusApprovedBg, colors.statusApprovedFg, type)
                    Pill("Requiere revisión", colors.statusRequiresReviewBg, colors.statusRequiresReviewFg, type)
                    Pill("Rechazada", colors.statusRejectedBg, colors.statusRejectedFg, type)
                }
            }

            Section("Dinero", type, colors.textPrimary) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(VankooSpacing.s16)) {
                    Text("+ S/ 850.00", style = type.numeric, color = colors.financePositiveFg)
                    Text("− S/ 2,000.00", style = type.numeric, color = colors.financeNegativeFg)
                    Text("S/ 12,450.00", style = type.numeric, color = colors.financeNeutralFg)
                }
            }

            // Superficie invertida: el delta usa /on-inverse o cae a 2.92:1.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceInverse, VankooShapes.lg)
                    .padding(VankooSpacing.cardPadding),
                verticalArrangement = Arrangement.spacedBy(VankooSpacing.s4),
            ) {
                Text("LIQUIDEZ DISPONIBLE", style = type.overline, color = colors.textSecondaryOnInverse)
                Text("S/ 12,450.00", style = type.numericXl, color = colors.textInverse)
                Text("↗ +12% este mes", style = type.caption, color = colors.financePositiveOnInverse)
            }

            Section("Diacríticos", type, colors.textPrimary) {
                Text("ÁÉÍÓÚ ÑÜ ¿¡", style = type.display, color = colors.textPrimary)
            }
        }
    }
}

@Composable
private fun Section(
    title: String,
    type: com.liquilabs.vankoo.investor.core.designsystem.VankooTypography,
    titleColor: Color,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(VankooSpacing.s8)) {
        Text(title, style = type.h3, color = titleColor)
        content()
    }
}

/**
 * Action surface. Height comes from the control tokens rather than from
 * padding, so a button is one of the three defined sizes instead of whatever
 * its text and padding happen to add up to.
 */
@Composable
private fun ActionButton(
    label: String,
    background: Color,
    foreground: Color,
    type: com.liquilabs.vankoo.investor.core.designsystem.VankooTypography,
    height: androidx.compose.ui.unit.Dp = VankooSize.controlMd,
) {
    Text(
        text = label,
        style = type.bodyStrong,
        color = foreground,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .background(background, VankooShapes.md)
            .height(height)
            .wrapContentHeight(Alignment.CenterVertically)
            .padding(horizontal = VankooSize.controlPaddingX),
    )
}

/** Status badge. Pill shape belongs here and nowhere else. */
@Composable
private fun Pill(
    label: String,
    background: Color,
    foreground: Color,
    type: com.liquilabs.vankoo.investor.core.designsystem.VankooTypography,
) {
    Text(
        text = label,
        style = type.captionStrong,
        color = foreground,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .background(background, VankooShapes.full)
            .padding(horizontal = VankooSpacing.s12, vertical = VankooSpacing.s8),
    )
}
