package com.liquilabs.vankoo.investor.investment.presentation.portfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.liquilabs.vankoo.investor.core.designsystem.VankooColors
import com.liquilabs.vankoo.investor.core.designsystem.VankooShapes
import com.liquilabs.vankoo.investor.core.designsystem.VankooSize
import com.liquilabs.vankoo.investor.core.designsystem.VankooSpacing
import com.liquilabs.vankoo.investor.core.designsystem.VankooTheme
import com.liquilabs.vankoo.investor.core.designsystem.components.VankooCard
import com.liquilabs.vankoo.investor.core.format.MoneyFormat
import com.liquilabs.vankoo.investor.core.format.PercentFormat
import com.liquilabs.vankoo.investor.investment.domain.model.Portfolio
import com.liquilabs.vankoo.investor.investment.domain.model.PortfolioPosition
import com.liquilabs.vankoo.investor.investment.domain.model.PositionState
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import vankoo.shared.generated.resources.Res
import vankoo.shared.generated.resources.month_short
import vankoo.shared.generated.resources.portfolio_chart_description
import vankoo.shared.generated.resources.portfolio_count_one
import vankoo.shared.generated.resources.portfolio_count_other
import vankoo.shared.generated.resources.portfolio_summary_title
import vankoo.shared.generated.resources.position_state_awaiting
import vankoo.shared.generated.resources.position_state_cancelled
import vankoo.shared.generated.resources.position_state_collected
import vankoo.shared.generated.resources.position_state_defaulted
import vankoo.shared.generated.resources.position_state_funding
import vankoo.shared.generated.resources.position_subtitle_due
import vankoo.shared.generated.resources.position_subtitle_state

/**
 * The portfolio summary: how many shares, and the invested amount split by state as
 * one stacked bar with its legend.
 *
 * PENDIENTE DE DISEÑO: the mockups have no chart. A stacked bar and not a donut
 * because it reads in the width of a phone without a legend far from its colours, and
 * because it needs nothing but rectangles — no chart library on the classpath.
 *
 * The colours follow the system's own grammar for status: indigo while the system
 * works (the auction raising money), navy for a milestone (funded, waiting), green
 * for money that came in, red and grey for the two endings with no way forward.
 */
@Composable
fun PortfolioSummaryCard(portfolio: Portfolio, modifier: Modifier = Modifier) {
    val colors = VankooTheme.colors
    val type = VankooTheme.typography
    val slices = portfolio.byState
    val total = slices.sumOf { it.invested.amountMinor }.coerceAtLeast(1)
    val symbol = portfolio.invested.currency.symbol
    val chartDescription = stringResource(Res.string.portfolio_chart_description)

    VankooCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(Res.string.portfolio_summary_title), style = type.bodyStrong, color = colors.textPrimary)
            Text(
                text = stringResource(
                    if (portfolio.count == 1) Res.string.portfolio_count_one else Res.string.portfolio_count_other,
                    portfolio.count.toString(),
                ),
                style = type.caption,
                color = colors.textSecondary,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(BAR_HEIGHT)
                .clip(VankooShapes.full)
                .background(colors.surfaceSunken)
                .semantics { contentDescription = chartDescription },
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            slices.forEach { slice ->
                val weight = slice.invested.amountMinor.toFloat() / total
                if (weight > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(weight)
                            .height(BAR_HEIGHT)
                            .background(slice.state.color(colors)),
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(VankooSpacing.s8)) {
            slices.forEach { slice ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VankooSpacing.s8),
                ) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(slice.state.color(colors)))
                    Text(
                        text = "${slice.state.label()} · ${slice.count}",
                        style = type.caption,
                        color = colors.textSecondary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = MoneyFormat.format(slice.invested.amountMinor, symbol),
                        style = type.captionStrong,
                        color = colors.textPrimary,
                    )
                }
            }
        }
    }
}

/** The bordered list of rows, the mockup's `tus inversiones › lista`. */
@Composable
fun PositionList(
    positions: List<PortfolioPosition>,
    onPositionClick: (PortfolioPosition) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = VankooTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(VankooShapes.xl)
            .background(colors.surfaceRaised)
            .border(VankooSize.borderHairline, colors.borderSubtle, VankooShapes.xl),
    ) {
        positions.forEachIndexed { index, position ->
            if (index > 0) {
                Box(Modifier.fillMaxWidth().height(VankooSize.borderHairline).background(colors.borderSubtle))
            }
            PositionRow(position, onClick = { onPositionClick(position) })
        }
    }
}

/**
 * One share: «Constructora Lima SAC», «12.5 % · vence 30 sep», «S/ 1,150.00».
 *
 * The headline is the payer, as on the market card: the MYPE's name does not travel
 * and the invoice number neither, so «F001–1283» from the mockup is not shown.
 */
@Composable
private fun PositionRow(position: PortfolioPosition, onClick: () -> Unit) {
    val colors = VankooTheme.colors
    val type = VankooTheme.typography
    val rate = PercentFormat.format(position.returnRatePct)
    val subtitle = when (position.state) {
        PositionState.Funding, PositionState.AwaitingPayment ->
            stringResource(Res.string.position_subtitle_due, rate, formatDayMonth(position.dueDate))
        else -> stringResource(Res.string.position_subtitle_state, rate, position.state.label().lowercase())
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = VankooSpacing.s16, vertical = VankooSpacing.s12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VankooSpacing.s12),
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(position.state.color(colors)))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(VankooSpacing.s2)) {
            Text(position.payerName, style = type.bodyStrong, color = colors.textPrimary, maxLines = 1)
            Text(subtitle, style = type.caption, color = colors.textSecondary)
        }
        Text(
            text = MoneyFormat.format(position.invested.amountMinor, position.invested.currency.symbol),
            style = type.numeric,
            color = colors.textPrimary,
        )
    }
}

@Composable
fun PositionState.label(): String = stringResource(
    when (this) {
        PositionState.Funding -> Res.string.position_state_funding
        PositionState.AwaitingPayment -> Res.string.position_state_awaiting
        PositionState.Collected -> Res.string.position_state_collected
        PositionState.Defaulted -> Res.string.position_state_defaulted
        PositionState.Cancelled -> Res.string.position_state_cancelled
    },
)

fun PositionState.color(colors: VankooColors): Color = when (this) {
    PositionState.Funding -> colors.accentAiFg
    PositionState.AwaitingPayment -> colors.textPrimary
    PositionState.Collected -> colors.financePositiveFg
    PositionState.Defaulted -> colors.stateErrorFg
    PositionState.Cancelled -> colors.textDisabled
}

/** «30 sep»: a due date is a calendar day, so it never goes through a time zone. */
@Composable
fun formatDayMonth(date: LocalDate): String {
    val months = stringArrayResource(Res.array.month_short)
    return "${date.day} ${months[date.month.ordinal]}"
}

private val BAR_HEIGHT = 12.dp
